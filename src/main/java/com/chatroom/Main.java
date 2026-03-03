package com.chatroom;

import com.chatroom.ui.LoginFrame;
import com.chatroom.websocket.ChatWebSocketServer;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Setup modern Look and Feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf");
        }

        startWebSocketServer();

        // Start Swing UI
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }

    private static void startWebSocketServer() {
        new Thread(() -> {
            try {
                ChatWebSocketServer server = new ChatWebSocketServer(8080);
                server.start();
                System.out.println("[MAIN] WebSocket server started on port 8080");
            } catch (Exception e) {
                System.out.println("[MAIN ERROR] Failed to start WebSocket server: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
}
