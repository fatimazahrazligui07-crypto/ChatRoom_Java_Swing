package com.chatroom.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Conversation {
    private long id;
    private List<Long> participantIds;
    private LocalDateTime createdAt;

    public Conversation() {
        this.participantIds = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public List<Long> getParticipantIds() { return participantIds; }
    public void setParticipantIds(List<Long> participantIds) { this.participantIds = participantIds; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void addParticipant(long userId) {
        if (!participantIds.contains(userId)) {
            participantIds.add(userId);
        }
    }

    public void addMessage() {
        // Logic for adding message
    }
}
