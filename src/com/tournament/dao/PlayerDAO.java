package com.tournament.dao;

import com.tournament.model.Player;
import java.sql.*;

public class PlayerDAO extends BaseDAO {

    private Player mapPlayer(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        if (rs.wasNull())
            userId = rs.getInt("id");
        Player p = new Player(rs.getInt("id"), userId, rs.getString("name"), rs.getString("game"),
                rs.getString("skillLevel"), rs.getBoolean("is_banned"), rs.getInt("points"));
        try {
            p.setBanReason(rs.getString("ban_reason"));
        } catch (SQLException ignored) {
        }
        return p;
    }

    public boolean addPlayer(Player player) {
        return executeInsert(
                "INSERT INTO players (user_id, name, game, skillLevel) VALUES (?, ?, ?, ?)",
                s -> {
                    if (player.getUserId() == 0) s.setNull(1, java.sql.Types.INTEGER);
                    else s.setInt(1, player.getUserId());
                    s.setString(2, player.getName());
                    s.setString(3, player.getGame());
                    s.setString(4, player.getSkillLevel());
                },
                player::setId);
    }

    public Player getPlayerById(int id) {
        return queryOne("SELECT * FROM players WHERE id = ?", s -> s.setInt(1, id), this::mapPlayer);
    }

    public java.util.List<Player> getPlayersByUserId(int userId) {
        return queryList("SELECT * FROM players WHERE user_id = ?", s -> s.setInt(1, userId), this::mapPlayer);
    }

    public java.util.List<Player> getAllPlayers() {
        return queryList("SELECT * FROM players", null, this::mapPlayer);
    }

    public java.util.List<Player> getTopPlayers(String game) {
        return queryList("SELECT * FROM players WHERE game = ? ORDER BY is_banned ASC, points DESC",
                s -> s.setString(1, game), this::mapPlayer);
    }

    public boolean setPlayerBanned(int playerId, boolean banned, String reason) {
        try (java.sql.Connection conn = com.tournament.util.DatabaseConnection.getConnection()) {
            if (banned) {
                try (PreparedStatement s = conn.prepareStatement(
                        "UPDATE players SET is_banned = TRUE, points_before_ban = points, points = 0, ban_reason = ? WHERE id = ?")) {
                    s.setString(1, reason);
                    s.setInt(2, playerId);
                    boolean ok = s.executeUpdate() > 0;
                    if (ok) {
                        new MatchDAO().resolveBansForParticipant(playerId, false);
                        executeInConn(conn, "DELETE FROM tournament_participants WHERE participant_id = ?",
                                ps -> ps.setInt(1, playerId));
                    }
                    return ok;
                }
            } else {
                try (PreparedStatement s = conn.prepareStatement(
                        "UPDATE players SET is_banned = FALSE, points = points_before_ban, points_before_ban = 0, ban_reason = NULL WHERE id = ?")) {
                    s.setInt(1, playerId);
                    return s.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setPlayerBanned(int playerId, boolean banned) {
        return setPlayerBanned(playerId, banned, null);
    }

    public boolean updatePlayerPoints(int playerId, int points) {
        return execute("UPDATE players SET points = ? WHERE id = ?",
                s -> {
                    s.setInt(1, points);
                    s.setInt(2, playerId);
                });
    }

    /** Increments player points by delta — used for match result awards. */
    public void addPoints(int playerId, int delta) {
        execute("UPDATE players SET points = points + ? WHERE id = ?",
                s -> {
                    s.setInt(1, delta);
                    s.setInt(2, playerId);
                });
    }

    public boolean isPlayerRegisteredForGame(int userId, String game) {
        return queryInt("SELECT COUNT(*) FROM players WHERE user_id = ? AND game = ?",
                s -> {
                    s.setInt(1, userId);
                    s.setString(2, game);
                }) > 0;
    }

    public void deletePlayer(int playerId) {
        try (java.sql.Connection conn = com.tournament.util.DatabaseConnection.getConnection()) {
            executeInConn(conn, "DELETE FROM team_players WHERE player_id = ?", s -> s.setInt(1, playerId));
            executeInConn(conn, "DELETE FROM tournament_participants WHERE participant_id = ?",
                    s -> s.setInt(1, playerId));
            executeInConn(conn, "DELETE FROM players WHERE id = ?", s -> s.setInt(1, playerId));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
