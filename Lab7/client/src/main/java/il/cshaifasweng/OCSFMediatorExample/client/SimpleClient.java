package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.State;
import il.cshaifasweng.OCSFMediatorExample.entities.Invite;
import il.cshaifasweng.OCSFMediatorExample.entities.Relay;
import org.greenrobot.eventbus.EventBus;
import java.io.IOException;
import java.net.ConnectException;
import java.net.UnknownHostException;

final class SimpleClient extends AbstractClient {
    record Update(SimpleClient source, State state, String error) {}

    private final Invite invite;

    SimpleClient(String host, int port) {
        super(host, port);
        invite = null;
    }

    SimpleClient(Invite invite) {
        super("127.0.0.1", 0);
        this.invite = invite;
    }

    private volatile boolean cancelled;

    void connect() {
        try {
            if (invite != null) setPort(Relay.join(invite));
            if (cancelled) return;
            openConnection();
            if (cancelled) disconnect();
        } catch (UnknownHostException e) {
            failed("Server name not found. Check the address.");
        } catch (ConnectException e) {
            failed("Cannot connect. Check that server.jar is running on this port.");
        } catch (IOException e) {
            failed(invite == null ? "Cannot connect. Check the server address and port."
                    : "Online connection failed. Check the invite and try again.");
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
