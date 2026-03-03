package com.chatroom.ui;

import com.chatroom.database.DatabaseManager;
import com.chatroom.models.Contact;
import com.chatroom.models.Message;
import com.chatroom.models.MessageStatus;
import com.chatroom.models.User;
import com.chatroom.models.Status;
import com.chatroom.websocket.WebSocketManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import java.awt.Image;


public class MainFrame extends JFrame implements WebSocketManager.MessageListener {
    private User currentUser;
    private JList<Contact> contactList;
    private DefaultListModel<Contact> contactListModel;
    private JPanel chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JLabel chatHeaderLabel;
    private Contact selectedContact;
    private long currentConversationId = -1;
    private Map<Long, String> lastMessageCache;

    // Variables pour gérer le refresh
    private volatile boolean isRefreshing = false;
    private long lastRefreshTime = 0;
    private static final long REFRESH_COOLDOWN = 1000; // 1 seconde de cooldown

    // Palette de couleurs basée sur l'image
    private static final Color COLOR_PURPLE_HEADER = new Color(125, 121, 154); // #7d799a
    private static final Color COLOR_PINK_ACCENT = new Color(255, 145, 145); // Rose corail
    private static final Color COLOR_SOFT_PINK_BG = new Color(255, 237, 237); // #ffeded
    private static final Color COLOR_WHITE = Color.WHITE;
    private static final Color COLOR_INPUT_BG = new Color(245, 245, 245); // Gris clair pour la barre de saisie
    private static final String PLACEHOLDER_TEXT = "Taper un message...";

    public MainFrame(User user) {
        this.currentUser = user;
        this.lastMessageCache = new HashMap<>();

        setTitle("Chattie - " + user.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initUI();
        WebSocketManager.getInstance().addMessageListener(this);

        if (!WebSocketManager.getInstance().isConnected()) {
            WebSocketManager.getInstance().connect();
        }

        try {
            Thread.sleep(500);
            WebSocketManager.getInstance().login(currentUser.getId());
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        refreshContactList();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COLOR_SOFT_PINK_BG);

        // Header Principal
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_PURPLE_HEADER);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Logo image réduit pour le header
        try {
            ImageIcon originalIcon = new ImageIcon(getClass().getResource("/images/logo-removebg-preview.png"));
            Image scaledImage = originalIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));

            JLabel titleLabel = new JLabel("Chattie");
            titleLabel.setFont(new Font("Brush Script MT", Font.ITALIC, 28)); // Italic + taille plus grande
            titleLabel.setForeground(Color.WHITE);

            // Panel horizontal pour mettre logo et texte côte à côte
            JPanel logoTextPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            logoTextPanel.setOpaque(false); // transparent pour voir le header
            logoTextPanel.add(logoLabel);
            logoTextPanel.add(titleLabel);

