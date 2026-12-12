package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.State;
import org.greenrobot.eventbus.EventBus;
import java.io.IOException;

final class SimpleClient extends AbstractClient {
    record Update(SimpleClient source, State state, String error) {}

    SimpleClient(String host, int port) { super(host, port); }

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
        try { closeConnection(); }
        catch (IOException e) { System.err.println(e.getMessage()); }
    }
}
