package com.chatroom.ui;

import com.chatroom.database.DatabaseManager;
import com.chatroom.models.User;
import com.chatroom.services.MessageService;
import com.chatroom.services.UserService;
import com.chatroom.websocket.WebSocketManager;
import com.google.gson.JsonObject;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import com.chatroom.models.Message;

public class ChatFrame extends JFrame implements WebSocketManager.MessageListener {
    private User currentUser;
    private String otherUsername;
    private long conversationId;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;

    public ChatFrame(User currentUser, String otherUsername) {
        this.currentUser = currentUser;
        this.otherUsername = otherUsername;
        this.conversationId = getOrCreateConversation();

        setTitle("Chat avec " + otherUsername);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);

        initUI();
        loadInitialMessages(); // Charge les messages une seule fois au début

        WebSocketManager.getInstance().addMessageListener(this);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(250, 240, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(139, 127, 168));
        JLabel headerLabel = new JLabel(otherUsername);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Chat Area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(Color.WHITE);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(chatArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Input Panel
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBackground(new Color(250, 240, 245));

        messageField = new JTextField();
        messageField.setFont(new Font("Arial", Font.PLAIN, 12));
        messageField.addActionListener(e -> sendMessage());
        inputPanel.add(messageField, BorderLayout.CENTER);

        sendButton = new JButton("Envoyer");
        sendButton.setBackground(new Color(232, 180, 208));
        sendButton.setForeground(Color.WHITE);
        sendButton.addActionListener(e -> sendMessage());
        inputPanel.add(sendButton, BorderLayout.EAST);

        mainPanel.add(inputPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private long getOrCreateConversation() {
        User otherUser = DatabaseManager.getUserByUsername(otherUsername);
        if (otherUser != null) {
            // Vérifier si une conversation existe déjà
            long existingId = DatabaseManager.getConversationId(currentUser.getId(), otherUser.getId());
            if (existingId != -1) {
                return existingId;
            }
            // Sinon créer une nouvelle
            return DatabaseManager.createConversation(java.util.Arrays.asList(currentUser.getId(), otherUser.getId()));
        }
        return -1;
    }

    private void loadInitialMessages() {
        // Charger l'historique une seule fois
        new Thread(() -> {
            List<Message> messages = MessageService.getConversationMessages(conversationId);
            SwingUtilities.invokeLater(() -> {
                chatArea.setText("");
                for (Message msg : messages) {
                    User sender = UserService.getUserById(msg.getSenderId());
                    String senderName = (sender != null) ? sender.getUsername() : "Inconnu";
                    if (msg.getSenderId() == currentUser.getId()) senderName = "Vous";
                    chatArea.append(senderName + ": " + msg.getContent() + "\n");
                }
                // Scroll to bottom
                chatArea.setCaretPosition(chatArea.getDocument().getLength());
            });
        }).start();
    }

    private void sendMessage() {
        String content = messageField.getText().trim();
        if (content.isEmpty()) {
            return;
        }

        System.out.println("[ChatFrame] Sending message: conversationId=" + conversationId + ", content=" + content);
        System.out.println("[ChatFrame] Current user ID: " + currentUser.getId());
        System.out.println("[ChatFrame] WebSocketManager userId: " + WebSocketManager.getInstance().getUserId());

        // Envoyer via WebSocket
        WebSocketManager.getInstance().sendMessage(conversationId, content);
        messageField.setText("");
    }

    @Override
    public void onMessageReceived(JsonObject data) {
        if (data != null && data.has("action") && "NEW_MESSAGE".equals(data.get("action").getAsString())) {
            long convId = data.get("conversationId").getAsLong();
            if (convId == this.conversationId) {
                long senderId = data.get("senderId").getAsLong();
                String content = data.get("content").getAsString();
                
                SwingUtilities.invokeLater(() -> {
                    String senderName = senderId == currentUser.getId() ? "Vous" : otherUsername;
                    chatArea.append(senderName + ": " + content + "\n");
                    // Scroll to bottom
                    chatArea.setCaretPosition(chatArea.getDocument().getLength());
                });
            }
        }
    }
    
    @Override
    public void dispose() {
        WebSocketManager.getInstance().removeMessageListener(this);
        super.dispose();
    }
}
