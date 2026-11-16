package moe.nea.frobmatrix.ui.view;

import io.reactivex.rxjava3.core.Observable;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.layout.HBox;
import moe.nea.frobmatrix.event.types.Message;
import moe.nea.frobmatrix.types.event.RoomEvent;
import moe.nea.frobmatrix.ui.MatrixPlatform;
import moe.nea.frobmatrix.ui.util.FXMLUtil;

public class ChatMessage extends HBox {
	private final RoomEvent roomEvent;
	private final StringProperty stringProperty = new SimpleStringProperty();

	public RoomEvent getRoomEvent() {
		return roomEvent;
	}

	public String getAuthorName() {
		return stringProperty.get();
	}

	public String getMessageText() {
		var eventContent = roomEvent.eventContent();
		if (eventContent instanceof Message message) {
			return message.body();
		}
		return "Event of type " + eventContent.type().type();
	}

	public ChatMessage(RoomEvent roomEvent) {
		this.roomEvent = roomEvent;
		stringProperty.bind(
			MatrixPlatform.current()
				.asBinding(roomEvent.room().getRoomMember(roomEvent.senderId())
					.map(it -> it.title())
					.orElseGet(() -> Observable.just(roomEvent.senderId().name())))
		);
		FXMLUtil.inject(this, ChatMessage.class);
	}
}
