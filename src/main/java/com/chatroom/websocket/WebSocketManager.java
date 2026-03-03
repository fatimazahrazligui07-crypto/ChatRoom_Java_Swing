package com.chatroom.websocket;

import com.chatroom.utils.Config;
import com.google.gson.JsonObject;

import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class WebSocketManager {
    private static WebSocketManager instance;
    private WebSocketClientWrapper client;
    private final List<ConnectionListener> connectionListeners = new CopyOnWriteArrayList<>();
    private final List<MessageListener> messageListeners = new CopyOnWriteArrayList<>();
    private boolean connected = false;
    private boolean authenticated = false;
    private long userId = -1;
    private String username = "";
    private List<Map<String, Object>> onlineUsers = new CopyOnWriteArrayList<>();

    private WebSocketManager() {
    }

    public static synchronized WebSocketManager getInstance() {
        if (instance == null) {
            instance = new WebSocketManager();
        }
        return instance;
    }

    public synchronized void connect() {
        if (connected) {
            return;
        }

        try {
            String host = Config.getWebSocketHost();
            int port = Config.getWebSocketPort();
            String wsUrl = "ws://" + host + ":" + port;
            System.out.println("[WebSocket Manager] Connecting to " + wsUrl);

            client = new WebSocketClientWrapper(wsUrl);
            client.addListener((action, data) -> {
                if ("CONNECTED".equals(action)) {
                    connected = true;
                    notifyConnectionListeners(true);
                } else if ("DISCONNECTED".equals(action)) {
                    connected = false;
                    authenticated = false;
                    notifyConnectionListeners(false);
                } else if ("ONLINE_USERS".equals(action)) {
                    if (data != null && data.has("users")) {
                        updateOnlineUsers(data);
                        notifyMessageListeners(data);
                    }
                } else if ("LOGIN_SUCCESS".equals(action) || "REGISTER_SUCCESS".equals(action)) {
                    if (data != null && data.has("userId")) {
                        userId = data.get("userId").getAsLong();
                        authenticated = true;
                        if (data.has("username")) {
                            username = data.get("username").getAsString();
                        }
                        System.out.println("[WebSocket Manager] " + action + " - userId=" + userId + ", username=" + username);
                    }
                    notifyMessageListeners(data);
                } else if ("LOGIN_FAILED".equals(action)) {
                    System.out.println("[WebSocket Manager] LOGIN_FAILED: " + (data != null ? data.get("error") : "Unknown error"));
                    notifyMessageListeners(data);
                } else if ("NEW_MESSAGE".equals(action)) {
                    notifyMessageListeners(data);
                } else {
                    notifyMessageListeners(data);
                }
            });
            client.connect();
        } catch (URISyntaxException e) {
            System.out.println("[WebSocket Manager ERROR] " + e.getMessage());
        }
    }

    public synchronized void disconnect() {
        if (client != null && connected) {
            try {
                client.logout();
                client.close();
                connected = false;
                authenticated = false;
                notifyConnectionListeners(false);
            } catch (Exception e) {
                System.out.println("[WebSocket Manager ERROR] " + e.getMessage());
            }
        }
    }

    public void authenticateViaWebSocket(String username, String password) {
        if (client != null && client.isOpen()) {
            client.authenticate(username, password);
        }
    }

    public void registerViaWebSocket(String username, String phone, String password) {
        if (client != null && client.isOpen()) {
            client.register(username, phone, password);
        }
    }

    public void login(long userId) {
        if (client != null && client.isOpen()) {
            System.out.println("[WebSocket Manager] Logging in user: " + userId);
            client.login(userId);
        } else {
            System.err.println("[WebSocket Manager ERROR] WebSocket not connected for login");
        }
    }

    public void sendMessage(long conversationId, String content) {
        if (client != null && client.isOpen()) {
            if (userId <= 0) {
                System.err.println("[WebSocket Manager WARNING] Sending message with userId: " + userId);
                // Don't block - let server validate
            }
            client.sendMessage(conversationId, content);
        } else {
            System.err.println("[WebSocket Manager ERROR] WebSocket is not connected");
        }
    }

    public void getConversations() {
        if (client != null && client.isOpen()) {
            client.getConversations();
        }
    }

    public void getMessages(long conversationId) {
        if (client != null && client.isOpen()) {
            client.getMessages(conversationId);
        }
    }

    public void deleteMessage(long messageId, long conversationId) {
        if (client != null && client.isOpen()) {
            client.deleteMessage(messageId, conversationId);
        }
    }

    public boolean isConnected() {
        return connected && client != null && client.isOpen();
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public List<Map<String, Object>> getOnlineUsers() {
        return new ArrayList<>(onlineUsers);
    }

    private void updateOnlineUsers(JsonObject data) {
        onlineUsers.clear();
        if (data.has("users")) {
            com.google.gson.JsonArray usersArray = data.getAsJsonArray("users");
            for (int i = 0; i < usersArray.size(); i++) {
                Map<String, Object> user = new java.util.HashMap<>();
                com.google.gson.JsonObject userObj = usersArray.get(i).getAsJsonObject();
                if (userObj.has("id")) {
                    user.put("id", userObj.get("id").getAsLong());
                }
                if (userObj.has("username")) {
                    user.put("username", userObj.get("username").getAsString());
                }
                if (userObj.has("status")) {
                    user.put("status", userObj.get("status").getAsString());
                }
                onlineUsers.add(user);
            }
        }
    }

    public void addConnectionListener(ConnectionListener listener) {
        connectionListeners.add(listener);
    }

    public void removeConnectionListener(ConnectionListener listener) {
        connectionListeners.remove(listener);
    }

    public void addMessageListener(MessageListener listener) {
        messageListeners.add(listener);
    }

    public void removeMessageListener(MessageListener listener) {
        messageListeners.remove(listener);
    }

    private void notifyConnectionListeners(boolean connected) {
        for (ConnectionListener listener : connectionListeners) {
            listener.onConnectionStatusChanged(connected);
        }
    }

    private void notifyMessageListeners(JsonObject data) {
        for (MessageListener listener : messageListeners) {
            listener.onMessageReceived(data);
        }
    }

    public interface ConnectionListener {
        void onConnectionStatusChanged(boolean connected);
    }

    public interface MessageListener {
        void onMessageReceived(JsonObject data);
    }
}
