package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.entities.State;
import il.cshaifasweng.OCSFMediatorExample.entities.Endpoint;
import il.cshaifasweng.OCSFMediatorExample.entities.Invite;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public class App extends Application {
    private final TextField host = new TextField("127.0.0.1");
    private final TextField port = new TextField(Integer.toString(Endpoint.DEFAULT_PORT));
    private final PauseTransition timeout = new PauseTransition(Duration.seconds(10));
    private final Label status = new Label();
    private final Label identity = new Label();
    private final Button[] cells = new Button[9];
    private final Button connect = new Button("Connect");
    private final VBox root = new VBox(18);
    private final GridPane board = new GridPane();
    private SimpleClient client;
    private State state;

    @Override
    public void start(Stage stage) {
        EventBus.getDefault().register(this);
        root.setAlignment(Pos.CENTER);
        root.setMaxWidth(336);
        board.setHgap(9);
        board.setVgap(9);
        board.setAlignment(Pos.CENTER);
        for (int i = 0; i < cells.length; i++) {
            int position = i;
            Button cell = new Button();
            cell.setMinSize(106, 106);
            cell.setMaxSize(106, 106);
            cell.getStyleClass().add("cell-button");
            cell.setAccessibleText("Square " + (i + 1));
            cell.setOnAction(event -> play(position));
            cells[i] = cell;
            board.add(cell, i % 3, i / 3);
        }
        status.getStyleClass().add("status");
        identity.getStyleClass().add("identity");
        connect.setMaxWidth(Double.MAX_VALUE);
        connect.setDefaultButton(true);
        port.disableProperty().bind(host.disabledProperty().or(Bindings.createBooleanBinding(
                () -> host.getText().strip().startsWith("L7-"), host.textProperty())));
        timeout.setOnFinished(event -> showLogin("Connection timed out. Check the server or request a new invite."));
        connect.setOnAction(event -> connect());
        showLogin("");
        Scene scene = new Scene(new StackPane(root), 440, 590);
        scene.getStylesheets().add(getClass().getResource("/game.css").toExternalForm());
        stage.setTitle("Tic Tac Toe");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void showLogin(String reason) {
        timeout.stop();
        if (client != null) client.disconnect();
        client = null;
        state = null;
        Label title = new Label("Tic Tac Toe");
        title.getStyleClass().add("title");
        Label logo = new Label("X   O");
        logo.getStyleClass().add("logo");
        port.setPrefColumnCount(5);
        VBox address = new VBox(6, new Label("Invite or server address"), host);
        HBox.setHgrow(address, Priority.ALWAYS);
        HBox form = new HBox(12, address, new VBox(6, new Label("Port"), port));
        status.setText(reason);
        status.setWrapText(true);
        host.setDisable(false);
        connect.setDisable(false);
        Label hint = new Label("Hosting? Keep 127.0.0.1. Joining a friend? Replace it with their L7- invite. The port is ignored for invites.");
        hint.setWrapText(true);
        hint.setMaxWidth(336);
        root.getChildren().setAll(logo, title, hint, form, connect, status);
    }

    private void connect() {
        String address = host.getText().strip();
        boolean online = address.regionMatches(true, 0, "L7-", 0, 3);
        try {
            if (online) {
                client = new SimpleClient(Invite.parse(address));
            } else {
                Endpoint endpoint = Endpoint.parse(address, port.getText());
                host.setText(endpoint.host());
                port.setText(Integer.toString(endpoint.port()));
                client = new SimpleClient(endpoint.host(), endpoint.port());
            }
        } catch (IllegalArgumentException e) {
            status.setText(e.getMessage());
            return;
        }
        host.setDisable(true);
        connect.setDisable(true);
        status.setText("Connecting…");
        timeout.setDuration(Duration.seconds(online ? 18 : 10));
        timeout.playFromStart();
        CompletableFuture.runAsync(client::connect);
    }

    @Subscribe
    public void onUpdate(SimpleClient.Update update) {
        Platform.runLater(() -> {
            if (client != update.source()) return;
            timeout.stop();
            if (update.error() != null) {
                showLogin(update.error());
            } else if (update.state().result() == 'F') {
                showLogin("Both seats are taken. Try again later.");
            } else {
                if (state == null) {
                    Button leave = new Button("Disconnect");
                    leave.getStyleClass().add("leave");
                    leave.setOnAction(event -> showLogin(""));
                    root.getChildren().setAll(identity, status, board, leave);
                }
                state = update.state();
                render();
            }
        });
    }

    private void render() {
        boolean waiting = state.mark() == '-';
        boolean myTurn = !waiting && state.turn() == state.mark();
        identity.setText(waiting ? "Connected" : "You are " + state.mark());
        status.setText(switch (state.result()) {
            case 'D' -> "It's a draw";
            case 'X', 'O' -> state.result() == state.mark() ? "You won!" : "Opponent won";
            default -> waiting ? "Waiting for another player…" : myTurn ? "Your turn" : "Opponent's turn";
        });
        for (int i = 0; i < cells.length; i++) {
            char mark = state.board().charAt(i);
            cells[i].setText(mark == '-' ? "" : String.valueOf(mark));
            cells[i].setAccessibleText("Square " + (i + 1) + (mark == '-' ? " empty" : " " + mark));
            cells[i].setStyle(mark == 'O' ? "-fx-text-fill: #c84c37;" : "");
            cells[i].setDisable(!myTurn || mark != '-');
        }
    }

    private void play(int cell) {
        for (Button button : cells) button.setDisable(true);
        SimpleClient connection = client;
        Move move = new Move(state.version(), cell);
        CompletableFuture.runAsync(() -> {
            try { connection.sendToServer(move); }
            catch (IOException e) { connection.failed("Move failed. Please reconnect."); }
        });
    }

    @Override
    public void stop() {
        EventBus.getDefault().unregister(this);
        if (client != null) client.disconnect();
    }
}
