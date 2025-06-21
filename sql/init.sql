-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS clouddrive DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE clouddrive;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone_number VARCHAR(20),
    registration_date DATETIME NOT NULL,
    last_login_time DATETIME,
    total_space BIGINT NOT NULL DEFAULT 5368709120, -- 默认5GB
    used_space BIGINT NOT NULL DEFAULT 0,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 文件表
CREATE TABLE IF NOT EXISTS files (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    path VARCHAR(512) NOT NULL,
    hdfs_path VARCHAR(512) NOT NULL,
    size BIGINT NOT NULL DEFAULT 0,
    type VARCHAR(20),
    upload_time DATETIME NOT NULL,
    last_modified DATETIME NOT NULL,
    user_id INT NOT NULL,
    parent_id INT NOT NULL DEFAULT 0, -- 0表示根目录
    is_directory BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_user_parent (user_id, parent_id),
    INDEX idx_path (path),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建管理员账号
INSERT INTO users (username, password, email, registration_date, last_login_time, total_space, used_space)
VALUES ('admin', 'admin', 'admin@example.com', NOW(), NOW(), 10737418240, 0) -- 管理员10GB
ON DUPLICATE KEY UPDATE last_login_time = NOW();
ALTER TABLE files AUTO_INCREMENT = 1;