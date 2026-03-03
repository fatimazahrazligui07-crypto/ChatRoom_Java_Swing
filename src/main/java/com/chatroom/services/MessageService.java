package com.chatroom.services;

import com.chatroom.database.DatabaseManager;
import com.chatroom.models.Message;
import java.util.List;

public class MessageService {

    public static boolean sendMessage(long senderId, long conversationId, String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }

        Message message = new Message(senderId, conversationId, content.trim());
        return DatabaseManager.createMessage(message);
    }

    public static List<Message> getConversationMessages(long conversationId) {
        return DatabaseManager.getConversationMessages(conversationId);
    }

    public static boolean validateMessageContent(String content) {
        return content != null && !content.trim().isEmpty() && content.length() <= 5000;
    }
}
