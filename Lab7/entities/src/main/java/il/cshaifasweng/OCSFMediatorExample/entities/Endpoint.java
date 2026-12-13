package il.cshaifasweng.OCSFMediatorExample.entities;

import java.net.URI;

public record Endpoint(String host, int port) {
    public static final int DEFAULT_PORT = 7300;

    public static int parsePort(String input) {
        try {
            int port = Integer.parseInt(input.strip());
            if (port >= 3000 && port <= 65535) return port;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Choose a port from 3000 to 65535.");
    }

    public static Endpoint parse(String input, String port) {
        String address = input.strip();
        if (!address.startsWith("[") && address.indexOf(':') != address.lastIndexOf(':')) {
            address = "[" + address + "]";
        }
        URI uri;
        try {
            uri = URI.create("tcp://" + address);
            if (uri.getHost() == null || uri.getUserInfo() != null || !uri.getPath().isEmpty()
                    || uri.getQuery() != null || uri.getFragment() != null || address.endsWith(":")) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Enter a server name or IP, optionally followed by :port.");
        }
        String host = uri.getHost();
        if (host.startsWith("[")) host = host.substring(1, host.length() - 1);
        return new Endpoint(host, parsePort(uri.getPort() == -1 ? port : Integer.toString(uri.getPort())));
    }
}
