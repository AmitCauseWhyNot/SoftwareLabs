package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.State;
import org.greenrobot.eventbus.EventBus;
import java.io.IOException;
import java.net.ConnectException;
import java.net.UnknownHostException;

final class SimpleClient extends AbstractClient {
    record Update(SimpleClient source, State state, String error) {}

    SimpleClient(String host, int port) { super(host, port); }

    private volatile boolean cancelled;

    void connect() {
        try {
            openConnection();
            if (cancelled) disconnect();
        } catch (UnknownHostException e) {
            failed("Server name not found. Try the server's Tailscale IP.");
        } catch (ConnectException e) {
            failed("Cannot connect. Check that server.jar is running on this port.");
        } catch (IOException e) {
            failed("Cannot connect. Check the server address and port.");
        }
    }

    @Override
    protected void handleMessageFromServer(Object message) {
        if (message instanceof State state) {
            EventBus.getDefault().post(new Update(this, state, null));
        }
    }

    void failed(String reason) {
        EventBus.getDefault().post(new Update(this, null, reason));
    }

    @Override
    protected void connectionException(Exception exception) { failed("Connection lost. Please reconnect."); }

    @Override
    protected void connectionClosed() { failed("Server disconnected."); }

    void disconnect() {
        cancelled = true;
        try { closeConnection(); }
        catch (IOException e) { System.err.println(e.getMessage()); }
    }
}
