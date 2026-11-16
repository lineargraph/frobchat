package moe.nea.frobmatrix.ui.view;

import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import moe.nea.frobmatrix.event.types.message.TextMessage;
import moe.nea.frobmatrix.types.room.MatrixRoom;
import moe.nea.frobmatrix.ui.util.FXMLUtil;

import java.net.URL;
import java.util.ResourceBundle;

public class ChatRoomView extends BorderPane implements Initializable {
	private final MatrixRoom room;
	public VBox chatMessages;
	public TextField textField;
	public Button submitButton;

	public MatrixRoom getRoom() {
		return room;
	}

	public ChatRoomView(MatrixRoom room) {
		this.room = room;
		FXMLUtil.inject(this, ChatRoomView.class);
	}

	@Override public void initialize(URL location, ResourceBundle resources) {
		room.timeline()
			.forEach(event -> {
				chatMessages.getChildren().add(new ChatMessage(event));
			});
		// TODO: dispose this listener when the component gets unmounted
	}


	public void sendMessage() {
		var messageText = textField.getText();
		textField.setText("");
		var message = new TextMessage();
		message.setBody(messageText);
		room.sendMessageEvent(message);
	}
}
