package com.tournament.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

/**
 * One-shot database initializer for the Tournament Management System.
 *
 * Run this class once on any machine to (re)create the database from scratch.
 *
 * How to run:
 *   From IDE  → right-click → Run 'DatabaseSetup.main()'
 *   From CLI  → java -cp "bin;lib/*" com.tournament.util.DatabaseSetup
 *
 * NOTE: Edit DB_USER / DB_PASSWORD below to match your MySQL credentials
 *       before running.
 */
public class DatabaseSetup {

    // ── Connection settings ──────────────────────────────────────────────
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "tournament_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "Deadeye"; // <-- change this if needed

    // Connect without specifying a database so we can CREATE DATABASE first
    private static final String INIT_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT
            + "/?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    // ── Entry point ──────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  Tournament DB Setup");
        System.out.println("==============================================");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: MySQL JDBC driver not found in classpath.");
            System.err.println("       Add mysql-connector-j-*.jar to the lib/ folder.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(INIT_URL, DB_USER, DB_PASS);
             Statement  stmt = conn.createStatement()) {

            // ── Step 1: Database ──────────────────────────────────────────
            log("Creating database '" + DB_NAME + "' (if not exists)...");
            stmt.execute("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            stmt.execute("USE " + DB_NAME);

            // ── Step 2: Drop old tables (children first) ──────────────────
            log("Dropping old tables...");
            stmt.execute("DROP TABLE IF EXISTS matches");
            stmt.execute("DROP TABLE IF EXISTS tournament_participants");
            stmt.execute("DROP TABLE IF EXISTS team_players");
            stmt.execute("DROP TABLE IF EXISTS players");
            stmt.execute("DROP TABLE IF EXISTS teams");
            stmt.execute("DROP TABLE IF EXISTS tournaments");
            stmt.execute("DROP TABLE IF EXISTS admin");
            stmt.execute("DROP TABLE IF EXISTS users");

            // ── Step 3: Create tables ────────────────────────────────────
            log("Creating table: users");
            stmt.execute(
                "CREATE TABLE users ("
                + "  id       INT AUTO_INCREMENT PRIMARY KEY,"
                + "  user_id  VARCHAR(50)  NOT NULL UNIQUE,"
                + "  password VARCHAR(255) NOT NULL,"
                + "  role     VARCHAR(20)  NOT NULL,"
                + "  passkey  VARCHAR(4)"
                + ")");

            log("Creating table: admin");
            stmt.execute(
                "CREATE TABLE admin ("
                + "  id       INT AUTO_INCREMENT PRIMARY KEY,"
                + "  user_id  VARCHAR(50)  NOT NULL UNIQUE,"
                + "  password VARCHAR(255) NOT NULL"
                + ")");

            log("Creating table: tournaments");
            stmt.execute(
                "CREATE TABLE tournaments ("
                + "  id            INT AUTO_INCREMENT PRIMARY KEY,"
                + "  name          VARCHAR(150) NOT NULL,"
                + "  game          VARCHAR(100) NOT NULL,"
                + "  type          VARCHAR(20)  NOT NULL,"
                + "  status        VARCHAR(20)  NOT NULL DEFAULT 'Upcoming',"
                + "  minSkillLevel VARCHAR(100) DEFAULT 'Any'"
                + ")");

            log("Creating table: players");
            stmt.execute(
                "CREATE TABLE players ("
                + "  id                INT AUTO_INCREMENT PRIMARY KEY,"
                + "  user_id           INT,"
                + "  name              VARCHAR(100) NOT NULL,"
                + "  game              VARCHAR(100) NOT NULL,"
                + "  skillLevel        VARCHAR(100) DEFAULT 'Unranked',"
                + "  is_banned         BOOLEAN      DEFAULT FALSE,"
                + "  points            INT          DEFAULT 0,"
                + "  ban_reason        VARCHAR(255),"
                + "  points_before_ban INT          DEFAULT 0,"
                + "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL"
                + ")");

            log("Creating table: teams");
            stmt.execute(
                "CREATE TABLE teams ("
                + "  id                INT AUTO_INCREMENT PRIMARY KEY,"
                + "  name              VARCHAR(100) NOT NULL UNIQUE,"
                + "  game              VARCHAR(100) DEFAULT 'General',"
                + "  wins              INT          DEFAULT 0,"
                + "  is_banned         BOOLEAN      DEFAULT FALSE,"
                + "  points            INT          DEFAULT 0,"
                + "  ban_reason        VARCHAR(255),"
                + "  points_before_ban INT          DEFAULT 0"
                + ")");

            log("Creating table: team_players");
            stmt.execute(
                "CREATE TABLE team_players ("
                + "  team_id   INT,"
                + "  player_id INT,"
                + "  PRIMARY KEY (team_id, player_id),"
                + "  FOREIGN KEY (team_id)   REFERENCES teams(id)   ON DELETE CASCADE,"
                + "  FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE"
                + ")");

            log("Creating table: tournament_participants");
            stmt.execute(
                "CREATE TABLE tournament_participants ("
                + "  tournament_id  INT,"
                + "  participant_id INT,"
                + "  PRIMARY KEY (tournament_id, participant_id),"
                + "  FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE"
                + ")");

            log("Creating table: matches");
            stmt.execute(
                "CREATE TABLE matches ("
                + "  id                 INT AUTO_INCREMENT PRIMARY KEY,"
                + "  tournament_id      INT NOT NULL,"
                + "  participant1_id    INT,"
                + "  participant2_id    INT,"
                + "  participant1_score INT DEFAULT 0,"
                + "  participant2_score INT DEFAULT 0,"
                + "  winner_id          INT,"
                + "  status             VARCHAR(20) DEFAULT 'Scheduled',"
                + "  round              INT DEFAULT 1,"
                + "  next_match_id      INT,"
                + "  match_date         VARCHAR(100),"
                + "  FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE"
                + ")");

            // ── Step 4: Seed default data ─────────────────────────────────
            log("Inserting default admin account...");
            // Password is SHA-256("admin") — matches SecurityUtils.hashPassword()
            final String hashedAdmin = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918";
            stmt.execute(
                "INSERT INTO admin (user_id, password) VALUES ('admin', '" + hashedAdmin + "')");
            stmt.execute(
                "INSERT INTO users (user_id, password, role, passkey) "
                + "VALUES ('admin', '" + hashedAdmin + "', 'ADMIN', '0000')");

            System.out.println();
            System.out.println("✅  All tables created and seeded successfully!");
            System.out.println("    Database : " + DB_NAME);
            System.out.println("    Host     : " + DB_HOST + ":" + DB_PORT);
            System.out.println("    User     : " + DB_USER);
            System.out.println();
            System.out.println("Default admin login → username: admin  |  password: admin");
            System.out.println("==============================================");

        } catch (SQLException e) {
            System.err.println();
            System.err.println("❌  Database setup FAILED!");
            System.err.println("    " + e.getMessage());
            System.err.println();
            System.err.println("Common fixes:");
            System.err.println("  • Make sure MySQL is running.");
            System.err.println("  • Check DB_USER / DB_PASS at the top of DatabaseSetup.java.");
            System.err.println("  • Verify MySQL is on port " + DB_PORT + ".");
            e.printStackTrace();
        }
    }

    // ── Helper ───────────────────────────────────────────────────────────
    private static void log(String msg) {
        System.out.println("  ► " + msg);
    }
}
