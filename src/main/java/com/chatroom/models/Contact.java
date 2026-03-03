package com.chatroom.models;

public class Contact {
    private long id;
    private long userId;
    private long contactId;
    private String contactUsername;
    private String contactPhone;
    private Status contactStatus;
    private String addedAt;
    private int unreadCount; // NOUVEAU CHAMP
    public Contact() {
    }

    public Contact(long id, long userId, long contactId, String contactUsername,
                   String contactPhone, Status contactStatus, String addedAt) {
        this.id = id;
        this.userId = userId;
        this.contactId = contactId;
        this.contactUsername = contactUsername;
        this.contactPhone = contactPhone;
        this.contactStatus = contactStatus;
        this.addedAt = addedAt;
        this.unreadCount = 0; // Initialisation
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getContactId() { return contactId; }
    public void setContactId(long contactId) { this.contactId = contactId; }

    public String getContactUsername() { return contactUsername; }
    public void setContactUsername(String contactUsername) { this.contactUsername = contactUsername; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public Status getContactStatus() { return contactStatus; }
    public void setContactStatus(Status status) { this.contactStatus = status; }

    // Alias for compatibility with some parts of the code
    public void setStatus(Status status) { this.contactStatus = status; }

    public String getAddedAt() { return addedAt; }
    public void setAddedAt(String addedAt) { this.addedAt = addedAt; }

    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }

    @Override
    public String toString() {
        return contactUsername + " (" + contactStatus + ")";
    }
}
