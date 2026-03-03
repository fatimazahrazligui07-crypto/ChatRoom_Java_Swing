package com.chatroom.ui;

import com.chatroom.models.Message;
import com.chatroom.websocket.WebSocketManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessageBubble extends JPanel {
    private boolean isSender;
    private String content;
    private String time;
    private boolean isDeleted;
    private long messageId;
    private long conversationId;

    // Palette de couleurs basée sur l'image
    private static final Color COLOR_SENDER_BUBBLE = new Color(255, 145, 145); // Rose corail (boutons/bulles envoyées)
    private static final Color COLOR_RECEIVER_BUBBLE = new Color(245, 245, 245); // Gris très clair / Blanc cassé
    private static final Color COLOR_SENDER_TEXT = Color.WHITE;
    private static final Color COLOR_RECEIVER_TEXT = new Color(80, 80, 80); // Gris foncé pour lisibilité
    private static final Color COLOR_TIME_SENDER = new Color(255, 255, 255, 180);
    private static final Color COLOR_TIME_RECEIVER = Color.GRAY;

    public MessageBubble(Message message, boolean isSender, Runnable onDeleteCallback) {
        this.messageId = message.getId();
        this.conversationId = message.getConversationId();
        this.isDeleted = message.isDeleted();
        this.content = isDeleted ? "Ce message a été supprimé" : message.getContent();
        this.isSender = isSender;
        this.time = message.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm"));

        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel bubble = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSender ? COLOR_SENDER_BUBBLE : COLOR_RECEIVER_BUBBLE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        bubble.setLayout(new BorderLayout(5, 2));
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        bubble.setOpaque(false);

        JPanel topPanel = new JPanel(new BorderLayout(5, 0));
        topPanel.setOpaque(false);

        JTextArea text = new JTextArea(content);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setFont(new Font("Segoe UI", isDeleted ? Font.ITALIC : Font.PLAIN, 14));
        text.setForeground(isDeleted ? Color.LIGHT_GRAY : (isSender ? COLOR_SENDER_TEXT : COLOR_RECEIVER_TEXT));
        text.setColumns(20);
        topPanel.add(text, BorderLayout.CENTER);

        if (isSender && !isDeleted) {
            JButton menuBtn = new JButton("⋮");
            menuBtn.setFont(new Font("Arial", Font.BOLD, 16));
            menuBtn.setBorderPainted(false);
            menuBtn.setContentAreaFilled(false);
            menuBtn.setFocusPainted(false);
            menuBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            menuBtn.setForeground(isSender ? Color.WHITE : Color.GRAY);
            menuBtn.setMargin(new Insets(0, 0, 0, 0));

            JPopupMenu popup = new JPopupMenu();
            JMenuItem deleteItem = new JMenuItem("Supprimer");
            deleteItem.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Voulez-vous vraiment supprimer ce message ?",
                        "Confirmation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    WebSocketManager.getInstance().deleteMessage(messageId, conversationId);
                }
            });
            popup.add(deleteItem);

            menuBtn.addActionListener(e -> popup.show(menuBtn, 0, menuBtn.getHeight()));
            topPanel.add(menuBtn, BorderLayout.EAST);
        }

        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLabel.setForeground(isSender ? COLOR_TIME_SENDER : COLOR_TIME_RECEIVER);
        timeLabel.setHorizontalAlignment(isSender ? SwingConstants.RIGHT : SwingConstants.LEFT);

        bubble.add(topPanel, BorderLayout.CENTER);
        bubble.add(timeLabel, BorderLayout.SOUTH);

        JPanel container = new JPanel(new FlowLayout(isSender ? FlowLayout.RIGHT : FlowLayout.LEFT));
        container.setOpaque(false);
        container.add(bubble);

        add(container, BorderLayout.CENTER);
    }

    public long getMessageId() {
        return messageId;
    }

    public void markAsDeleted() {
        this.isDeleted = true;
        updateUIOnDeletion(this);
        revalidate();
        repaint();
    }

    private void updateUIOnDeletion(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JTextArea) {
                JTextArea text = (JTextArea) c;
                text.setText("Ce message a été supprimé");
                text.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                text.setForeground(Color.LIGHT_GRAY);
            } else if (c instanceof JButton && ((JButton)c).getText().equals("⋮")) {
                c.setVisible(false);
            } else if (c instanceof Container) {
                updateUIOnDeletion((Container) c);
            }
        }
    }

    public MessageBubble(String content, LocalDateTime timestamp, boolean isSender) {
        this.content = content;
        this.isSender = isSender;
        this.isDeleted = false;
        this.time = timestamp.format(DateTimeFormatter.ofPattern("HH:mm"));

        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel bubble = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSender ? COLOR_SENDER_BUBBLE : COLOR_RECEIVER_BUBBLE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        bubble.setLayout(new BorderLayout(5, 2));
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        bubble.setOpaque(false);

        JTextArea text = new JTextArea(content);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text.setForeground(isSender ? COLOR_SENDER_TEXT : COLOR_RECEIVER_TEXT);
        text.setColumns(20);

        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        timeLabel.setForeground(isSender ? COLOR_TIME_SENDER : COLOR_TIME_RECEIVER);
        timeLabel.setHorizontalAlignment(isSender ? SwingConstants.RIGHT : SwingConstants.LEFT);

        bubble.add(text, BorderLayout.CENTER);
        bubble.add(timeLabel, BorderLayout.SOUTH);

        JPanel container = new JPanel(new FlowLayout(isSender ? FlowLayout.RIGHT : FlowLayout.LEFT));
        container.setOpaque(false);
        container.add(bubble);

        add(container, BorderLayout.CENTER);
    }
}
