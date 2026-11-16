package moe.nea.frobmatrix;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import io.reactivex.rxjava3.subjects.PublishSubject;
import moe.nea.frobmatrix.api.MatrixRESTClient;
import moe.nea.frobmatrix.api.ResponseHelpers;
import moe.nea.frobmatrix.api.Route;
import moe.nea.frobmatrix.api.clientserver.routes.profile.DeleteProfileField;
import moe.nea.frobmatrix.api.clientserver.routes.profile.GetUserProfile;
import moe.nea.frobmatrix.api.clientserver.routes.profile.SetProfileField;
import moe.nea.frobmatrix.api.clientserver.routes.roomsend.SendMessage;
import moe.nea.frobmatrix.api.clientserver.routes.sync.Sync;
import moe.nea.frobmatrix.api.clientserver.routes.whoami.GetTokenOwner;
import moe.nea.frobmatrix.event.EventContent;
import moe.nea.frobmatrix.storage.MatrixStorage;
import moe.nea.frobmatrix.types.AccountData;
import moe.nea.frobmatrix.types.AccountDataImpl;
import moe.nea.frobmatrix.types.LogInInfo;
import moe.nea.frobmatrix.types.room.JoinState;
import moe.nea.frobmatrix.types.room.MatrixRoom;
import moe.nea.frobmatrix.types.room.MatrixRoomImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;

