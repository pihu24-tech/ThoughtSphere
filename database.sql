-- ==========================================================
-- DATABASE: ThoughtSphere (Java + JDBC + MySQL Project)
-- ==========================================================

CREATE DATABASE IF NOT EXISTS thoughtsphere_db;
USE thoughtsphere_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    bio TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Posts Table
CREATE TABLE IF NOT EXISTS posts (
    post_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    caption TEXT NOT NULL,
    location VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Likes Table
CREATE TABLE IF NOT EXISTS likes (
    like_id INT AUTO_INCREMENT PRIMARY KEY,
    post_id INT NOT NULL,
    user_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_like (post_id, user_id),
    FOREIGN KEY (post_id) REFERENCES posts(post_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 4. Comments Table
CREATE TABLE IF NOT EXISTS comments (
    comment_id INT AUTO_INCREMENT PRIMARY KEY,
    post_id INT NOT NULL,
    user_id INT NOT NULL,
    comment_text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES posts(post_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Sample Initial Data
INSERT INTO users (username, full_name, bio) VALUES
('garv_developer', 'Garv Verma', 'Building Java & React Projects 🚀'),
('sophia_tech', 'Sophia Chen', 'Java & Backend Engineer'),
('marcus_design', 'Marcus Vance', 'UI/UX Explorer')
ON DUPLICATE KEY UPDATE username=username;

INSERT INTO posts (user_id, caption, location) VALUES
(1, 'Successfully connected Java to MySQL using JDBC! 🚀 #Java #JDBC #SQL', 'Campus'),
(2, 'Writing clean SQL JOIN queries for our project feed!', 'Bangalore Hub')
ON DUPLICATE KEY UPDATE post_id=post_id;
