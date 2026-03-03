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
