package moe.nea.frobmatrix.ui.view;

import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import moe.nea.frobmatrix.types.room.MatrixRoom;
import moe.nea.frobmatrix.ui.FrobApplication;
import moe.nea.frobmatrix.ui.MatrixPlatform;
import moe.nea.frobmatrix.ui.util.FXMLUtil;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.ResourceBundle;

public class ChannelButton extends VBox implements Initializable {
	private final MatrixRoom matrixRoom;
	MatrixPlatform matrixPlatform = MatrixPlatform.current();
	public FontIcon icon;
	public Label channelName;

	public ChannelButton(MatrixRoom matrixRoom) {
		this.matrixRoom = matrixRoom;
		FXMLUtil.inject(this, ChannelButton.class);
	}

	public void clickChannel(MouseEvent mouseEvent) {
		if (mouseEvent.getButton() == MouseButton.PRIMARY) {
			FrobApplication.instance()
				.getRootPanel()
				.selectChat(matrixRoom);
		}
	}

	@Override public void initialize(URL location, ResourceBundle resources) {
		channelName.textProperty().bind(matrixPlatform.asBinding(matrixRoom.roomTitle()));
		icon.iconCodeProperty()
			.bind(matrixPlatform.asBinding(matrixRoom.dmConversationPartner())
				.map(it -> it.isPresent() ? Feather.AT_SIGN : Feather.HASH));
	}
}
