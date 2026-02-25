package com.tournament.dao;

import com.tournament.model.Team;
import com.tournament.model.Player;
import com.tournament.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamDAO {
    public void addTeam(Team team) {
        String sql = "INSERT INTO teams (name, game, wins) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, team.getName());
            stmt.setString(2, team.getGame());
            stmt.setInt(3, team.getWins());
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    team.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addPlayerToTeam(int teamId, int playerId) {
        String sql = "INSERT INTO team_players (team_id, player_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            stmt.setInt(2, playerId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Team> getAllTeams() {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT * FROM teams";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String game = "General"; // Default or fallback
                try {
                    game = rs.getString("game");
                } catch (SQLException e) {
                }
                teams.add(new Team(rs.getInt("id"), rs.getString("name"), game, rs.getInt("wins")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }

    public List<Team> getTopTeams(String game) {
        List<Team> teams = new ArrayList<>();
        // In a real schema, wins might be tied to a game, but assuming a simple global
        // 'wins' column for now.
        // We'll just fetch Top 10 Teams ordered by wins.
        String sql = "SELECT * FROM teams WHERE game = ? ORDER BY wins DESC LIMIT 10";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, game);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    teams.add(new Team(rs.getInt("id"), rs.getString("name"), rs.getString("game"), rs.getInt("wins")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }

    public List<Player> getPlayersInTeam(int teamId) {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT p.* FROM players p JOIN team_players tp ON p.id = tp.player_id WHERE tp.team_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    players.add(new Player(rs.getInt("id"), rs.getString("name"), rs.getString("game"),
                            rs.getInt("skillLevel")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public List<Team> getTeamsForPlayer(int playerId) {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT t.* FROM teams t JOIN team_players tp ON t.id = tp.team_id WHERE tp.player_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String game = "General"; // Default or fallback
                    try {
                        game = rs.getString("game");
                    } catch (SQLException e) {
                    }
                    teams.add(new Team(rs.getInt("id"), rs.getString("name"), game, rs.getInt("wins")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }
}
