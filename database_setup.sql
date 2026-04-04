-- ============================================================
--  Tournament Management System - Full Database Setup Script
--  Run this once on any fresh MySQL installation.
--  Command:  mysql -u root -p < database_setup.sql
-- ============================================================

-- 1. Create & select the database
CREATE DATABASE IF NOT EXISTS tournament_db;
USE tournament_db;

-- ============================================================
-- 2. Drop existing tables (safe order – children first)
-- ============================================================
DROP TABLE IF EXISTS matches;
DROP TABLE IF EXISTS tournament_participants;
DROP TABLE IF EXISTS team_players;
DROP TABLE IF EXISTS players;
DROP TABLE IF EXISTS teams;
DROP TABLE IF EXISTS tournaments;
DROP TABLE IF EXISTS admin;
DROP TABLE IF EXISTS users;

-- ============================================================
-- 3. Create tables
-- ============================================================

-- Users (admin + regular login accounts)
CREATE TABLE users (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(20)  NOT NULL,
    passkey    VARCHAR(4)
);

-- Legacy admin table (used by AdminDAO / login logic)
CREATE TABLE admin (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id  VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- Tournaments
CREATE TABLE tournaments (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    game          VARCHAR(100) NOT NULL,
    type          VARCHAR(20)  NOT NULL,               -- 'Solo' | 'Team'
    status        VARCHAR(20)  NOT NULL DEFAULT 'Upcoming',
    minSkillLevel VARCHAR(100) DEFAULT 'Any'
);

-- Players
CREATE TABLE players (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT,
    name             VARCHAR(100) NOT NULL,
    game             VARCHAR(100) NOT NULL,
    skillLevel       VARCHAR(100) DEFAULT 'Unranked',
    is_banned        BOOLEAN      DEFAULT FALSE,
    points           INT          DEFAULT 0,
    ban_reason       VARCHAR(255),
    points_before_ban INT         DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Teams
CREATE TABLE teams (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(100) NOT NULL UNIQUE,
    game             VARCHAR(100) DEFAULT 'General',
    wins             INT          DEFAULT 0,
    is_banned        BOOLEAN      DEFAULT FALSE,
    points           INT          DEFAULT 0,
    ban_reason       VARCHAR(255),
    points_before_ban INT         DEFAULT 0
);

-- Team ↔ Player mapping
CREATE TABLE team_players (
    team_id   INT,
    player_id INT,
    PRIMARY KEY (team_id, player_id),
    FOREIGN KEY (team_id)   REFERENCES teams(id)   ON DELETE CASCADE,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
);

-- Tournament participants (used for registration)
CREATE TABLE tournament_participants (
    tournament_id  INT,
    participant_id INT,
    PRIMARY KEY (tournament_id, participant_id),
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE
);

-- Matches
CREATE TABLE matches (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    tournament_id      INT NOT NULL,
    participant1_id    INT,
    participant2_id    INT,
    participant1_score INT DEFAULT 0,
    participant2_score INT DEFAULT 0,
    winner_id          INT,
    status             VARCHAR(20) DEFAULT 'Scheduled',
    round              INT DEFAULT 1,
    next_match_id      INT,
    match_date         VARCHAR(100),
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE
);

-- ============================================================
-- 4. Default seed data
-- ============================================================

-- Default admin credentials  (change password after first login!)
-- Password stored as SHA-256("admin") to match SecurityUtils.hashPassword()
INSERT INTO admin  (user_id, password)
       VALUES ('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918');
INSERT INTO users  (user_id, password, role, passkey)
       VALUES ('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN', '0000');

-- ============================================================
-- Done!  Database is ready to use.
-- ============================================================
