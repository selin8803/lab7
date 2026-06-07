package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;

public class SimpleClient extends AbstractClient {

	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {

		if (msg instanceof GameMessage) {
			EventBus.getDefault().post(new GameEvent((GameMessage) msg));
		}

		// Keep this so the old warning code will not break
		else if (msg instanceof Warning) {
			EventBus.getDefault().post(new WarningEvent((Warning) msg));
		}

		else {
			System.out.println(msg);
		}
	}

	public void sendMove(int row, int col) {
		try {
			GameMessage moveMessage = new GameMessage(GameMessage.Type.MOVE, row, col);
			sendToServer(moveMessage);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void sendDisconnect(){ //******************************************************
		try {
			GameMessage message = new GameMessage(GameMessage.Type.DISCONNECT);
			sendToServer(message);
		} catch (IOException e) {
			System.out.println("Could not send disconnect message.");
		}
	}

	public static SimpleClient getClient() {
		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}
		return client;
	}
}