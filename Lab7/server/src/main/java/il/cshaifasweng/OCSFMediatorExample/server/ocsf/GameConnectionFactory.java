package il.cshaifasweng.OCSFMediatorExample.server.ocsf;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public final class GameConnectionFactory extends AbstractConnectionFactory {
    @Override
    protected ConnectionToClient createConnection(ThreadGroup group, Socket socket, AbstractServer server) {
        // OCSF waits for a stream header on the listener thread and resets SO_TIMEOUT.
        var deadline = CompletableFuture.runAsync(() -> close(socket),
                CompletableFuture.delayedExecutor(5, TimeUnit.SECONDS));
        try {
            socket.setKeepAlive(true);
            return new ConnectionToClient(group, socket, server);
        } catch (IOException e) {
            // Propagating a failed handshake would terminate the listener.
            close(socket);
            return null;
        } finally {
            deadline.cancel(false);
        }
    }

    private static void close(Socket socket) {
        try { socket.close(); }
        catch (IOException e) { System.err.println(e.getMessage()); }
    }
}
