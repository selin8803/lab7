package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    private static SimpleClient client;

    private boolean closed = false; //***********************************************************8

    @Override
    public void start(Stage stage) throws IOException {

        // Register this class to EventBus for old warning messages
        EventBus.getDefault().register(this);

        // Load the GUI first
        scene = new Scene(loadFXML("primary"), 640, 480);
        stage.setScene(scene);
        stage.setTitle("Tic Tac Toe");
        stage.show();

        // Connect to the server after the GUI is ready
        client = SimpleClient.getClient();
        client.openConnection();

        // When the window is closed, tell the server that this client disconnected
        stage.setOnCloseRequest(event -> {
            closeClient();

            Platform.exit();
            System.exit(0);
        });
    }

    private void closeClient() {
        if (closed) {
            return;
        }

        closed = true;

        try {
            if (client != null && client.isConnected()) {

                // Send DISCONNECT message to the server before closing
                client.sendDisconnect();

                // Close the connection
                client.closeConnection();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            EventBus.getDefault().unregister(this);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void stop() {
        closeClient();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    @Subscribe
    public void onWarningEvent(WarningEvent event) {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setHeaderText("Warning from server");
            alert.setContentText(event.getWarning().getMessage());
            alert.show();
        });
    }

    public static void main(String[] args) {
        launch();
    }
}