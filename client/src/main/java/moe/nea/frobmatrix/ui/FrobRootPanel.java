package moe.nea.frobmatrix.ui;

import com.dlsc.gemsfx.PowerPane;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Side;
import javafx.scene.Node;
import moe.nea.frobmatrix.MxRoomId;
import moe.nea.frobmatrix.types.room.MatrixRoom;
import moe.nea.frobmatrix.ui.view.ChatRoomView;
import moe.nea.frobmatrix.ui.view.SidePane;
import moe.nea.frobmatrix.ui.view.WelcomePanel;

public class FrobRootPanel extends PowerPane {

	ObjectProperty<MatrixRoom> selectedRoom = new SimpleObjectProperty<>();

	public FrobRootPanel() {
		getHiddenSidesPane().pinnedSideProperty()
			.bind(selectedRoom
				.map(_ -> false)
				.orElse(true)
				.map(it -> it ? Side.LEFT : null));
		getHiddenSidesPane().setLeft(SidePane.loadSidePanel());
		contentProperty()
			.bind(selectedRoom
				.<Node>map(ChatRoomView::new)
				.orElse(WelcomePanel.loadWelcomePanel()));
	}


	public void selectChat(MatrixRoom room) {
		selectedRoom.set(room);
	}

}
