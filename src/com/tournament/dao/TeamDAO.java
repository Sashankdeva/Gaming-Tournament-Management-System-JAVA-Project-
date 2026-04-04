package com.tournament.dao;

import com.tournament.model.Team;
import com.tournament.model.Player;
import java.sql.*;
import java.util.List;

public class TeamDAO extends BaseDAO {

    private Team mapTeam(ResultSet rs) throws SQLException {
        String game = "General";
        try {
            game = rs.getString("game");
        } catch (SQLException ignored) {
        }
        Team t = new Team(rs.getInt("id"), rs.getString("name"), game, rs.getInt("wins"),
                rs.getBoolean("is_banned"), rs.getInt("points"));
        try {
            t.setBanReason(rs.getString("ban_reason"));
        } catch (SQLException ignored) {
        }
        return t;
    }

    private Player mapPlayer(ResultSet rs) throws SQLException {
        // user_id is not in this join query — pass 0 as placeholder
        Player p = new Player(rs.getInt("id"), 0, rs.getString("name"), rs.getString("game"),
                rs.getString("skillLevel"), rs.getBoolean("is_banned"), rs.getInt("points"));
        try {
            p.setBanReason(rs.getString("ban_reason"));
        } catch (SQLException ignored) {
        }
        return p;
    }

    public void addTeam(Team team) {
        executeInsert("INSERT INTO teams (name, game, wins) VALUES (?, ?, ?)",
                s -> {
                    s.setString(1, team.getName());
                    s.setString(2, team.getGame());
                    s.setInt(3, team.getWins());
                },
                team::setId);
    }

    public void addPlayerToTeam(int teamId, int playerId) {
        execute("INSERT INTO team_players (team_id, player_id) VALUES (?, ?)",
                s -> {
                    s.setInt(1, teamId);
                    s.setInt(2, playerId);
                });
    }

    public List<Team> getAllTeams() {
        return queryList("SELECT * FROM teams", null, this::mapTeam);
    }

    /** Increments both wins (+1) and points (+pts) for the winning team. */
    public void addWinAndPoints(int teamId, int pts) {
        execute("UPDATE teams SET wins = wins + 1, points = points + ? WHERE id = ?",
                s -> {
                    s.setInt(1, pts);
                    s.setInt(2, teamId);
                });
    }

    /** Increments only points (used for draws or custom scoring). */
    public void addPoints(int teamId, int pts) {
        execute("UPDATE teams SET points = points + ? WHERE id = ?",
                s -> {
                    s.setInt(1, pts);
                    s.setInt(2, teamId);
                });
    }

    public List<Team> getTopTeams(String game) {
        return queryList("SELECT * FROM teams WHERE game = ? ORDER BY is_banned ASC, points DESC, wins DESC",
                s -> s.setString(1, game), this::mapTeam);
    }

    public List<Player> getPlayersInTeam(int teamId) {
        return queryList("SELECT p.* FROM players p JOIN team_players tp ON p.id = tp.player_id WHERE tp.team_id = ?",
                s -> s.setInt(1, teamId), this::mapPlayer);
    }

