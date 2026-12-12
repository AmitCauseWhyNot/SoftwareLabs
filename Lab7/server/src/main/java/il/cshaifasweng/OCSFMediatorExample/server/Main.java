package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.net.NetworkInterface;
import java.net.Inet4Address;

public class Main {
    public static void main(String[] args) throws IOException {
        try {
            int port = args.length == 0 ? 3000 : Integer.parseInt(args[0]);
            if (port < 3000 || port > 65535) throw new NumberFormatException();
            new SimpleServer(port).listen();
            System.out.println("Tic Tac Toe listening on port " + port);
            NetworkInterface.networkInterfaces().flatMap(NetworkInterface::inetAddresses)
                .filter(ip -> ip instanceof Inet4Address && !ip.isLoopbackAddress())
                .forEach(ip -> System.out.println("Server address: " + ip.getHostAddress()));
        } catch (NumberFormatException e) {
            System.err.println("Choose a port between 3000 and 65535.");
            System.exit(1);
        }
    }
}
