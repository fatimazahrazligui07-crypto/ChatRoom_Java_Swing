package com.chatroom.database;

import com.chatroom.models.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DatabaseManager {

    // User Operations
    public static boolean createUser(User user) {
        String sql = "INSERT INTO users (username, phone, email, password, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPhone());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPassword());
            pstmt.setString(5, user.getStatus().toString());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur création utilisateur: " + e.getMessage());
            return false;
        }
    }

    public static User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPhone(rs.getString("phone"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setStatus(Status.valueOf(rs.getString("status")));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur recherche utilisateur: " + e.getMessage());
        }
        return null;
    }

    public static User getUserByPhone(String phone) {
        String sql = "SELECT * FROM users WHERE phone = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, phone);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPhone(rs.getString("phone"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setStatus(Status.valueOf(rs.getString("status")));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur recherche par téléphone: " + e.getMessage());
        }
        return null;
    }

    public static User getUserById(long userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPhone(rs.getString("phone"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setStatus(Status.valueOf(rs.getString("status")));
                user.setAvatar(rs.getString("avatar"));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur recherche utilisateur par ID: " + e.getMessage());
        }
        return null;
    }

    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPhone(rs.getString("phone"));
                user.setEmail(rs.getString("email"));
                user.setStatus(Status.valueOf(rs.getString("status")));
                users.add(user);
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur lecture utilisateurs: " + e.getMessage());
        }
        return users;
    }

    public static boolean updateUserStatus(long userId, Status status) {
        String sql = "UPDATE users SET status = ?, last_login = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.toString());
            pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setLong(3, userId);
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur mise à jour statut: " + e.getMessage());
            return false;
        }
    }

    // Message Operations
    public static boolean createMessage(Message message) {
        String sql = "INSERT INTO messages (sender_id, conversation_id, content, status, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, message.getSenderId());
            pstmt.setLong(2, message.getConversationId());
            pstmt.setString(3, message.getContent());
            pstmt.setString(4, message.getStatus().toString());
            pstmt.setTimestamp(5, Timestamp.valueOf(message.getTimestamp()));
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur création message: " + e.getMessage());
            return false;
        }
    }

    public static List<Message> getMessages(long conversationId) {
        List<Message> messages = new ArrayList<>();
        String sql = "SELECT * FROM messages WHERE conversation_id = ? ORDER BY timestamp ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, conversationId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Message msg = new Message();
                msg.setId(rs.getLong("id"));
                msg.setSenderId(rs.getLong("sender_id"));
                msg.setConversationId(rs.getLong("conversation_id"));
                msg.setContent(rs.getString("content"));
                msg.setStatus(MessageStatus.valueOf(rs.getString("status")));
                msg.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                msg.setDeleted(rs.getBoolean("is_deleted"));
                messages.add(msg);
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur lecture messages: " + e.getMessage());
        }
        return messages;
    }

    public static List<Message> getConversationMessages(long conversationId) {
        return getMessages(conversationId);
    }

    public static boolean sendMessage(long senderId, long conversationId, Message message) {
        // Validate inputs
        if (senderId <= 0) {
            System.err.println("[DB ERROR] Invalid senderId: " + senderId);
            return false;
        }

        if (conversationId <= 0) {
            System.err.println("[DB ERROR] Invalid conversationId: " + conversationId);
            return false;
        }

        if (message == null || message.getContent() == null || message.getContent().trim().isEmpty()) {
            System.err.println("[DB ERROR] Message content is empty");
            return false;
        }

        String sql = "INSERT INTO messages (sender_id, conversation_id, content, status, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.err.println("[DB ERROR] Connection is null");
                return false;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, senderId);
                pstmt.setLong(2, conversationId);
                pstmt.setString(3, message.getContent());
                pstmt.setString(4, MessageStatus.SENT.toString());
                
                LocalDateTime ts = message.getTimestamp();
                if (ts == null) ts = LocalDateTime.now();
                pstmt.setTimestamp(5, Timestamp.valueOf(ts));
                
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("[DB SUCCESS] Message saved to database");
                    return true;
                } else {
                    System.err.println("[DB ERROR] No rows affected when saving message");
                    return false;
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur envoi message (SQL): " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("[DB ERROR] Erreur inattendue envoi message: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Conversation Operations
    public static long createConversation(List<Long> participantIds) {
        String sqlConversation = "INSERT INTO conversations (created_at) VALUES (?)";
        String sqlParticipants = "INSERT INTO conversation_participants (conversation_id, user_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmtConv = conn.prepareStatement(sqlConversation, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement pstmtPart = conn.prepareStatement(sqlParticipants)) {

            pstmtConv.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            pstmtConv.executeUpdate();

            ResultSet rs = pstmtConv.getGeneratedKeys();
            if (rs.next()) {
                long conversationId = rs.getLong(1);

                for (Long userId : participantIds) {
                    pstmtPart.setLong(1, conversationId);
                    pstmtPart.setLong(2, userId);
                    pstmtPart.executeUpdate();
                }
                return conversationId;
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur création conversation: " + e.getMessage());
        }
        return -1;
    }

    public static long createConversation(long userId1, long userId2) {
        List<Long> participants = new ArrayList<>();
        participants.add(userId1);
        participants.add(userId2);
        return createConversation(participants);
    }

    public static Set<Long> getConversationParticipants(long conversationId) {
        Set<Long> participants = new HashSet<>();
        String sql = "SELECT user_id FROM conversation_participants WHERE conversation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, conversationId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                participants.add(rs.getLong("user_id"));
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur lecture participants: " + e.getMessage());
        }
        return participants;
    }

    public static long getConversationId(long userId1, long userId2) {
        String sql = "SELECT cp1.conversation_id FROM conversation_participants cp1 " +
                "JOIN conversation_participants cp2 ON cp1.conversation_id = cp2.conversation_id " +
                "WHERE cp1.user_id = ? AND cp2.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId1);
            pstmt.setLong(2, userId2);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getLong("conversation_id");
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur recherche conversation: " + e.getMessage());
        }
        return -1;
    }

    public static boolean addContact(long userId, long contactId) {
        String sql1 = "INSERT INTO contacts (user_id, contact_id) VALUES (?, ?)";
        String sql2 = "INSERT INTO contacts (user_id, contact_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt1 = conn.prepareStatement(sql1)) {
                pstmt1.setLong(1, userId);
                pstmt1.setLong(2, contactId);
                pstmt1.executeUpdate();
            }

            try (PreparedStatement pstmt2 = conn.prepareStatement(sql2.replace("INSERT INTO", "INSERT IGNORE INTO"))) {
                pstmt2.setLong(1, contactId);
                pstmt2.setLong(2, userId);
                pstmt2.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur ajout contact (bidirectionnel): " + e.getMessage());
            try {
                DatabaseConnection.getConnection().rollback();
            } catch (SQLException rollbackE) {
                System.err.println("[DB ERROR] Erreur de rollback: " + rollbackE.getMessage());
            }
            return false;
        } finally {
            try {
                DatabaseConnection.getConnection().setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("[DB ERROR] Erreur de rétablissement de l'auto-commit: " + e.getMessage());
            }
        }
    }

    public static boolean isContactExists(long userId, long contactId) {
        String sql = "SELECT * FROM contacts WHERE user_id = ? AND contact_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, contactId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur vérification contact: " + e.getMessage());
            return false;
        }
    }

        public static List<Contact> getUserContacts(long userId) {
            List<Contact> contacts = new ArrayList<>();

            // Requête optimisée avec sous-requête pour éviter les doublons
            String sql = "SELECT " +
                    "u.id, u.username, u.phone, u.status, c.added_at, " +
                    "(" +
                    "    SELECT cp1.conversation_id " +
                    "    FROM conversation_participants cp1 " +
                    "    JOIN conversation_participants cp2 ON cp1.conversation_id = cp2.conversation_id " +
                    "    WHERE cp1.user_id = ? AND cp2.user_id = u.id " +
                    "    LIMIT 1" +
                    ") as conversation_id, " +
                    "(" +
                    "    SELECT COUNT(*) " +
                    "    FROM messages m " +
                    "    JOIN conversation_participants cp1 ON m.conversation_id = cp1.conversation_id " +
                    "    JOIN conversation_participants cp2 ON m.conversation_id = cp2.conversation_id " +
                    "    WHERE cp1.user_id = ? AND cp2.user_id = u.id " +
                    "    AND m.sender_id != ? AND m.status != 'READ' AND m.is_deleted = false" +
                    ") as unread_count " +
                    "FROM users u " +
                    "JOIN contacts c ON u.id = c.contact_id " +
                    "WHERE c.user_id = ? " +
                    "ORDER BY u.username ASC";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, userId);
                pstmt.setLong(2, userId);
                pstmt.setLong(3, userId);
                pstmt.setLong(4, userId);

                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    Contact contact = new Contact();
                    contact.setContactId(rs.getLong("id"));
                    contact.setContactUsername(rs.getString("username"));
                    contact.setContactPhone(rs.getString("phone"));
                    contact.setContactStatus(Status.valueOf(rs.getString("status")));
                    contact.setAddedAt(rs.getTimestamp("added_at").toString());
                    contact.setUnreadCount(rs.getInt("unread_count"));
                    contacts.add(contact);
                }
            } catch (SQLException e) {
                System.err.println("[DB ERROR] Erreur lecture contacts: " + e.getMessage());
                e.printStackTrace();
            }
            return contacts;
        }

    public static boolean deleteMessage(long messageId) {
        String sql = "UPDATE messages SET is_deleted = true WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, messageId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur suppression message: " + e.getMessage());
            return false;
        }
    }

    public static int getUnreadMessageCount(long conversationId, long currentUserId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE conversation_id = ? AND sender_id != ? AND status != 'READ' AND is_deleted = false";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, conversationId);
            pstmt.setLong(2, currentUserId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur lecture messages non lus: " + e.getMessage());
        }
        return 0;
    }

    public static boolean markMessagesAsRead(long conversationId, long currentUserId) {
        String sql = "UPDATE messages SET status = ? WHERE conversation_id = ? AND sender_id != ? AND status != ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, MessageStatus.READ.toString());
            pstmt.setLong(2, conversationId);
            pstmt.setLong(3, currentUserId);
            pstmt.setString(4, MessageStatus.READ.toString());
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated >= 0;
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Erreur marquage messages comme lus: " + e.getMessage());
            return false;
        }
    }
}