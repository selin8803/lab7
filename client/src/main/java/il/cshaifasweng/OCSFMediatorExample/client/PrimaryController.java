package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class PrimaryController {

	@FXML
	private Label statusLabel;

	@FXML
	private Label symbolLabel;

	@FXML
	private GridPane boardGrid;

	private char mySymbol = '-';
	private char currentTurn = '-';
	private boolean gameOver = false;

	@FXML
	void initialize() {
		EventBus.getDefault().register(this);
		statusLabel.setText("Waiting for server...");
		symbolLabel.setText("Your symbol: ?");
		disableBoard(true);
	}

	@FXML
	void cellClicked(ActionEvent event) {
		Button button = (Button) event.getSource();

		Integer row = GridPane.getRowIndex(button);
		Integer col = GridPane.getColumnIndex(button);

		if (row == null) {
			row = 0;
		}

		if (col == null) {
			col = 0;
		}

		SimpleClient.getClient().sendMove(row, col);
	}

	@Subscribe
	public void onGameEvent(GameEvent event) {
		Platform.runLater(() -> handleGameMessage(event.getMessage()));
	}

	private void handleGameMessage(GameMessage message) {
		if (message.getSymbol() != '\0') {
			mySymbol = message.getSymbol();
			symbolLabel.setText("Your symbol: " + mySymbol);
		}

		if (message.getCurrentTurn() != '\0') {
			currentTurn = message.getCurrentTurn();
		}

		if (message.getText() != null) {
			statusLabel.setText(message.getText());
		}

		if (message.getBoard() != null) {
			updateBoard(message.getBoard());
		}

		if (message.getType() == GameMessage.Type.GAME_OVER ||
				message.getType() == GameMessage.Type.TIE) {
			gameOver = true;
			disableBoard(true);
			return;
		}

		if (message.getType() == GameMessage.Type.WAITING_FOR_PLAYER) {
			disableBoard(true);
			return;
		}

		updateBoardAvailability(message.getBoard());
	}

	private void updateBoard(char[][] board) {
		for (javafx.scene.Node node : boardGrid.getChildren()) {
			if (node instanceof Button) {
				Button button = (Button) node;

				Integer row = GridPane.getRowIndex(button);
				Integer col = GridPane.getColumnIndex(button);

				if (row == null) {
					row = 0;
				}

				if (col == null) {
					col = 0;
				}

				char value = board[row][col];

				if (value == ' ') {
					button.setText("");
				} else {
					button.setText(String.valueOf(value));
				}
			}
		}
	}

	private void updateBoardAvailability(char[][] board) {
		for (javafx.scene.Node node : boardGrid.getChildren()) {
			if (node instanceof Button) {
				Button button = (Button) node;

				/*
				 * We keep the buttons enabled during the game.
				 * This lets the client send every click to the server.
				 *
				 * If the move is wrong, the server will answer with a message like:
				 * "It is not your turn."
				 * "This cell is already taken."
				 *
				 * Then the message will be printed in statusLabel.
				 */
				button.setDisable(gameOver || mySymbol == '-');
			}
		}
	}

	private void disableBoard(boolean disabled) {
		for (javafx.scene.Node node : boardGrid.getChildren()) {
			if (node instanceof Button) {
				node.setDisable(disabled);
			}
		}
	}
}