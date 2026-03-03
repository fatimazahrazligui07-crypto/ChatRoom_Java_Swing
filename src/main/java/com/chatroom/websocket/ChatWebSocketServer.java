package com.chatroom.websocket;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.chatroom.database.DatabaseManager;
import com.chatroom.models.User;
import com.chatroom.models.Message;
import com.chatroom.models.Status;
import com.chatroom.services.AuthService;
import com.chatroom.services.UserService;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import org.mindrot.jbcrypt.BCrypt;

import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketServer extends WebSocketServer {
    private static final Gson gson = new Gson();
    private static final Map<Long, Set<WebSocket>> userSockets = new ConcurrentHashMap<>();
    private static final Map<WebSocket, Long> socketUsers = new ConcurrentHashMap<>();
    private static final Set<WebSocket> allConnections = ConcurrentHashMap.newKeySet();  // Track all connections

    public ChatWebSocketServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onStart() {
        System.out.println("[WebSocket] Server started on port " + this.getPort());
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        allConnections.add(conn);
        System.out.println("[WebSocket] New connection: " + conn.getRemoteSocketAddress() + " (Total: " + allConnections.size() + ")");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        try {
            JsonObject jsonObject = gson.fromJson(message, JsonObject.class);
            String action = jsonObject.get("action").getAsString();

            switch (action) {
                case "REGISTER":
                    handleRegister(conn, jsonObject);
                    break;
                case "LOGIN":
                    handleLogin(conn, jsonObject);
                    break;
                case "LOGOUT":
                    handleLogout(conn);
                    break;
                case "SEND_MESSAGE":
                    handleSendMessage(conn, jsonObject);
                    break;
                case "GET_CONVERSATIONS":
                    handleGetConversations(conn, jsonObject);
                    break;
                case "GET_MESSAGES":
                    handleGetMessages(conn, jsonObject);
                    break;
                case "DELETE_MESSAGE":
                    handleDeleteMessage(conn, jsonObject);
                    break;
                default:
                    System.out.println("[WebSocket] Unknown action: " + action);
            }
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        allConnections.remove(conn);
        handleLogout(conn);
        System.out.println("[WebSocket] Connection closed: " + conn.getRemoteSocketAddress() + " (Remaining: " + allConnections.size() + ")");
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.out.println("[WebSocket ERROR] " + ex.getMessage());
        ex.printStackTrace();
    }

    private void handleRegister(WebSocket conn, JsonObject json) {
        try {
            String username = json.get("username").getAsString();
            String phone = json.get("phone").getAsString();
            String password = json.get("password").getAsString();

            // Check validation
            if (!AuthService.validateUsername(username) ||
                    !AuthService.validatePhone(phone) ||
                    !AuthService.validatePassword(password)) {
                JsonObject response = new JsonObject();
                response.addProperty("action", "REGISTER_FAILED");
                response.addProperty("error", "Validation failed");
                conn.send(gson.toJson(response));
                return;
            }

            // Check if user exists
            if (DatabaseManager.getUserByUsername(username) != null ||
                    DatabaseManager.getUserByPhone(phone) != null) {
                JsonObject response = new JsonObject();
                response.addProperty("action", "REGISTER_FAILED");
                response.addProperty("error", "User already exists");
                conn.send(gson.toJson(response));
                return;
            }

            // Register user
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            User user = new User(username, phone, hashedPassword);
            boolean success = DatabaseManager.createUser(user);

            JsonObject response = new JsonObject();
            if (success) {
                response.addProperty("action", "REGISTER_SUCCESS");
                response.addProperty("message", "Registration successful");
            } else {
                response.addProperty("action", "REGISTER_FAILED");
                response.addProperty("error", "Registration error");
            }
            conn.send(gson.toJson(response));
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] Register: " + e.getMessage());
            JsonObject response = new JsonObject();
            response.addProperty("action", "REGISTER_FAILED");
            response.addProperty("error", e.getMessage());
            conn.send(gson.toJson(response));
        }
    }

    private void handleLogin(WebSocket conn, JsonObject json) {
        try {
            long userId = -1;

            // Handle two cases:
            // 1. LOGIN with username/password (initial authentication)
            // 2. LOGIN with userId (session continuation)
            if (json.has("userId")) {
                userId = json.get("userId").getAsLong();
                System.out.println("[WebSocket] Login attempt with userId: " + userId);
            } else if (json.has("username") && json.has("password")) {
                String username = json.get("username").getAsString();
                String password = json.get("password").getAsString();

                User user = DatabaseManager.getUserByUsername(username);
                if (user != null && BCrypt.checkpw(password, user.getPassword())) {
                    userId = user.getId();
                    System.out.println("[WebSocket] Login attempt with username: " + username);
                } else {
                    JsonObject response = new JsonObject();
                    response.addProperty("action", "LOGIN_FAILED");
                    response.addProperty("error", "Invalid credentials");
                    conn.send(gson.toJson(response));
                    return;
                }
            } else {
                JsonObject response = new JsonObject();
                response.addProperty("action", "LOGIN_FAILED");
                response.addProperty("error", "Missing login parameters");
                conn.send(gson.toJson(response));
                return;
            }

            // Validate userId
            if (userId <= 0) {
                JsonObject response = new JsonObject();
                response.addProperty("action", "LOGIN_FAILED");
                response.addProperty("error", "Invalid user ID");
                conn.send(gson.toJson(response));
                return;
            }

            // Get user from database
            User user = UserService.getUserById(userId);
            if (user == null) {
                JsonObject response = new JsonObject();
                response.addProperty("action", "LOGIN_FAILED");
                response.addProperty("error", "User not found");
                conn.send(gson.toJson(response));
                return;
            }

            // Register socket connection for this user
            socketUsers.put(conn, userId);
            userSockets.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(conn);

            // Update user status to ONLINE
            DatabaseManager.updateUserStatus(userId, Status.ONLINE);
            System.out.println("[WebSocket] Login SUCCESS - User: " + user.getUsername() + " (ID: " + userId + ")");

            // Send success response
            JsonObject response = new JsonObject();
            response.addProperty("action", "LOGIN_SUCCESS");
            response.addProperty("userId", user.getId());
            response.addProperty("username", user.getUsername());
            response.addProperty("avatar", user.getAvatar());
            conn.send(gson.toJson(response));

            // Broadcast updated online users list
            broadcastOnlineUsers();
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] Login: " + e.getMessage());
            e.printStackTrace();
            JsonObject response = new JsonObject();
            response.addProperty("action", "LOGIN_FAILED");
            response.addProperty("error", e.getMessage());
            conn.send(gson.toJson(response));
        }
    }

    private void handleLogout(WebSocket conn) {
        Long userId = socketUsers.remove(conn);
        if (userId != null) {
            Set<WebSocket> sockets = userSockets.get(userId);
            if (sockets != null) {
                sockets.remove(conn);
                if (sockets.isEmpty()) {
                    userSockets.remove(userId);
                    DatabaseManager.updateUserStatus(userId, Status.OFFLINE);
                }
            }
            broadcastOnlineUsers();
        }
    }

    private void handleSendMessage(WebSocket conn, JsonObject json) {
        try {
            if (!json.has("senderId") || !json.has("conversationId") || !json.has("content")) {
                System.err.println("[WebSocket ERROR] Missing message parameters");
                return;
            }

            long senderId = json.get("senderId").getAsLong();
            long conversationId = json.get("conversationId").getAsLong();
            String content = json.get("content").getAsString();

            System.out.println("[WebSocket] Received SEND_MESSAGE: senderId=" + senderId + ", conversationId=" + conversationId + ", content=" + content);

            // Validate senderId from socket session if available
            Long sessionUserId = socketUsers.get(conn);
            if (sessionUserId != null && sessionUserId != senderId) {
                System.err.println("[WebSocket WARNING] senderId mismatch: session=" + sessionUserId + ", provided=" + senderId);
                // We use the session userId to be safer
                senderId = sessionUserId;
            }

            // Validate senderId
            if (senderId <= 0) {
                System.err.println("[WebSocket ERROR] Invalid senderId: " + senderId);
                JsonObject errorResponse = new JsonObject();
                errorResponse.addProperty("action", "SEND_MESSAGE_FAILED");
                errorResponse.addProperty("error", "Invalid sender ID");
                conn.send(gson.toJson(errorResponse));
                return;
            }

            // Verify that the sender exists in database
            User sender = UserService.getUserById(senderId);
            if (sender == null) {
                System.err.println("[WebSocket ERROR] Sender ID does not exist in database: " + senderId);
                JsonObject errorResponse = new JsonObject();
                errorResponse.addProperty("action", "SEND_MESSAGE_FAILED");
                errorResponse.addProperty("error", "Sender does not exist");
                conn.send(gson.toJson(errorResponse));
                return;
            }

            // Persister le message en base de données
            Message message = new Message();
            message.setSenderId(senderId);
            message.setConversationId(conversationId);
            message.setContent(content);
            message.setTimestamp(LocalDateTime.now());

            System.out.println("[WebSocket] Attempting to save message to DB for conversation: " + conversationId);
            boolean saved = DatabaseManager.sendMessage(senderId, conversationId, message);

            if (saved) {
                System.out.println("[WebSocket] Message saved successfully in DB");
                JsonObject broadcast = new JsonObject();
                broadcast.addProperty("action", "NEW_MESSAGE");
                broadcast.addProperty("conversationId", conversationId);
                broadcast.addProperty("senderId", senderId);
                broadcast.addProperty("content", content);
                broadcast.addProperty("timestamp", message.getTimestamp().toString());

                broadcastToConversationParticipants(conversationId, gson.toJson(broadcast));
            } else {
                System.err.println("[WebSocket ERROR] Failed to save message to database");
                JsonObject errorResponse = new JsonObject();
                errorResponse.addProperty("action", "SEND_MESSAGE_FAILED");
                errorResponse.addProperty("error", "Database save failed");
                conn.send(gson.toJson(errorResponse));
            }
        } catch (Exception e) {
            System.err.println("[WebSocket ERROR] Exception in handleSendMessage: " + e.getMessage());
            e.printStackTrace();
            try {
                JsonObject errorResponse = new JsonObject();
                errorResponse.addProperty("action", "SEND_MESSAGE_FAILED");
                errorResponse.addProperty("error", "Internal server error: " + e.getMessage());
                conn.send(gson.toJson(errorResponse));
            } catch (Exception ignored) {}
        }
    }

    private void handleGetConversations(WebSocket conn, JsonObject json) {
        try {
            long userId = json.get("userId").getAsLong();
            // Implémentation si nécessaire
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] Get conversations: " + e.getMessage());
        }
    }

    private void handleGetMessages(WebSocket conn, JsonObject json) {
        try {
            long conversationId = json.get("conversationId").getAsLong();
            // Implémentation si nécessaire
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] Get messages: " + e.getMessage());
        }
    }

    private void handleDeleteMessage(WebSocket conn, JsonObject json) {
        try {
            long messageId = json.get("messageId").getAsLong();
            long conversationId = json.get("conversationId").getAsLong();

            boolean success = DatabaseManager.deleteMessage(messageId);
            if (success) {
                JsonObject broadcast = new JsonObject();
                broadcast.addProperty("action", "MESSAGE_DELETED");
                broadcast.addProperty("messageId", messageId);
                broadcast.addProperty("conversationId", conversationId);
                broadcastToConversationParticipants(conversationId, gson.toJson(broadcast));
            }
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] Delete message: " + e.getMessage());
        }
    }

    private void broadcastToConversationParticipants(long conversationId, String message) {
        try {
            Set<Long> participants = DatabaseManager.getConversationParticipants(conversationId);
            if (participants != null) {
                for (Long participantId : participants) {
                    Set<WebSocket> sockets = userSockets.get(participantId);
                    if (sockets != null) {
                        for (WebSocket socket : sockets) {
                            if (socket.isOpen()) {
                                socket.send(message);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] Broadcast: " + e.getMessage());
        }
    }

    private void broadcastOnlineUsers() {
        try {
            List<User> onlineUsers = DatabaseManager.getAllUsers();
            onlineUsers.removeIf(u -> u.getStatus() != Status.ONLINE);

            System.out.println("[WebSocket] Broadcasting " + onlineUsers.size() + " online users to " + allConnections.size() + " connections");

            JsonObject message = new JsonObject();
            message.addProperty("action", "ONLINE_USERS");

            // Build users array without problematic fields
            com.google.gson.JsonArray usersArray = new com.google.gson.JsonArray();
            for (User user : onlineUsers) {
                JsonObject userObj = new JsonObject();
                userObj.addProperty("id", user.getId());
                userObj.addProperty("username", user.getUsername());
                userObj.addProperty("status", user.getStatus().toString());
                usersArray.add(userObj);
            }
            message.add("users", usersArray);

            String jsonMessage = gson.toJson(message);

            // Send to all connected clients
            for (WebSocket socket : allConnections) {
                if (socket.isOpen()) {
                    socket.send(jsonMessage);
                }
            }
        } catch (Exception e) {
            System.out.println("[WebSocket ERROR] Broadcast online users: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
