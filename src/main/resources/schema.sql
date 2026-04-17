-- ============================================================
-- Hobby Progress Tracking System — Database Setup Script
-- Run this in MySQL before starting the application.
-- ============================================================

-- Create the database
CREATE DATABASE IF NOT EXISTS hobby_tracker
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hobby_tracker;

-- ── Table: users ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id    INT PRIMARY KEY AUTO_INCREMENT,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    bio   VARCHAR(255)
);

-- ── Table: hobbies ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS hobbies (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    category    VARCHAR(50),
    description TEXT,
    start_date  DATE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ── Table: progress ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS progress (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    hobby_id INT NOT NULL,
    date     DATE NOT NULL,
    hours    FLOAT NOT NULL,
    rating   INT NOT NULL,
    notes    TEXT,
    FOREIGN KEY (hobby_id) REFERENCES hobbies(id) ON DELETE CASCADE
);

-- ── Table: goals ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS goals (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    hobby_id  INT NOT NULL,
    goal_text TEXT NOT NULL,
    status    VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    FOREIGN KEY (hobby_id) REFERENCES hobbies(id) ON DELETE CASCADE
);

-- ============================================================
-- Seed Data (the Java DataInitializer will insert user id=1)
-- You can insert sample data below for testing:
-- ============================================================

-- Insert default user if not exists (DataInitializer does this too)
INSERT IGNORE INTO users (id, name, email, bio)
VALUES (1, 'Alex Johnson', 'alex@hobbytracker.com',
        'Passionate about learning new skills and tracking my hobby journey!');

-- Sample hobbies
INSERT INTO hobbies (user_id, name, category, description, start_date) VALUES
(1, 'Guitar', 'Music', 'Learning to play acoustic guitar and fingerpicking styles.', '2024-01-10'),
(1, 'Painting', 'Art', 'Watercolor and acrylic painting as a creative outlet.', '2024-02-15'),
(1, 'Running', 'Sports', 'Building endurance with daily runs and tracking pace improvements.', '2024-03-01'),
(1, 'Python Programming', 'Technology', 'Learning data science and automation with Python.', '2024-01-20');

-- Sample progress entries
INSERT INTO progress (hobby_id, date, hours, rating, notes) VALUES
(1, CURDATE() - INTERVAL 6 DAY, 1.5, 7, 'Practiced C and G chords. Getting smoother transitions.'),
(1, CURDATE() - INTERVAL 5 DAY, 2.0, 8, 'Learned a simple melody. Fingers are getting used to the strings.'),
(1, CURDATE() - INTERVAL 3 DAY, 1.0, 6, 'Short session today, practiced scales.'),
(1, CURDATE() - INTERVAL 1 DAY, 2.5, 9, 'Played through a full song for the first time!'),
(2, CURDATE() - INTERVAL 4 DAY, 3.0, 8, 'Finished a landscape painting. Very happy with the colors.'),
(2, CURDATE() - INTERVAL 2 DAY, 2.0, 7, 'Experimenting with watercolor blending techniques.'),
(3, CURDATE() - INTERVAL 6 DAY, 1.0, 7, '5K in 27 minutes. Slow but steady.'),
(3, CURDATE() - INTERVAL 4 DAY, 1.0, 8, '5K in 26 minutes. PR!'),
(3, CURDATE() - INTERVAL 2 DAY, 1.5, 9, 'Ran 7K! Felt great throughout.'),
(4, CURDATE() - INTERVAL 5 DAY, 2.0, 8, 'Completed pandas and NumPy tutorial.'),
(4, CURDATE() - INTERVAL 3 DAY, 1.5, 7, 'Built a data visualization script.'),
(4, CURDATE() - INTERVAL 1 DAY, 3.0, 9, 'Finished a machine learning mini-project. Exciting!');

-- Sample goals
INSERT INTO goals (hobby_id, goal_text, status) VALUES
(1, 'Learn 10 chords and be able to switch between them smoothly.', 'PENDING'),
(1, 'Play a full song from start to finish without stopping.', 'COMPLETED'),
(2, 'Complete one full painting per month for 6 months.', 'PENDING'),
(2, 'Master wet-on-wet watercolor blending technique.', 'PENDING'),
(3, 'Run a 5K in under 25 minutes.', 'PENDING'),
(3, 'Complete a 10K run.', 'PENDING'),
(4, 'Build and deploy one data analysis project to GitHub.', 'PENDING'),
(4, 'Complete an online Python data science certification.', 'PENDING');
