CREATE DATABASE IF NOT EXISTS tournament_db;
USE tournament_db;

CREATE TABLE IF NOT EXISTS admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL
);

INSERT IGNORE INTO admin (username, password) VALUES ('admin', 'admin');

CREATE TABLE IF NOT EXISTS players (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    game VARCHAR(100) NOT NULL,
    skillLevel VARCHAR(100) DEFAULT 'Unranked',
    is_banned BOOLEAN DEFAULT FALSE,
    points INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS teams (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    is_banned BOOLEAN DEFAULT FALSE,
    points INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS team_players (
    team_id INT,
    player_id INT,
    PRIMARY KEY (team_id, player_id),
    FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tournaments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    game VARCHAR(100) NOT NULL,
    type ENUM('Solo', 'Team') NOT NULL,
    status ENUM('Upcoming', 'Ongoing', 'Completed') DEFAULT 'Upcoming',
    minSkillLevel VARCHAR(100) DEFAULT 'Any'
);

CREATE TABLE IF NOT EXISTS matches (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tournament_id INT NOT NULL,
    participant1_id INT NULL, -- player_id or team_id depending on tournament type
    participant2_id INT NULL,
    participant1_score INT DEFAULT 0,
    participant2_score INT DEFAULT 0,
    winner_id INT NULL,
    status ENUM('Scheduled', 'Completed') DEFAULT 'Scheduled',
    match_date VARCHAR(100),
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE
);
