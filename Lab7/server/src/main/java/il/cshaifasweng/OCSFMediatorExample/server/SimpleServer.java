package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.entities.State;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.GameConnectionFactory;
import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

public final class SimpleServer extends AbstractServer {
    private ConnectionToClient x, o;
    private Game game;
    private long version;

    public SimpleServer(int port) {
        super(port);
        setConnectionFactory(new GameConnectionFactory());
    }

    @Override
    protected synchronized void clientConnected(ConnectionToClient client) {
        if (x == null) {
            x = client;
        } else if (o == null) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            if (random.nextBoolean()) {
                o = x;
                x = client;
            } else {
                o = client;
            }
            game = new Game(random.nextBoolean() ? 'X' : 'O');
        } else {
            send(client, new State(version, "---------", '-', '-', 'F'));
            disconnect(client);
            return;
        }
        publish();
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        if (client != x && client != o) return;
        if (client == x) x = o;
        o = null;
        game = null;
        publish();
    }

    @Override
    protected synchronized void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (client != x && client != o) return;
        char mark = client == x ? 'X' : 'O';
        if (game != null && msg instanceof Move move && move.version() == version
                && game.move(mark, move.cell())) {
            publish();
        } else {
            update(client, mark);
        }
    }

    private void publish() {
        version++;
        if (x != null) update(x, 'X');
        if (o != null) update(o, 'O');
    }

    private void update(ConnectionToClient client, char mark) {
        send(client, game == null ? new State(version, "---------", '-', '-', '-')
                : new State(version, game.board(), mark, game.turn(), game.result()));
    }

    private void send(ConnectionToClient client, State state) {
        try {
            client.sendToClient(state);
        } catch (IOException e) {
            disconnect(client);
        }
    }

    private void disconnect(ConnectionToClient client) {
        try { client.close(); }
        catch (IOException e) { System.err.println(e.getMessage()); }
    }
}
