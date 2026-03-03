-- Complete SQL script to create ChatRoom database schema
-- Run this in XAMPP phpMyAdmin or MySQL command line

CREATE DATABASE IF NOT EXISTS chatroom_db;
USE chatroom_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     username VARCHAR(50) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    status ENUM('ONLINE', 'OFFLINE') DEFAULT 'OFFLINE',
    avatar VARCHAR(255),
    last_login DATETIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Create conversations table
CREATE TABLE IF NOT EXISTS conversations (
                                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                             created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Create conversation participants table (junction table)
CREATE TABLE IF NOT EXISTS conversation_participants (
                                                         conversation_id BIGINT NOT NULL,
                                                         user_id BIGINT NOT NULL,
                                                         PRIMARY KEY (conversation_id, user_id),
    FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );

-- Create messages table
CREATE TABLE IF NOT EXISTS messages (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        conversation_id BIGINT NOT NULL,
                                        sender_id BIGINT NOT NULL,
                                        content TEXT NOT NULL,
                                        status ENUM('SENT', 'DELIVERED', 'READ') DEFAULT 'SENT',
                                        is_deleted boolean DEFAULT 0,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_conversation (conversation_id),
    INDEX idx_sender (sender_id),
    INDEX idx_timestamp (timestamp)
    );
-- Table Contacts pour gérer les contacts personnels
CREATE TABLE IF NOT EXISTS contacts (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        user_id BIGINT NOT NULL,
                                        contact_id BIGINT NOT NULL,
                                        added_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                        UNIQUE KEY unique_contact (user_id, contact_id),
    -- Fixed table references from user to users to match the actual table name
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (contact_id) REFERENCES users(id) ON DELETE CASCADE
    );

CREATE INDEX idx_contacts_user ON contacts(user_id);

-- Create tokens table
CREATE TABLE IF NOT EXISTS tokens (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      user_id BIGINT NOT NULL,
                                      token VARCHAR(255) NOT NULL UNIQUE,
    expiry_date DATETIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_token (token),
    INDEX idx_expiry (expiry_date)
    );

-- Insert sample users (password: "password" hashed with BCrypt)
INSERT INTO users (username, phone, email, password, status, avatar, last_login) VALUES
                                                                                     ('ali', '+212612345678', 'ali@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36gZvQm2', 'ONLINE', 'alice.png', NOW()),