import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class MatrixClient {
	private static final Logger log = LoggerFactory.getLogger(MatrixClient.class);
	final MatrixStorage storage;
	final MatrixRESTClient restClient;
	final FileCache fileCache;
	final AccountDataImpl accountData = new AccountDataImpl(this);
	public final BehaviorSubject<Map<MxRoomId, MatrixRoom>> rooms = BehaviorSubject.createDefault(Map.of());

	public MatrixStorage getStorage() {
		return storage;
	}

	public MatrixRESTClient getRestClient() {
		return restClient;
	}

	public MatrixClient(
		MatrixStorage storage,
		MatrixRESTClient restClient
	) {
		this.storage = storage;
		this.restClient = restClient;
		this.fileCache = new FileCache(this);
	}

	public Single<Path> downloadFile(MxMxcUri uri) {
		return fileCache.download(uri);
	}

	AtomicInteger totalRoomSubscriptions = new AtomicInteger();

	public Observable<Map<MxRoomId, MatrixRoom>> observeRooms() {
		return rooms.hide()
			.doOnSubscribe(obs -> log.info("Subscribed to room observation (total: {})", totalRoomSubscriptions.incrementAndGet()))
			.doOnDispose(() -> log.info("Unsubscribed from room observation (total: {})", totalRoomSubscriptions.decrementAndGet()));
	}

	public MatrixRoom getRoom(MxRoomId roomId) {
		var current = rooms.getValue();
		var existing = current.get(roomId);
		if (existing != null) return existing;

		var oldRoomState = this.storage.getRoomState(roomId);
		var roomImpl = new MatrixRoomImpl(this, roomId);
		roomImpl.setStateEvents(oldRoomState);
		var next = new LinkedHashMap<>(current);
		next.put(roomId, roomImpl);
		rooms.onNext(next);
		return roomImpl;
	}

	public void syncOnce(boolean isFirst) {
		var sync = getRestClient().execute(new Sync(
			null,
			storage.getLastWatermark(),
			isFirst,
			null,
			isFirst ? 0 : 1000,
			true
		));
		storage.setLastWatermark(sync.nextBatch());
		accountData.setAccountData(sync.accountData());
		var roomMap = Optional.ofNullable(sync.rooms())
			.map(Sync.Response.Rooms::join)
			.map(Sync.Response.Rooms.JoinedRooms::additionalProperties)
			.orElse(Map.of());
		for (var roomEntry : roomMap.entrySet()) {
			var roomId = roomEntry.getKey();
			var joinedRoom = roomEntry.getValue();
			var room = (MatrixRoomImpl) getRoom(roomId);
			room.setJoinState(JoinState.JOINED);
			if (joinedRoom.stateAfter() != null) {
				storage.saveRoomState(roomId, joinedRoom.stateAfter().events());
				room.setStateEvents(joinedRoom.stateAfter().events());
			}
			if (joinedRoom.state() != null) {
				storage.saveRoomState(roomId, joinedRoom.state().events());
				room.setStateEvents(joinedRoom.state().events());
				var timelineStateEvents =
					joinedRoom.timeline().events()
						.stream()
						.filter(it -> it.stateKey() != null)
						.toList();
				storage.saveRoomState(roomId, timelineStateEvents);
				room.setStateEvents(timelineStateEvents);
			}
		}
		for (var roomEntry : roomMap.entrySet()) {
			var roomId = roomEntry.getKey();
			var joinedRoom = roomEntry.getValue();
			var room = (MatrixRoomImpl) getRoom(roomId);
			room.receiveTimeline(joinedRoom.timeline().events());
		}
	}

	private Thread syncThread;

	private AtomicBoolean stopped = new AtomicBoolean(false);

	public AccountData getAccountData() {
		return accountData;
	}

	public enum Status {
		STARTING,
		STARTED,
		ERRORED, STOPPED
	}

	private final PublishSubject<Status> onStatus = PublishSubject.create();

	public Observable<Status> observeStatus() {
		return onStatus.hide();
	}

	public void shutdown() {
		stopped.setRelease(true);
	}

	public void blockForStatus(Status status) {
		Status ignored = observeStatus()
			.filter(it -> it == status)
			.blockingFirst();
		assert ignored == status;
	}

	private void syncLoop() {
		onStatus.onNext(Status.STARTING);
		verifyLogin();
		onStatus.onNext(Status.STARTED);
		boolean isFirstSync = true;
		try {
			while (!stopped.getAcquire()) {
				try {
					syncOnce(isFirstSync);
					isFirstSync = false;
				} catch (Exception e) {
					log.error("Encountered error during sync", e);
				}
				Thread.sleep(Duration.ofSeconds(4L));
			}
		} catch (Throwable t) {
			log.error("Encountered fatal exception during sync", t);
			onStatus.onNext(Status.ERRORED);
			onStatus.onComplete();
			// TODO: sneakyThrow and better rethrow wrapping
			throw new RuntimeException(t);
		}

		onStatus.onNext(Status.STOPPED);
		onStatus.onComplete();
	}

	private BehaviorSubject<LogInInfo> logInInfo = BehaviorSubject.create();
	private BehaviorSubject<GetUserProfile.Response> userProfile = BehaviorSubject.create();

	public void refreshUserProfile() {
		var userProfile = restClient.execute(new GetUserProfile(getLogInInfo().userId()));
		log.info("Received user profile: {}", userProfile.displayname());
		this.userProfile.onNext(userProfile);
	}

	public <T> Single<T> executeRequest(Route<T> route) {
		return Single.fromFuture(CompletableFuture.supplyAsync(() -> getRestClient().execute(route)));
	}

	public Single<MxEventId> sendMessageEvent(
		MxRoomId roomId,
		EventContent<?> event
	) {
		var type = event.type();
		var asJson = ResponseHelpers.toJsonValue(event);
		var transactionId = UUID.randomUUID().toString();
		// TODO: handle message queueing and such here. in particular, we want:
		// - retrying of message sending
		// - handling of M_DUPLICATE_ANNOTATION
		// - returning an observable that indicates the pending message
		// - potential saving to local state as a to-send message in case the sending takes longer still
		log.info("Sending message {}", event);
		return executeRequest(new SendMessage(
			asJson,
			roomId,
			type.type(),
			transactionId
		)).map(SendMessage.Response::eventId);
	}

	public Observable<String> getDisplayName() {
		return userProfile.map(GetUserProfile.Response::displayname);
	}

	public Observable<Optional<MxMxcUri>> getAvatarUri() {
		return userProfile.map(it -> Optional.ofNullable(it.avatarUrl()));
	}

	public void setProfileField(String key, JsonNode value) {
		restClient.execute(new SetProfileField(Map.of(key, value), getLogInInfo().userId(), key));
	}

	public void deleteProfileField(String key) {
		restClient.execute(new DeleteProfileField(getLogInInfo().userId(), key));
	}

	public void setAvatarUri(MxMxcUri avatarUri) {
		setProfileField("avatarurl", ResponseHelpers.toJsonValue(avatarUri));
	}

	public LogInInfo getLogInInfo() {
		return Objects.requireNonNull(logInInfo.getValue(), "Not logged in yet");
	}

	private void verifyLogin() {
		var tokenOwner = restClient.execute(new GetTokenOwner());
		logInInfo.onNext(new LogInInfo(tokenOwner.userId(), tokenOwner.deviceId(), tokenOwner.isGuest()));
		refreshUserProfile();
	}


	public void start() {
		if (syncThread != null)
			throw new RuntimeException("Trying to start already started MatrixClient");
		syncThread = new Thread(this::syncLoop, "MatrixClient-Sync");
		syncThread.start();
	}
}
