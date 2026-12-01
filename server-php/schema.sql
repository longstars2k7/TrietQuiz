-- Schema dùng chung cho MySQL/MariaDB hoặc SQLite
CREATE TABLE IF NOT EXISTS user_progress (
    sync_code VARCHAR(64) PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL DEFAULT '',
    faculty VARCHAR(150) NOT NULL DEFAULT '',
    class_name VARCHAR(80) NOT NULL DEFAULT '',
    payload_json LONGTEXT NOT NULL,
    updated_at BIGINT NOT NULL
);
