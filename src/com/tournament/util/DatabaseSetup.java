package com.tournament.util;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseSetup {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            System.out.println("Dropping all tables...");

            // Drop in reverse dependency order
            stmt.execute("DROP TABLE IF EXISTS matches");
            stmt.execute("DROP TABLE IF EXISTS tournament_participants");
            stmt.execute("DROP TABLE IF EXISTS team_players");
            stmt.execute("DROP TABLE IF EXISTS players");
            stmt.execute("DROP TABLE IF EXISTS teams");
            stmt.execute("DROP TABLE IF EXISTS tournaments");
            stmt.execute("DROP TABLE IF EXISTS admin");
            stmt.execute("DROP TABLE IF EXISTS users");

            System.out.println("Creating tables fresh...");

            // Users table (with passkey for admin)
            stmt.execute("CREATE TABLE users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL,"
                    + "role VARCHAR(20) NOT NULL,"
                    + "passkey VARCHAR(4)"
                    + ")");

            // Legacy admin table
            stmt.execute("CREATE TABLE admin ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL"
                    + ")");

            // Tournaments table
            stmt.execute("CREATE TABLE tournaments ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "game VARCHAR(50) NOT NULL,"
                    + "type VARCHAR(20) NOT NULL,"
                    + "status VARCHAR(20) NOT NULL DEFAULT 'Upcoming',"
                    + "minSkillLevel VARCHAR(50) DEFAULT '0'"
                    + ")");

            // Players table (with ban support)
            stmt.execute("CREATE TABLE players ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "game VARCHAR(50) NOT NULL,"
                    + "skillLevel VARCHAR(50) DEFAULT '0',"
                    + "is_banned BOOLEAN DEFAULT FALSE,"
                    + "points INT DEFAULT 0,"
                    + "ban_reason VARCHAR(255),"
                    + "points_before_ban INT DEFAULT 0,"
                    + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL"
                    + ")");

            // Teams table (with ban support)
            stmt.execute("CREATE TABLE teams ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "game VARCHAR(50) DEFAULT 'General',"
                    + "wins INT DEFAULT 0,"
                    + "is_banned BOOLEAN DEFAULT FALSE,"
                    + "points INT DEFAULT 0,"
                    + "ban_reason VARCHAR(255),"
                    + "points_before_ban INT DEFAULT 0"
                    + ")");

            // Team-Player mapping
            stmt.execute("CREATE TABLE team_players ("
                    + "team_id INT,"
                    + "player_id INT,"
                    + "PRIMARY KEY (team_id, player_id),"
                    + "FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE"
                    + ")");

            // Tournament participants
            stmt.execute("CREATE TABLE tournament_participants ("
                    + "tournament_id INT,"
                    + "participant_id INT,"
                    + "PRIMARY KEY (tournament_id, participant_id),"
                    + "FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE"
                    + ")");

            // Matches table
            stmt.execute("CREATE TABLE matches ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "tournament_id INT NOT NULL,"
                    + "participant1_id INT,"
                    + "participant2_id INT,"
                    + "winner_id INT,"
                    + "status VARCHAR(20) DEFAULT 'Scheduled',"
                    + "round INT DEFAULT 1,"
                    + "next_match_id INT,"
                    + "match_date VARCHAR(50),"
                    + "score VARCHAR(50),"
                    + "FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE"
                    + ")");

            System.out.println("✅ All database tables created successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
