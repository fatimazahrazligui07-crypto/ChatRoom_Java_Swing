package com.chatroom.models;

import java.time.LocalDateTime;

public class Message {
    private long id;
    private long senderId;
    private long conversationId;
    private String content;
    private MessageStatus status;
    private LocalDateTime timestamp;
    private boolean isDeleted;
    public Message() {}

    public Message(long senderId, long conversationId, String content) {
        this.senderId = senderId;
        this.conversationId = conversationId;
        this.content = content;
        this.status = MessageStatus.SENT;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSenderId() { return senderId; }
    public void setSenderId(long senderId) { this.senderId = senderId; }

    public long getConversationId() { return conversationId; }
    public void setConversationId(long conversationId) { this.conversationId = conversationId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public MessageStatus getStatus() { return status; }
    public void setStatus(MessageStatus status) { this.status = status; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public void markAsRead() {
        this.status = MessageStatus.READ;
    }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
}
