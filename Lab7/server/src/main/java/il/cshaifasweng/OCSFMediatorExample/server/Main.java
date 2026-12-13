package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.Endpoint;
import il.cshaifasweng.OCSFMediatorExample.entities.Invite;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.entities.Relay;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.net.BindException;
import java.util.concurrent.CompletableFuture;

public class Main {
    public static void main(String[] args) {
        boolean window = System.console() == null && !GraphicsEnvironment.isHeadless();
        try {
            int port = args.length == 0 ? Endpoint.DEFAULT_PORT : Endpoint.parsePort(args[0]);
            if (ObjectInputFilter.Config.getSerialFilter() == null) {
                ObjectInputFilter.Config.setSerialFilter(ObjectInputFilter.Config.createFilter(
                        "maxdepth=2;" + Move.class.getName() + ";!*"));
            }
            new SimpleServer(port).listen();
            System.out.println("Host player: 127.0.0.1:" + port);
            if (window) SwingUtilities.invokeLater(() -> showServer(port));
            else startOnline(port, null, null);
        } catch (IOException | IllegalArgumentException e) {
            String message = e instanceof BindException
                    ? "Port already in use. Close the other server or choose a different port."
                    : e.getMessage();
            System.err.println(message);
            if (window) JOptionPane.showMessageDialog(null, message, "Server error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static void startOnline(int port, JTextField field, JButton button) {
        if (field != null) {
            field.setText("Getting an invite…");
            button.setEnabled(false);
        }
        CompletableFuture.runAsync(() -> {
            Invite invite = Invite.create();
            Runnable offline = () -> {
                System.err.println("Online relay unavailable. Local play still works.");
                if (field != null) SwingUtilities.invokeLater(() -> {
                    field.setText("Offline. Check your network.");
                    button.setText("Retry");
                    button.setEnabled(true);
                });
            };
            try {
                Relay.host(invite, port, offline);
                if (field == null) System.out.println("Guest invite: " + invite.code());
                else SwingUtilities.invokeLater(() -> {
                    field.setText(invite.code());
                    button.setText("Copy invite");
                    button.setEnabled(true);
                });
            } catch (IOException e) {
                e.printStackTrace();
                offline.run();
            }
        });
    }

    private static void showServer(int port) {
        JFrame frame = new JFrame("Tic Tac Toe  |  Server running");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        panel.add(new JLabel("1. Open client.jar here and connect to 127.0.0.1 on port " + port + "."));
        panel.add(new JLabel("2. Send this private invite to your friend to paste into client.jar."));
        JTextField field = new JTextField(29);
        field.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        field.setEditable(false);
        JButton button = new JButton("Copy invite");
        button.addActionListener(e -> {
            if (field.getText().startsWith("L7-")) {
                field.selectAll();
                field.copy();
                field.requestFocusInWindow();
            } else {
                startOnline(port, field, button);
            }
        });
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.add(field);
        row.add(button, BorderLayout.EAST);
        panel.add(row);
        panel.add(new JLabel("Keep this window open. Online games use the public EMQX relay."));
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        startOnline(port, field, button);
    }
}
