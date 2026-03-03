package com.chatroom.services;

import com.chatroom.database.DatabaseManager;
import com.chatroom.models.Status;
import com.chatroom.models.User;
import java.util.List;

public class UserService {

    public static List<User> getAllUsers() {
        return DatabaseManager.getAllUsers();
    }

    public static User getUserById(long userId) {
        return DatabaseManager.getUserById(userId);
    }

    public static boolean updateUserStatus(long userId, Status status) {
        return DatabaseManager.updateUserStatus(userId, status);
    }

    public static List<User> getOnlineUsers() {
        List<User> users = getAllUsers();
        users.removeIf(u -> u.getStatus() != Status.ONLINE);
        return users;
    }

    public static List<User> getOfflineUsers() {
        List<User> users = getAllUsers();
        users.removeIf(u -> u.getStatus() != Status.OFFLINE);
        return users;
    }
}
