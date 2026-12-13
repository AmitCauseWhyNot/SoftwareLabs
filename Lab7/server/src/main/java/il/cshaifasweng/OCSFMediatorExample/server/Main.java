package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.Endpoint;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.net.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        boolean window = System.console() == null && !GraphicsEnvironment.isHeadless();
        try {
            int port = args.length == 0 ? Endpoint.DEFAULT_PORT : Endpoint.parsePort(args[0]);
            if (ObjectInputFilter.Config.getSerialFilter() == null) {
                ObjectInputFilter.Config.setSerialFilter(ObjectInputFilter.Config.createFilter(
                        "maxdepth=2;" + Move.class.getName() + ";!*"));
            }
            Map<String, String> addresses = new LinkedHashMap<>();
            addresses.put("127.0.0.1:" + port, "This PC");
            for (NetworkInterface network : NetworkInterface.networkInterfaces().toList()) {
                if (!network.isUp() || network.isLoopback()) continue;
                boolean tail = String.valueOf(network.getDisplayName()).toLowerCase(java.util.Locale.ROOT).contains("tailscale");
                network.inetAddresses().filter(ip -> ip instanceof Inet4Address && !ip.isLinkLocalAddress())
                        .forEach(ip -> addresses.put(ip.getHostAddress() + ":" + port,
                                tail ? "Tailscale" : "Local IPv4"));
            }
            new SimpleServer(port).listen();
            System.out.println("Tic Tac Toe listening on port " + port);
            addresses.forEach((address, label) -> System.out.println(label + "  " + address));
            if (window) SwingUtilities.invokeLater(() -> showServer(addresses));
        } catch (IOException | IllegalArgumentException e) {
            String message = e instanceof BindException
                    ? "Port already in use. Close the other server or choose a different port."
                    : e.getMessage();
            System.err.println(message);
            if (window) JOptionPane.showMessageDialog(null, message, "Server error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static void showServer(Map<String, String> addresses) {
        JFrame frame = new JFrame("Tic Tac Toe  |  Server running");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        panel.add(new JLabel("Keep this window open. Run client.jar on both computers."));
        addresses.forEach((address, label) -> {
            JTextField field = new JTextField(address);
            field.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
            field.setEditable(false);
            JButton copy = new JButton("Copy address");
            copy.addActionListener(e -> {
                field.selectAll();
                field.copy();
                field.requestFocusInWindow();
            });
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.add(new JLabel(label), BorderLayout.WEST);
            row.add(field);
            row.add(copy, BorderLayout.EAST);
            panel.add(row);
        });
        panel.add(new JLabel("Different networks? Connect both PCs to Tailscale and use its address."));
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