    public boolean setTeamBanned(int teamId, boolean banned, String reason) {
        try (Connection conn = com.tournament.util.DatabaseConnection.getConnection()) {
            if (banned) {
                try (PreparedStatement s = conn.prepareStatement(
                        "UPDATE teams SET is_banned = TRUE, points_before_ban = points, points = 0, ban_reason = ? WHERE id = ?")) {
                    s.setString(1, reason);
                    s.setInt(2, teamId);
                    boolean ok = s.executeUpdate() > 0;
                    if (ok) {
                        new MatchDAO().resolveBansForParticipant(teamId, true);
                        executeInConn(conn, "DELETE FROM tournament_participants WHERE participant_id = ?",
                                ps -> ps.setInt(1, teamId));
                        banAllPlayersInTeam(conn, teamId, reason);
                    }
                    return ok;
                }
            } else {
                try (PreparedStatement s = conn.prepareStatement(
                        "UPDATE teams SET is_banned = FALSE, points = points_before_ban, points_before_ban = 0, ban_reason = NULL WHERE id = ?")) {
                    s.setInt(1, teamId);
                    boolean ok = s.executeUpdate() > 0;
                    if (ok)
                        unbanAllPlayersInTeam(conn, teamId);
                    return ok;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setTeamBanned(int teamId, boolean banned) {
        return setTeamBanned(teamId, banned, null);
    }

    private void banAllPlayersInTeam(Connection conn, int teamId, String reason) throws SQLException {
        String banReason = "Team ban: " + (reason != null ? reason : "Team banned");
        executeInConn(conn,
                "UPDATE players SET is_banned = TRUE, points_before_ban = points, points = 0, ban_reason = ? " +
                        "WHERE id IN (SELECT player_id FROM team_players WHERE team_id = ?) AND is_banned = FALSE",
                s -> {
                    s.setString(1, banReason);
                    s.setInt(2, teamId);
                });
        executeInConn(conn,
                "DELETE FROM tournament_participants WHERE participant_id IN (SELECT player_id FROM team_players WHERE team_id = ?)",
                s -> s.setInt(1, teamId));
        List<Player> players = getPlayersInTeam(teamId);
        MatchDAO matchDAO = new MatchDAO();
        for (Player p : players)
            matchDAO.resolveBansForParticipant(p.getId(), false);
    }

    private void unbanAllPlayersInTeam(Connection conn, int teamId) throws SQLException {
        executeInConn(conn,
                "UPDATE players SET is_banned = FALSE, points = points_before_ban, points_before_ban = 0, ban_reason = NULL "
                        +
                        "WHERE id IN (SELECT player_id FROM team_players WHERE team_id = ?) AND ban_reason LIKE 'Team ban:%'",
                s -> s.setInt(1, teamId));
    }

    public Team getTeamById(int teamId) {
        return queryOne("SELECT * FROM teams WHERE id = ?", s -> s.setInt(1, teamId), this::mapTeam);
    }

    public boolean updateTeamPoints(int teamId, int points) {
        return execute("UPDATE teams SET points = ? WHERE id = ?", s -> {
            s.setInt(1, points);
            s.setInt(2, teamId);
        });
    }

    public List<Team> getTeamsForPlayer(int userId) {
        return queryList(
                "SELECT DISTINCT t.* FROM teams t JOIN team_players tp ON t.id = tp.team_id JOIN players p ON p.id = tp.player_id WHERE p.user_id = ?",
                s -> s.setInt(1, userId), this::mapTeam);
    }

    public void deleteTeam(int teamId) {
        try (Connection conn = com.tournament.util.DatabaseConnection.getConnection()) {
            executeInConn(conn, "DELETE FROM team_players WHERE team_id = ?", s -> s.setInt(1, teamId));
            executeInConn(conn, "DELETE FROM tournament_participants WHERE participant_id = ?",
                    s -> s.setInt(1, teamId));
            executeInConn(conn, "DELETE FROM teams WHERE id = ?", s -> s.setInt(1, teamId));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns the team name for a player in a specific game, or null if not on any
     * team.
     */
    public String getTeamNameForPlayer(int playerId, String game) {
        return queryOne(
                "SELECT t.name FROM teams t JOIN team_players tp ON t.id = tp.team_id WHERE tp.player_id = ? AND t.game = ?",
                s -> {
                    s.setInt(1, playerId);
                    s.setString(2, game);
                },
                rs -> rs.getString("name"));
    }

    public void removePlayerFromTeam(int teamId, int playerId) {
        execute("DELETE FROM team_players WHERE team_id = ? AND player_id = ?",
                s -> {
                    s.setInt(1, teamId);
                    s.setInt(2, playerId);
                });
    }
}
