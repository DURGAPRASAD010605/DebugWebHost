-- College Coding Contest Platform Database Schema
-- MySQL Database

CREATE DATABASE IF NOT EXISTS coding_contest_platform;
USE coding_contest_platform;

-- Admin Table
CREATE TABLE admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    INDEX idx_admin_id (admin_id)
);

-- Contest Table
CREATE TABLE contest (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    duration_minutes INT NOT NULL,
    status VARCHAR(20) DEFAULT 'NOT_STARTED',
    leaderboard_frozen BOOLEAN DEFAULT FALSE,
    announcement_banner TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status)
);

-- Participant Table
CREATE TABLE participant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    participant_id VARCHAR(50) UNIQUE NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50),
    year INT,
    email VARCHAR(100),
    language_selected VARCHAR(20),
    current_score INT DEFAULT 0,
    current_status VARCHAR(20) DEFAULT 'NOT_STARTED',
    online_status BOOLEAN DEFAULT FALSE,
    enabled BOOLEAN DEFAULT TRUE,
    contest_start_time TIMESTAMP NULL,
    contest_end_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_participant_id (participant_id),
    INDEX idx_status (current_status),
    INDEX idx_online (online_status)
);

-- Question Table
CREATE TABLE question (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contest_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    description TEXT NOT NULL,
    input_format TEXT,
    output_format TEXT,
    constraints TEXT,
    examples TEXT,
    explanation TEXT,
    positive_marks INT NOT NULL,
    negative_marks INT NOT NULL,
    time_limit_seconds INT NOT NULL,
    memory_limit_mb INT NOT NULL,
    supported_languages VARCHAR(100) NOT NULL,
    question_order INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (contest_id) REFERENCES contest(id) ON DELETE CASCADE,
    INDEX idx_contest (contest_id),
    INDEX idx_order (question_order)
);

-- TestCase Table
CREATE TABLE test_case (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    input_data TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    visibility VARCHAR(20) NOT NULL,
    weight DECIMAL(5,2) DEFAULT 1.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES question(id) ON DELETE CASCADE,
    INDEX idx_question (question_id),
    INDEX idx_visibility (visibility)
);

-- Submission Table
CREATE TABLE submission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    participant_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    language VARCHAR(20) NOT NULL,
    source_code TEXT NOT NULL,
    submission_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    execution_time DECIMAL(10,3),
    memory_usage INT,
    verdict VARCHAR(50) NOT NULL,
    score_awarded INT DEFAULT 0,
    test_cases_passed INT DEFAULT 0,
    total_test_cases INT DEFAULT 0,
    FOREIGN KEY (participant_id) REFERENCES participant(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES question(id) ON DELETE CASCADE,
    INDEX idx_participant (participant_id),
    INDEX idx_question (question_id),
    INDEX idx_verdict (verdict),
    INDEX idx_submission_time (submission_time)
);

-- Score Table (Tracks per-question scores)
CREATE TABLE score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    participant_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    best_score INT DEFAULT 0,
    attempts INT DEFAULT 0,
    last_submission_time TIMESTAMP NULL,
    solved BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (participant_id) REFERENCES participant(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES question(id) ON DELETE CASCADE,
    UNIQUE KEY uk_participant_question (participant_id, question_id),
    INDEX idx_participant (participant_id),
    INDEX idx_question (question_id)
);

-- Leaderboard Table (Cached leaderboard data)
CREATE TABLE leaderboard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    participant_id BIGINT NOT NULL,
    ranking INT NOT NULL,
    total_score INT NOT NULL,
    solved_questions INT NOT NULL,
    penalty INT DEFAULT 0,
    last_submission_time TIMESTAMP NULL,
    language VARCHAR(20),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (participant_id) REFERENCES participant(id) ON DELETE CASCADE,
    UNIQUE KEY uk_participant (participant_id),
    INDEX idx_ranking (ranking),
    INDEX idx_score (total_score DESC)
);

-- Announcement Table
CREATE TABLE announcement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contest_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    priority VARCHAR(20) DEFAULT 'NORMAL',
    FOREIGN KEY (contest_id) REFERENCES contest(id) ON DELETE CASCADE,
    INDEX idx_contest (contest_id),
    INDEX idx_created (created_at)
);

-- Contest Log Table (Audit log)
CREATE TABLE contest_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contest_id BIGINT NOT NULL,
    action VARCHAR(100) NOT NULL,
    performed_by VARCHAR(50) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (contest_id) REFERENCES contest(id) ON DELETE CASCADE,
    INDEX idx_contest (contest_id),
    INDEX idx_timestamp (timestamp)
);

-- Session Table (For participant sessions)
CREATE TABLE participant_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    participant_id BIGINT NOT NULL,
    session_token VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    ip_address VARCHAR(45),
    user_agent TEXT,
    FOREIGN KEY (participant_id) REFERENCES participant(id) ON DELETE CASCADE,
    INDEX idx_participant (participant_id),
    INDEX idx_token (session_token),
    INDEX idx_expires (expires_at)
);

-- Insert default admin (password: admin123 - should be changed in production)
INSERT INTO admin (admin_id, password, name, email) VALUES 
('ADMIN001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'System Administrator', 'admin@college.edu');

-- Insert default contest
INSERT INTO contest (name, description, start_time, end_time, duration_minutes, status) VALUES 
('College Coding Championship 2024', 'Annual coding competition for college students', '2024-01-01 09:00:00', '2024-01-01 12:00:00', 180, 'NOT_STARTED');
