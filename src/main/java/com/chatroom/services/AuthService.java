package com.chatroom.services;

import com.chatroom.database.DatabaseManager;
import com.chatroom.models.User;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    public static User login(String username, String password) {
        User user = DatabaseManager.getUserByUsername(username);
        if (user != null && BCrypt.checkpw(password, user.getPassword())) {
            user.login();
            return user;
        }
        return null;
    }

    public static boolean register(String username, String phone, String password) {
        // Check if user already exists
        if (DatabaseManager.getUserByUsername(username) != null) {
            return false;
        }

        if (DatabaseManager.getUserByPhone(phone) != null) {
            return false;
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(username, phone, hashedPassword);
        return DatabaseManager.createUser(user);
    }

    public static void logout(User user) {
        user.logout();
    }

    public static boolean validatePassword(String password) {
        return password.length() >= 6;
    }

    public static boolean validateEmail(String email) {
        return email.contains("@") && email.contains(".");
    }

    public static boolean validateUsername(String username) {
        return username.length() >= 3 && username.length() <= 50;
    }

    public static boolean validatePhone(String phone) {
        return phone.length() >= 10 && phone.length() <= 20;
    }
}
