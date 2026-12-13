package il.cshaifasweng.OCSFMediatorExample.entities;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.IOException;
import java.net.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.LockSupport;

// One guest connection. Both OCSF endpoints still speak their normal protocol over TCP.
public final class Relay implements MqttCallback {
    private final Invite invite;
    private final int serverPort;
    private final boolean host;
    private final MqttClient broker;
    private final String outbound;
    private final Runnable lost;
    private final Set<Long> seen = new HashSet<>();
    private long session;
    private int expected;
    private Socket peer;

    private Relay(Invite invite, int serverPort, Runnable lost)
            throws MqttException, GeneralSecurityException, IOException {
        this.invite = invite;
        this.serverPort = serverPort;
        this.lost = lost;
        host = serverPort != 0;
        session = host ? 0 : new SecureRandom().nextLong();
        outbound = invite.topic() + (host ? "/down" : "/up");
        MqttConnectOptions options = new MqttConnectOptions();
        options.setConnectionTimeout(7);
        options.setKeepAliveInterval(10);
        options.setHttpsHostnameVerificationEnabled(true);
        options.setWill(outbound, invite.seal(host, session, -1, new byte[0]), 1, false);
        if (System.getProperty("os.name").startsWith("Windows")) {
            KeyStore roots = KeyStore.getInstance("Windows-ROOT");
            roots.load(null, null);
            var trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trust.init(roots);
            SSLContext tls = SSLContext.getInstance("TLS");
            tls.init(null, trust.getTrustManagers(), null);
            options.setSocketFactory(tls.getSocketFactory());
        }
        broker = new MqttClient("ssl://broker.emqx.io:8883", MqttClient.generateClientId(), new MemoryPersistence());
        broker.setCallback(this);
        broker.setTimeToWait(10000);
        try {
            broker.connect(options);
            broker.subscribe(invite.topic() + (host ? "/up" : "/down"), 1);
        } catch (MqttException e) {
            shutdown();
            throw e;
        }
    }

    public static void host(Invite invite, int port, Runnable lost) throws IOException {
        try {
            new Relay(invite, port, lost);
        } catch (MqttException | GeneralSecurityException e) {
            throw new IOException("Cannot reach the online relay.", e);
        }
    }

    public static int join(Invite invite) throws IOException {
        try {
            Relay relay = new Relay(invite, 0, () -> {});
            try {
                var listener = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
                CompletableFuture.runAsync(() -> {
                    try (listener) {
                        listener.setSoTimeout(5000);
                        relay.attach(listener.accept(), relay.session);
                    } catch (IOException e) {
                        relay.shutdown();
                    }
                });
                return listener.getLocalPort();
            } catch (IOException e) {
                relay.shutdown();
                throw e;
            }
        } catch (MqttException | GeneralSecurityException e) {
            throw new IOException("Cannot reach the online relay.", e);
        }
    }

    private synchronized void attach(Socket socket, long id) {
        session = id;
        expected = 0;
        peer = socket;
        CompletableFuture.runAsync(() -> forward(socket, id));
    }

    private void forward(Socket socket, long id) {
        int sequence = 0;
        try (socket) {
            var input = socket.getInputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                // Group the small writes of one serialized move before waiting for a broker ACK.
                LockSupport.parkNanos(12_000_000);
                int extra = Math.min(input.available(), buffer.length - count);
                if (extra > 0) count += input.readNBytes(buffer, count, extra);
                byte[] frame = invite.seal(host, id, sequence++, Arrays.copyOf(buffer, count));
                broker.publish(outbound, frame, 1, false);
            }
        } catch (IOException | MqttException | GeneralSecurityException e) {
            if (!(e instanceof SocketException)) System.err.println(e.getMessage());
        } finally {
            synchronized (this) {
                if (peer == socket) peer = null;
            }
            try {
                if (broker.isConnected()) broker.publish(outbound, invite.seal(host, id, -1, new byte[0]), 1, false);
            } catch (MqttException | GeneralSecurityException e) {
                System.err.println(e.getMessage());
            }
            if (!host) shutdown();
        }
    }

    @Override
    public synchronized void messageArrived(String topic, MqttMessage message) {
        if (message.isRetained()) return;
        Invite.Frame frame;
        try {
            frame = invite.open(!host, message.getPayload());
        } catch (GeneralSecurityException e) {
            return;
        }
        try {
            if (host && peer == null && frame.sequence() == 0 && seen.add(frame.session())) {
                attach(new Socket("127.0.0.1", serverPort), frame.session());
            }
            if (peer == null) return;
            // A host's MQTT last will closes the active guest, regardless of session ID.
            if (!host && frame.session() == 0 && frame.sequence() == -1) {
                dropPeer();
                return;
            }
            if (frame.session() != session) return;
            if (frame.sequence() == -1) {
                dropPeer();
            } else if (frame.sequence() == expected) {
                peer.getOutputStream().write(frame.data());
                expected++;
            } else if (frame.sequence() > expected) {
                dropPeer();
            }
        } catch (IOException e) {
            dropPeer();
        }
    }

    private synchronized void dropPeer() {
        if (peer == null) return;
        try { peer.close(); }
        catch (IOException e) { System.err.println(e.getMessage()); }
        peer = null;
    }

    @Override public void connectionLost(Throwable cause) {
        dropPeer();
        lost.run();
        CompletableFuture.runAsync(this::shutdown);
    }

    @Override public void deliveryComplete(IMqttDeliveryToken token) {}

    private void shutdown() {
        try {
            if (broker.isConnected()) broker.disconnect(1000);
            broker.close(true);
        } catch (MqttException e) {
            System.err.println(e.getMessage());
        }
    }
}
