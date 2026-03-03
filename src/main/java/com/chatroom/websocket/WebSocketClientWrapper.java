package com.chatroom.websocket;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class WebSocketClientWrapper extends WebSocketClient {
    private static final Gson gson = new Gson();
    private final List<WebSocketListener> listeners = new CopyOnWriteArrayList<>();
    private long currentUserId = -1;

    public WebSocketClientWrapper(String url) throws URISyntaxException {
        super(new URI(url));
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("[WebSocket Client] Connected to server");
        notifyListeners("CONNECTED", null);
    }

    @Override
    public void onMessage(String message) {
        try {
            JsonObject json = gson.fromJson(message, JsonObject.class);
            String action = json.get("action").getAsString();
            notifyListeners(action, json);
        } catch (Exception e) {
            System.out.println("[WebSocket Client ERROR] " + e.getMessage());
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("[WebSocket Client] Disconnected: " + reason);
        notifyListeners("DISCONNECTED", null);
    }

    @Override
    public void onError(Exception ex) {
        System.out.println("[WebSocket Client ERROR] " + ex.getMessage());
        notifyListeners("ERROR", null);
    }

    public void authenticate(String username, String password) {
        JsonObject json = new JsonObject();
        json.addProperty("action", "LOGIN");
        json.addProperty("username", username);
        json.addProperty("password", password);
        this.send(gson.toJson(json));
    }

    public void register(String username, String phone, String password) {
        JsonObject json = new JsonObject();
        json.addProperty("action", "REGISTER");
        json.addProperty("username", username);
        json.addProperty("phone", phone);
        json.addProperty("password", password);
        this.send(gson.toJson(json));
    }

    public void login(long userId) {
        this.currentUserId = userId;
        JsonObject json = new JsonObject();
        json.addProperty("action", "LOGIN");
        json.addProperty("userId", userId);
        this.send(gson.toJson(json));
    }

    public void logout() {
        JsonObject json = new JsonObject();
        json.addProperty("action", "LOGOUT");
        this.send(gson.toJson(json));
        this.currentUserId = -1;
    }

    public void sendMessage(long conversationId, String content) {
        // Validate that we have a valid userId before sending
        if (currentUserId <= 0) {
            System.err.println("[WebSocket Client WARNING] Sending message with userId: " + currentUserId);
            // Don't block - let server validate
        }

        JsonObject json = new JsonObject();
        json.addProperty("action", "SEND_MESSAGE");
        json.addProperty("senderId", currentUserId);
        json.addProperty("conversationId", conversationId);
        json.addProperty("content", content);
        System.out.println("[WebSocket Client] Sending message with senderId=" + currentUserId + ", conversationId=" + conversationId);
        this.send(gson.toJson(json));
    }

    public void getConversations() {
        JsonObject json = new JsonObject();
        json.addProperty("action", "GET_CONVERSATIONS");
        json.addProperty("userId", currentUserId);
        this.send(gson.toJson(json));
    }

    public void getMessages(long conversationId) {
        JsonObject json = new JsonObject();
        json.addProperty("action", "GET_MESSAGES");
        json.addProperty("conversationId", conversationId);
        this.send(gson.toJson(json));
    }

    public void deleteMessage(long messageId, long conversationId) {
        JsonObject json = new JsonObject();
        json.addProperty("action", "DELETE_MESSAGE");
        json.addProperty("messageId", messageId);
        json.addProperty("conversationId", conversationId);
        this.send(gson.toJson(json));
    }

    public void addListener(WebSocketListener listener) {
        listeners.add(listener);
    }

    public void removeListener(WebSocketListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners(String action, JsonObject data) {
        for (WebSocketListener listener : listeners) {
            listener.onMessageReceived(action, data);
        }
    }

    public interface WebSocketListener {
        void onMessageReceived(String action, JsonObject data);
    }
}
