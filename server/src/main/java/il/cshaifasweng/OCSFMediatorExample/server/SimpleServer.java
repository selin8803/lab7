package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class SimpleServer extends AbstractServer {

	private final ArrayList<ConnectionToClient> players = new ArrayList<>();
	private ConnectionToClient playerX;
	private ConnectionToClient playerO;
	private char[][] board = new char[3][3];
	private char currentTurn = ' ';
	private boolean gameStarted = false;
	private boolean gameOver = false;

	public SimpleServer(int port) {
		super(port);
		resetBoard();
	}

	@Override
	protected synchronized void clientConnected(ConnectionToClient client) {
		System.out.println("Client connected: " + client.getInetAddress().getHostAddress());

		// Do not add a third client to the players list.
		if (players.size() >= 2) {
			sendMessageToClient(client, GameMessage.Type.INVALID_MOVE, "Game already has two players.");

			try {
				client.close();
			} catch (IOException e) {
				System.err.println("Failed to close extra client: " + e.getMessage());
			}

			return;
		}

		// Add only the first and second clients.
		players.add(client);

		if (players.size() == 1) {
			sendMessageToClient(client, GameMessage.Type.WAITING_FOR_PLAYER, "Waiting for another player...");
		}

		else {
			startNewGame();
		}
	}

	@Override
	protected synchronized void clientDisconnected(ConnectionToClient client) {
		removeClientFromGame(client);
	}

	@Override
	protected synchronized void clientException(ConnectionToClient client, Throwable exception) {
		removeClientFromGame(client);
	}

	@Override
	protected synchronized void handleMessageFromClient(Object msg, ConnectionToClient client) {
		if (!(msg instanceof GameMessage)) {
			System.out.println("Unknown message from client: " + msg);
			return;
		}

		GameMessage message = (GameMessage) msg;

		// This is used when the client window is closed.*****************************************
		if (message.getType() == GameMessage.Type.DISCONNECT) {
			removeClientFromGame(client);
			return;
		}

		if (message.getType() == GameMessage.Type.MOVE) {
			handleMove(message, client);
		}
	}

	private void startNewGame() {
		resetBoard();

		gameStarted = true;
		gameOver = false;

		Random random = new Random();

		if (random.nextBoolean()) {
			playerX = players.get(0);
			playerO = players.get(1);
		}
		else {
			playerX = players.get(1);
			playerO = players.get(0);
		}

		currentTurn = random.nextBoolean() ? 'X' : 'O';

		sendStartMessage(playerX, 'X');
		sendStartMessage(playerO, 'O');

		sendUpdateToAll("Game started. " + currentTurn + " begins.");
	}

	private void handleMove(GameMessage message, ConnectionToClient client) {

		if (!gameStarted || gameOver) {
			sendMessageToClient(client, GameMessage.Type.INVALID_MOVE, "Game is not active.");
			return;
		}

		char playerSymbol = getPlayerSymbol(client);

		if (playerSymbol == '-') {
			sendMessageToClient(client, GameMessage.Type.INVALID_MOVE, "You are not a player in this game.");
			return;
		}

		if (playerSymbol != currentTurn) {
			sendMessageToClient(client, GameMessage.Type.INVALID_MOVE, "It is not your turn.");
			return;
		}

		int row = message.getRow();
		int col = message.getCol();


		if (board[row][col] != ' ') {
			sendMessageToClient(client, GameMessage.Type.INVALID_MOVE, "This cell is already taken.");
			return;
		}

		board[row][col] = playerSymbol;

		if (hasWinner(playerSymbol)) {
			gameOver = true;
			sendGameOver(playerSymbol);
			return;
		}

		if (isBoardFull()) {
			gameOver = true;
			sendTie();
			return;
		}

		currentTurn = currentTurn == 'X' ? 'O' : 'X';
		sendUpdateToAll("Turn: " + currentTurn);
	}

	private void sendStartMessage(ConnectionToClient client, char symbol) {
		GameMessage message = new GameMessage(GameMessage.Type.START_GAME);
		message.setSymbol(symbol);
		message.setCurrentTurn(currentTurn);
		message.setBoard(copyBoard());
		message.setText("You are player " + symbol + ". Current turn: " + currentTurn);

		try {
			client.sendToClient(message);
		}
		catch (IOException e) {
			System.err.println("Failed to send message to client: " + e.getMessage());
		}
	}

	private void sendUpdateToAll(String text) {
		ArrayList<ConnectionToClient> currentPlayers = new ArrayList<>(players);

		for (ConnectionToClient player : currentPlayers) {
			GameMessage message = new GameMessage(GameMessage.Type.UPDATE_BOARD);
			message.setSymbol(getPlayerSymbol(player));
			message.setCurrentTurn(currentTurn);
			message.setBoard(copyBoard());
			message.setText(text);

			try {
				player.sendToClient(message);
			}
			catch (IOException e) {
				System.err.println("Failed to send message to client: " + e.getMessage());
			}
		}
	}

	private void sendGameOver(char winner) {
		ArrayList<ConnectionToClient> currentPlayers = new ArrayList<>(players);

		for (ConnectionToClient player : currentPlayers) {
			GameMessage message = new GameMessage(GameMessage.Type.GAME_OVER);
			message.setSymbol(getPlayerSymbol(player));
			message.setCurrentTurn(currentTurn);
			message.setWinner(winner);
			message.setBoard(copyBoard());
			message.setText("Player " + winner + " won!");

			try {
				player.sendToClient(message);
			}
			catch (IOException e) {
				System.err.println("Failed to send message to client: " + e.getMessage());
			}
		}

		clearPlayersAfterGameEnd();
	}

	private void sendTie() {
		ArrayList<ConnectionToClient> currentPlayers = new ArrayList<>(players);

		for (ConnectionToClient player : currentPlayers) {
			GameMessage message = new GameMessage(GameMessage.Type.TIE);
			message.setSymbol(getPlayerSymbol(player));
			message.setCurrentTurn(currentTurn);
			message.setBoard(copyBoard());
			message.setText("Tie game!");

			try {
				player.sendToClient(message);
			}
			catch (IOException e) {
				System.err.println("Failed to send message to client: " + e.getMessage());
			}
		}

		clearPlayersAfterGameEnd();
	}

	private void sendMessageToClient(ConnectionToClient client, GameMessage.Type type, String text) {
		GameMessage message = new GameMessage(type);
		message.setBoard(copyBoard());
		message.setCurrentTurn(currentTurn);
		message.setText(text);

		try {
			client.sendToClient(message);
		}
		catch (IOException e) {
			System.err.println("Failed to send message to client: " + e.getMessage());
		}
	}

	private char getPlayerSymbol(ConnectionToClient client) {
		if (client.equals(playerX)) {
			return 'X';
		}

		if (client.equals(playerO)) {
			return 'O';
		}

		return '-';
	}

	private boolean hasWinner(char symbol) {
		for (int i = 0; i < 3; i++) {
			if (board[i][0] == symbol && board[i][1] == symbol && board[i][2] == symbol) {
				return true;
			}

			if (board[0][i] == symbol && board[1][i] == symbol && board[2][i] == symbol) {
				return true;
			}
		}

		if (board[0][0] == symbol && board[1][1] == symbol && board[2][2] == symbol) {
			return true;
		}

		if (board[0][2] == symbol && board[1][1] == symbol && board[2][0] == symbol) {
			return true;
		}

		return false;
	}

	private boolean isBoardFull() {
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				if (board[row][col] == ' ') {
					return false;
				}
			}
		}

		return true;
	}

	private void removeClientFromGame(ConnectionToClient client) {
		System.out.println("Client removed: " + client.getInetAddress().getHostAddress());

		boolean isCurrentPlayer = players.contains(client) ||
				client.equals(playerX) ||
				client.equals(playerO);

		// If this client is not one of the current players, ignore it.
		if (!isCurrentPlayer) {
			System.out.println("This client is not part of the current game. Ignored.");
			return;
		}

		/*
		 * If one player disconnects, we remove BOTH old players.
		 * This makes the server ready for two completely new clients.
		 */
		ArrayList<ConnectionToClient> oldPlayers = new ArrayList<>(players);

		for (ConnectionToClient player : oldPlayers) {
			if (!player.equals(client)) {
				sendMessageToClient(
						player,
						GameMessage.Type.GAME_OVER,
						"Other player disconnected. This game is closed. Please open a new client."
				);

				try {
					player.close();
				}
				catch (IOException e) {
					System.err.println("Failed to close old player: " + e.getMessage());
				}
			}
		}

		players.clear();

		playerX = null;
		playerO = null;
		currentTurn = ' ';
		gameStarted = false;
		gameOver = false;

		resetBoard();

		System.out.println("Old players deleted. Server is ready for two new players.");
	}

	private void clearPlayersAfterGameEnd() {
		players.clear();

		playerX = null;
		playerO = null;
		currentTurn = ' ';
		gameStarted = false;
		gameOver = false;

		resetBoard();

		System.out.println("Game ended. Server is ready for two new players.");
	}

	private void resetBoard() {
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				board[row][col] = ' ';
			}
		}
	}

	private char[][] copyBoard() {
		char[][] copy = new char[3][3];

		for (int row = 0; row < 3; row++) {
			System.arraycopy(board[row], 0, copy[row], 0, 3);
		}

		return copy;
	}
}