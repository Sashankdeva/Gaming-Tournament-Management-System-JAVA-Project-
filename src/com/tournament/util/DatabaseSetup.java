package com.tournament.util;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseSetup {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            // Create users table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL,"
                    + "role VARCHAR(20) NOT NULL"
                    + ")";
            stmt.execute(createUsersTable);

            // Create admin table (legacy, but keep if needed, users table is preferred now)
            String createAdminTable = "CREATE TABLE IF NOT EXISTS admin ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL"
                    + ")";
            stmt.execute(createAdminTable);

            // Create tournaments table
            String createTournamentsTable = "CREATE TABLE IF NOT EXISTS tournaments ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "game VARCHAR(50) NOT NULL,"
                    + "type VARCHAR(20) NOT NULL,"
                    + "status VARCHAR(20) NOT NULL,"
                    + "minSkillLevel INT DEFAULT 0"
                    + ")";
            stmt.execute(createTournamentsTable);

            // Alter tournaments table just in case it already exists without the column
            try {
                stmt.execute("ALTER TABLE tournaments ADD COLUMN minSkillLevel INT DEFAULT 0");
            } catch (SQLException e) {
                /* Column might already exist */ }

            // Create players table
            String createPlayersTable = "CREATE TABLE IF NOT EXISTS players ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "game VARCHAR(50) NOT NULL,"
                    + "skillLevel INT DEFAULT 0"
                    + ")";
            stmt.execute(createPlayersTable);

            // Alter players just in case it already exists
            try {
                stmt.execute("ALTER TABLE players ADD COLUMN skillLevel INT DEFAULT 0");
            } catch (SQLException e) {
                /* Column might already exist */ }

            // Create teams table
            String createTeamsTable = "CREATE TABLE IF NOT EXISTS teams ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "game VARCHAR(50) DEFAULT 'General',"
                    + "wins INT DEFAULT 0"
                    + ")";
            stmt.execute(createTeamsTable);

            // Alter teams just in case it already exists
            try {
                stmt.execute("ALTER TABLE teams ADD COLUMN wins INT DEFAULT 0");
            } catch (SQLException e) {
                /* Column might already exist */ }

            try {
                stmt.execute("ALTER TABLE teams ADD COLUMN game VARCHAR(50) DEFAULT 'General'");
            } catch (SQLException e) {
                /* Column might already exist */ }

            // Create team_players table
            String createTeamPlayersTable = "CREATE TABLE IF NOT EXISTS team_players ("
                    + "team_id INT,"
                    + "player_id INT,"
                    + "PRIMARY KEY (team_id, player_id),"
                    + "FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE"
                    + ")";
            stmt.execute(createTeamPlayersTable);

            System.out.println("Database tables successfully created/updated!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
