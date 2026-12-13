package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.*;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.net.*;
import static org.junit.jupiter.api.Assertions.*;

class ServerTest {
    static class Player implements AutoCloseable {
        final Socket socket;
        final ObjectOutputStream out;
        final ObjectInputStream in;

        Player(int port) throws IOException {
            socket = new Socket("127.0.0.1", port);
            socket.setSoTimeout(3000);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
        }

        State read() throws Exception { return (State) in.readObject(); }
        void send(Move move) throws IOException { out.writeObject(move); out.flush(); }
        public void close() throws IOException { socket.close(); }
    }

    @Test void stillAcceptsPlayersAfterPortChecksAndStalledHandshakes() throws Exception {
        int port;
        try (ServerSocket probe = new ServerSocket(0)) { port = probe.getLocalPort(); }
        SimpleServer server = new SimpleServer(port);
        server.listen();
        try {
            try (Socket check = new Socket("127.0.0.1", port)) { }
            try (Socket invalid = new Socket("127.0.0.1", port)) {
                invalid.getOutputStream().write(new byte[]{1, 2, 3, 4});
            }
            try (Socket stalled = new Socket("127.0.0.1", port)) {
                stalled.setSoTimeout(8000);
                assertEquals(-1, stalled.getInputStream().read());
            }
            try (Player a = new Player(port)) {
                assertEquals('-', a.read().turn());
                try (Player b = new Player(port)) {
                    assertNotEquals(a.read().mark(), b.read().mark());
                }
            }
        } finally { server.close(); }
    }

    @Test void coordinatesPlayersAndReplacesDisconnectedPeer() throws Exception {
        int port;
        try (ServerSocket probe = new ServerSocket(0)) { port = probe.getLocalPort(); }
        SimpleServer server = new SimpleServer(port);
        server.listen();
        try (Player a = new Player(port)) {
            assertEquals('-', a.read().turn());
            try (Player b = new Player(port)) {
                State x = a.read(), y = b.read();
                assertNotEquals(x.mark(), y.mark());
                assertEquals(x.turn(), y.turn());
                assertTrue("XO".indexOf(x.turn()) >= 0);
                Player first = x.turn() == x.mark() ? a : b;
                Player other = first == a ? b : a;
                other.send(new Move(x.version(), 2));
                assertEquals("---------", other.read().board());
                first.send(new Move(x.version(), 4));
                State next = a.read();
                assertEquals(next.board(), b.read().board());
                assertEquals(x.turn(), next.board().charAt(4));
                other.send(new Move(x.version(), 1));
                assertEquals(next.board(), other.read().board());
                try (Player extra = new Player(port)) { assertEquals('F', extra.read().result()); }
            }
            assertEquals('-', a.read().turn());
            try (Player replacement = new Player(port)) {
                assertEquals("---------", replacement.read().board());
                assertNotEquals('-', a.read().turn());
            }
        } finally { server.close(); }
    }
}
