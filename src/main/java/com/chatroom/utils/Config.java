package com.chatroom.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static Properties properties;

    static {
        properties = new Properties();
        try (InputStream input = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.out.println("[Config ERROR] Could not load config.properties");
        }
    }

    public static String getDatabaseHost() {
        return properties.getProperty("database.host", "localhost");
    }

    public static int getDatabasePort() {
        return Integer.parseInt(properties.getProperty("database.port", "3306"));
    }

    public static String getDatabaseUser() {
        return properties.getProperty("database.user", "root");
    }

    public static String getDatabasePassword() {
        return properties.getProperty("database.password", "");
    }

    public static void setDatabaseHost(String host) {
        properties.setProperty("database.host", host);
    }

    public static void setDatabasePort(int port) {
        properties.setProperty("database.port", String.valueOf(port));
    }

    // WebSocket configuration
    public static String getWebSocketHost() {
        return properties.getProperty("websocket.server.host", "localhost");
    }

    public static int getWebSocketPort() {
        return Integer.parseInt(properties.getProperty("websocket.server.port", "8080"));
    }

    public static void setWebSocketHost(String host) {
        properties.setProperty("websocket.server.host", host);
    }
}