            headerPanel.add(logoTextPanel, BorderLayout.WEST);

        } catch (Exception e) {
            JLabel titleLabel = new JLabel("Chattie");
            titleLabel.setFont(new Font("Brush Script MT", Font.ITALIC, 28));
            titleLabel.setForeground(Color.WHITE);
            headerPanel.add(titleLabel, BorderLayout.WEST);
        }



        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton addContactButton = createStyledButton("+ Ajouter", COLOR_PINK_ACCENT);
        addContactButton.addActionListener(e -> handleAddContact());
        buttonPanel.add(addContactButton);

        JButton disconnectButton = createStyledButton("Déconnexion", COLOR_PINK_ACCENT);
        disconnectButton.addActionListener(e -> handleDisconnect());
        buttonPanel.add(disconnectButton);

        headerPanel.add(buttonPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setBorder(null);
        splitPane.setDividerSize(1);

        // Panneau gauche: Liste des contacts
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(COLOR_WHITE);

        JLabel contactsLabel = new JLabel("Messages récents");
        contactsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        contactsLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        leftPanel.add(contactsLabel, BorderLayout.NORTH);

        contactListModel = new DefaultListModel<>();
        contactList = new JList<>(contactListModel);
        contactList.setBackground(COLOR_WHITE);
        contactList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactList.setCellRenderer(new ContactListCellRenderer(lastMessageCache));
        contactList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                openChat();
            }
        });

        JScrollPane leftScroll = new JScrollPane(contactList);
        leftScroll.setBorder(null);
        leftPanel.add(leftScroll, BorderLayout.CENTER);

        // Panneau droit: Conversation
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(COLOR_SOFT_PINK_BG);

        // Header de la conversation
        JPanel chatHeaderPanel = new JPanel(new BorderLayout());
        chatHeaderPanel.setBackground(COLOR_PURPLE_HEADER);
        chatHeaderPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        chatHeaderLabel = new JLabel("Sélectionnez un contact");
        chatHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        chatHeaderLabel.setForeground(COLOR_WHITE);
        chatHeaderPanel.add(chatHeaderLabel, BorderLayout.WEST);

        rightPanel.add(chatHeaderPanel, BorderLayout.NORTH);

        // Zone de chat
        chatArea = new JPanel();
        chatArea.setLayout(new BoxLayout(chatArea, BoxLayout.Y_AXIS));
        chatArea.setBackground(COLOR_WHITE);

        JPanel chatContainer = new JPanel(new BorderLayout());
        chatContainer.add(chatArea, BorderLayout.NORTH);
        chatContainer.setBackground(COLOR_WHITE);

        JScrollPane chatScroll = new JScrollPane(chatContainer);
        chatScroll.setBorder(null);
        chatScroll.getVerticalScrollBar().setUnitIncrement(16);
        rightPanel.add(chatScroll, BorderLayout.CENTER);

        // Panneau de saisie
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(COLOR_WHITE);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(240, 240, 240)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Barre de saisie stylisée avec gris clair et placeholder
        messageField = new JTextField(PLACEHOLDER_TEXT);
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setBackground(COLOR_INPUT_BG);
        messageField.setForeground(Color.GRAY);
        messageField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        messageField.setEnabled(false);

        // Gestion du placeholder
        messageField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (messageField.getText().equals(PLACEHOLDER_TEXT)) {
                    messageField.setText("");
                    messageField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (messageField.getText().isEmpty()) {
                    messageField.setForeground(Color.GRAY);
                    messageField.setText(PLACEHOLDER_TEXT);
                }
            }
        });

        messageField.addActionListener(e -> sendMessage());
        inputPanel.add(messageField, BorderLayout.CENTER);

        sendButton = createStyledButton("Envoyer", COLOR_PINK_ACCENT);
        sendButton.setEnabled(false);
        sendButton.addActionListener(e -> sendMessage());
        inputPanel.add(sendButton, BorderLayout.EAST);

        rightPanel.add(inputPanel, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 15, 8, 15));
        return btn;
    }

    private void refreshContactList() {
        // Éviter les appels multiples simultanés
        if (isRefreshing) {
            return;
        }

        // Limiter la fréquence des refresh (cooldown)
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastRefreshTime < REFRESH_COOLDOWN) {
            return;
        }

        isRefreshing = true;
        lastRefreshTime = currentTime;

        new Thread(() -> {
            try {
                List<Contact> contacts = DatabaseManager.getUserContacts(currentUser.getId());
                SwingUtilities.invokeLater(() -> {
                    try {
                        // Enregistrer l'ID du contact sélectionné avant de vider la liste
                        long selectedId = (selectedContact != null) ? selectedContact.getContactId() : -1;

                        contactListModel.clear();
                        int newSelectedIndex = -1;
                        for (int i = 0; i < contacts.size(); i++) {
                            Contact contact = contacts.get(i);
                            contactListModel.addElement(contact);
                            // Trouver le nouvel index du contact précédemment sélectionné
                            if (contact.getContactId() == selectedId) {
                                newSelectedIndex = i;
                            }
                        }

                        // Resélectionner le contact sans déclencher l'événement
                        if (newSelectedIndex != -1) {
                            final int indexToSelect = newSelectedIndex;
                            // Temporairement retirer le listener pour éviter de déclencher openChat()
                            var listeners = contactList.getListSelectionListeners();
                            for (var listener : listeners) {
                                contactList.removeListSelectionListener(listener);
                            }

                            contactList.setSelectedIndex(indexToSelect);

                            // Remettre les listeners
                            for (var listener : listeners) {
                                contactList.addListSelectionListener(listener);
                            }
                        }
                    } finally {
                        isRefreshing = false;
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                isRefreshing = false;
            }
        }).start();
    }

    private void openChat() {
        selectedContact = contactList.getSelectedValue();
        if (selectedContact == null) return;

        chatHeaderLabel.setText(selectedContact.getContactUsername());
        messageField.setEnabled(true);
        sendButton.setEnabled(true);

        currentConversationId = getOrCreateConversation();

        // Marquer les messages comme lus
        DatabaseManager.markMessagesAsRead(currentConversationId, currentUser.getId());

        // Charger les messages
        loadInitialMessages();

        // Refresh UNE SEULE FOIS pour mettre à jour le badge
        refreshContactList();
    }

    private long getOrCreateConversation() {
        long userId1 = currentUser.getId();
        long userId2 = selectedContact.getContactId();

        long conversationId = DatabaseManager.getConversationId(userId1, userId2);
        if (conversationId == -1) {
            conversationId = DatabaseManager.createConversation(userId1, userId2);
        }
        return conversationId;
    }

    private void loadInitialMessages() {
        Contact contact = selectedContact;
        new Thread(() -> {
            try {
                List<Message> messages = DatabaseManager.getConversationMessages(currentConversationId);
                SwingUtilities.invokeLater(() -> displayMessages(messages, contact));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void displayMessages(List<Message> messages, Contact contact) {
        chatArea.removeAll();

        for (Message msg : messages) {
            boolean isSender = msg.getSenderId() == currentUser.getId();
            MessageBubble bubble = new MessageBubble(msg, isSender, null);
            chatArea.add(bubble);
        }

        chatArea.revalidate();
        chatArea.repaint();

        // Forcer le scroll vers le bas après l'ajout des messages
        SwingUtilities.invokeLater(() -> {
            if (chatArea.getParent() != null && chatArea.getParent().getParent() instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) chatArea.getParent().getParent();
                JScrollBar vertical = scrollPane.getVerticalScrollBar();
                vertical.setValue(vertical.getMaximum());
            }
        });
    }

    private void sendMessage() {
        String content = messageField.getText().trim();
        if (content.isEmpty() || content.equals(PLACEHOLDER_TEXT) || selectedContact == null) return;

        messageField.setText("");
        WebSocketManager.getInstance().sendMessage(currentConversationId, content);
    }

    private void handleAddContact() {
        AddContactDialog dialog = new AddContactDialog(this, currentUser.getId());
        dialog.setVisible(true);
        if (dialog.getSelectedUser() != null) {
            refreshContactList();
        }
    }

    private void handleDisconnect() {
        WebSocketManager.getInstance().disconnect();
        setVisible(false);
        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        dispose();
    }

    @Override
    public void onMessageReceived(JsonObject data) {
        if (data != null && data.has("action")) {
            String action = data.get("action").getAsString();

            if ("NEW_MESSAGE".equals(action)) {
                long convId = data.get("conversationId").getAsLong();
                SwingUtilities.invokeLater(() -> {
                    if (convId == currentConversationId && selectedContact != null) {
                        // Recharger uniquement les messages, pas toute la liste
                        loadInitialMessages();
                        // Marquer comme lu si la conversation est ouverte
                        DatabaseManager.markMessagesAsRead(currentConversationId, currentUser.getId());
                    }
                    // Refresh de la liste uniquement si le message n'est pas pour la conversation actuelle
                    if (convId != currentConversationId) {
                        refreshContactList();
                    }
                });
            } else if ("ONLINE_USERS".equals(action)) {
                // Refresh avec cooldown pour éviter trop d'appels
                SwingUtilities.invokeLater(this::refreshContactList);
            } else if ("MESSAGE_DELETED".equals(action)) {
                long convId = data.get("conversationId").getAsLong();
                if (convId == currentConversationId) {
                    long messageId = data.get("messageId").getAsLong();
                    SwingUtilities.invokeLater(() -> {
                        for (Component c : chatArea.getComponents()) {
                            if (c instanceof MessageBubble) {
                                MessageBubble bubble = (MessageBubble) c;
                                if (bubble.getMessageId() == messageId) {
                                    bubble.markAsDeleted();
                                    break;
                                }
                            }
                        }
                    });
                }
            }
        }
    }

    // Classe pour créer un badge circulaire
    private static class CircleBadge extends JPanel {
        private String text;
        private Color bgColor;

        public CircleBadge(String text, Color bgColor) {
            this.text = text;
            this.bgColor = bgColor;
            setOpaque(false);
            setPreferredSize(new Dimension(24, 24));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Dessiner le cercle
            g2.setColor(bgColor);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);

            // Dessiner le texte
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getAscent();
            int x = (getWidth() - textWidth) / 2;
            int y = (getHeight() + textHeight) / 2 - 2;
            g2.drawString(text, x, y);

            g2.dispose();
        }
    }

    private static class ContactListCellRenderer extends DefaultListCellRenderer {
        private Map<Long, String> lastMessageCache;
        private static final Color COLOR_SELECTED = new Color(255, 237, 237);
        private static final Color COLOR_PURPLE_TEXT = new Color(125, 121, 154);

        public ContactListCellRenderer(Map<Long, String> lastMessageCache) {
            this.lastMessageCache = lastMessageCache;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            Contact contact = (Contact) value;

            JPanel panel = new JPanel(new BorderLayout(15, 5));
            panel.setBackground(isSelected ? COLOR_SELECTED : Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

            CircleAvatar avatar = new CircleAvatar(45, contact.getContactUsername(),
                    isSelected ? COLOR_PURPLE_TEXT : new Color(200, 200, 200));
            panel.add(avatar, BorderLayout.WEST);

            JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
            infoPanel.setOpaque(false);

            JLabel nameLabel = new JLabel(contact.getContactUsername());
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
            nameLabel.setForeground(COLOR_PURPLE_TEXT);

            JLabel statusLabel = new JLabel(contact.getContactStatus() == Status.ONLINE ? "● En ligne" : "○ Hors ligne");
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            statusLabel.setForeground(contact.getContactStatus() == Status.ONLINE ? new Color(46, 204, 113) : Color.GRAY);

            infoPanel.add(nameLabel);
            infoPanel.add(statusLabel);

            panel.add(infoPanel, BorderLayout.CENTER);

            // Badge de notification circulaire
            int unreadCount = contact.getUnreadCount();
            if (unreadCount > 0) {
                String badgeText = unreadCount > 99 ? "99+" : String.valueOf(unreadCount);
                CircleBadge badge = new CircleBadge(badgeText, COLOR_PINK_ACCENT);
                panel.add(badge, BorderLayout.EAST);
            }

            return panel;
        }
    }
}