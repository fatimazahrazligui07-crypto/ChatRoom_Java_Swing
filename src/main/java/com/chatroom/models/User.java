package com.chatroom.models;

import java.time.LocalDateTime;

public class User {
    private long id;
    private String username;
    private String phone;
    private String email;
    private String password;
    private Status status;
    private String avatar;
    private LocalDateTime lastLogin;

    public User() {}

    public User(String username, String phone, String password) {
        this.username = username;
        this.phone = phone;
        this.password = password;
        this.email = username + "@chatroom.local";
        this.status = Status.OFFLINE;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public void login() {
        this.status = Status.ONLINE;
        this.lastLogin = LocalDateTime.now();
    }

    public void logout() {
        this.status = Status.OFFLINE;
    }

    public void sendMessage() {
        // Logic for sending message
    }
}
