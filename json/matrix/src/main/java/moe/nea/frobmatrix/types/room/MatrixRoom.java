package moe.nea.frobmatrix.types.room;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import moe.nea.frobmatrix.MxEventId;
import moe.nea.frobmatrix.MxRoomId;
import moe.nea.frobmatrix.MxUserId;
import moe.nea.frobmatrix.event.EventContent;
import moe.nea.frobmatrix.types.KeyedStateEventMap;
import moe.nea.frobmatrix.types.MatrixObject;
import moe.nea.frobmatrix.types.event.RoomEvent;
import org.jspecify.annotations.NullMarked;

import java.util.Comparator;
import java.util.Optional;

@NullMarked
public interface MatrixRoom extends MatrixObject {
	Comparator<MatrixRoom> ROOM_ID_COMPARATOR = Comparator.comparing(MatrixRoom::roomId, MxRoomId.COMPARATOR);

	Optional<RoomMember> getRoomMember(MxUserId userId);

	KeyedStateEventMap roomState();

	/// @return an empty optional if this is not a DM, the partners MxUserId, otherwise
	Observable<Optional<MxUserId>> dmConversationPartnerId();

	@Nullable
	JoinState joinState();

	Observable<Optional<RoomMember>> dmConversationPartner();

	Observable<RoomEvent> timeline();

	Observable<JoinState> observeJoinState();

	Observable<Optional<String>> roomName();

	Observable<String> roomTitle();

	MxRoomId roomId();

	Single<MxEventId> sendMessageEvent(EventContent<?> message);
}
