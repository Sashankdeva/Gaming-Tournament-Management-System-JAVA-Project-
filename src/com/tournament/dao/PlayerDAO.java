package com.tournament.dao;

import com.tournament.model.Player;
import com.tournament.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {
    public boolean addPlayer(Player player) {
        String sql = "INSERT INTO players (user_id, name, game, skillLevel) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, player.getUserId());
            stmt.setString(2, player.getName());
            stmt.setString(3, player.getGame());
            stmt.setString(4, player.getSkillLevel());
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    player.setId(generatedKeys.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Player getPlayerById(int id) {
        String sql = "SELECT * FROM players WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    if (rs.wasNull())
                        userId = rs.getInt("id");
                    return new Player(rs.getInt("id"), userId, rs.getString("name"), rs.getString("game"),
                            rs.getString("skillLevel"), rs.getBoolean("is_banned"), rs.getInt("points"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Player> getPlayersByUserId(int userId) {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT * FROM players WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int uid = rs.getInt("user_id");
                    if (rs.wasNull())
                        uid = rs.getInt("id");
                    players.add(new Player(rs.getInt("id"), uid, rs.getString("name"), rs.getString("game"),
                            rs.getString("skillLevel"), rs.getBoolean("is_banned"), rs.getInt("points")));
                    try {
                        players.get(players.size() - 1).setBanReason(rs.getString("ban_reason"));
                    } catch (SQLException ex) {
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public List<Player> getAllPlayers() {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT * FROM players";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int userId = rs.getInt("user_id");
                if (rs.wasNull())
                    userId = rs.getInt("id");
                players.add(new Player(rs.getInt("id"), userId, rs.getString("name"), rs.getString("game"),
                        rs.getString("skillLevel"), rs.getBoolean("is_banned"), rs.getInt("points")));
                try {
                    players.get(players.size() - 1).setBanReason(rs.getString("ban_reason"));
                } catch (SQLException ex) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public List<Player> getTopPlayers(String game) {
        List<Player> players = new ArrayList<>();
        String sql;

        if (game.equalsIgnoreCase("Fortnite") || game.equalsIgnoreCase("PUBG: Battlegrounds")
                || game.equalsIgnoreCase("PUBG")) {
            sql = "SELECT * FROM players WHERE game = ? ORDER BY is_banned ASC, points DESC";
        } else if (game.equalsIgnoreCase("League of Legends") || game.equalsIgnoreCase("LoL")
                || game.equalsIgnoreCase("Dota 2") || game.equalsIgnoreCase("Dota")) {
            sql = "SELECT * FROM players WHERE game = ? ORDER BY is_banned ASC, points DESC";
        } else {
            sql = "SELECT * FROM players WHERE game = ? ORDER BY is_banned ASC, points DESC";
        }

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, game);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int userId = rs.getInt("user_id");
                    if (rs.wasNull())
                        userId = rs.getInt("id");
                    Player p = new Player(rs.getInt("id"), userId, rs.getString("name"), rs.getString("game"),
                            rs.getString("skillLevel"), rs.getBoolean("is_banned"), rs.getInt("points"));
                    try {
                        p.setBanReason(rs.getString("ban_reason"));
                    } catch (SQLException e) {
                    }
                    players.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public boolean setPlayerBanned(int playerId, boolean banned, String reason) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (banned) {
                // Save current points before banning, reset points to 0, set ban reason
                String sql = "UPDATE players SET is_banned = TRUE, points_before_ban = points, points = 0, ban_reason = ? WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, reason);
                    stmt.setInt(2, playerId);
                    boolean updated = stmt.executeUpdate() > 0;
                    if (updated) {
                        // Auto-forfeit all scheduled matches
                        new MatchDAO().resolveBansForParticipant(playerId, false);
                        // Remove from all active tournaments
                        removeFromAllTournaments(conn, playerId);
                    }
                    return updated;
                }
            } else {
                // Unban: restore points from points_before_ban, clear ban reason
                String sql = "UPDATE players SET is_banned = FALSE, points = points_before_ban, points_before_ban = 0, ban_reason = NULL WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, playerId);
                    return stmt.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Overload for backward compatibility */
    public boolean setPlayerBanned(int playerId, boolean banned) {
        return setPlayerBanned(playerId, banned, null);
    }

    private void removeFromAllTournaments(Connection conn, int playerId) {
        String sql = "DELETE FROM tournament_participants WHERE participant_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean updatePlayerPoints(int playerId, int points) {
        String sql = "UPDATE players SET points = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, points);
            stmt.setInt(2, playerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isPlayerRegisteredForGame(int userId, String game) {
        String sql = "SELECT COUNT(*) FROM players WHERE user_id = ? AND game = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, game);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void deletePlayer(int playerId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Remove from team_players
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM team_players WHERE player_id = ?")) {
                stmt.setInt(1, playerId);
                stmt.executeUpdate();
            }
            // Remove from tournament_participants
            try (PreparedStatement stmt = conn
                    .prepareStatement("DELETE FROM tournament_participants WHERE participant_id = ?")) {
                stmt.setInt(1, playerId);
                stmt.executeUpdate();
            }
            // Delete player
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM players WHERE id = ?")) {
                stmt.setInt(1, playerId);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
