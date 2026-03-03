package com.chatroom.models;

import java.time.LocalDateTime;

public class Token {
    private long id;
    private long userId;
    private String token;
    private LocalDateTime expiryDate;

    public Token() {}

    public Token(long userId, String token, LocalDateTime expiryDate) {
        this.userId = userId;
        this.token = token;
        this.expiryDate = expiryDate;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }

    public boolean validateToken() {
        return LocalDateTime.now().isBefore(expiryDate);
    }
}
