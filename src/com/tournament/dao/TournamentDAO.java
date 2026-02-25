package com.tournament.dao;

import com.tournament.model.Tournament;
import com.tournament.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TournamentDAO {
    public void addTournament(Tournament tournament) {
        String sql = "INSERT INTO tournaments (name, game, type, status, minSkillLevel) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, tournament.getName());
            stmt.setString(2, tournament.getGame());
            stmt.setString(3, tournament.getType());
            stmt.setString(4, tournament.getStatus());
            stmt.setInt(5, tournament.getMinSkillLevel());
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    tournament.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Tournament> getAllTournaments() {
        List<Tournament> tournaments = new ArrayList<>();
        String sql = "SELECT * FROM tournaments";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tournaments.add(new Tournament(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("game"),
                        rs.getString("type"),
                        rs.getString("status"),
                        rs.getInt("minSkillLevel")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tournaments;
    }
}
