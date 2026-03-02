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
                teams.add(new Team(rs.getInt("id"), rs.getString("name"), game, rs.getInt("wins"),
                        rs.getBoolean("is_banned"), rs.getInt("points")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }

    public List<Team> getTopTeams(String game) {
        List<Team> teams = new ArrayList<>();
        String sql;

        if (game.equalsIgnoreCase("VALORANT") || game.equalsIgnoreCase("Counter-Strike 2")
                || game.equalsIgnoreCase("CS2")) {
            sql = "SELECT * FROM teams WHERE game = ? ORDER BY is_banned ASC, wins DESC, points DESC";
        } else if (game.equalsIgnoreCase("Fortnite") || game.equalsIgnoreCase("PUBG: Battlegrounds")
                || game.equalsIgnoreCase("PUBG")) {
            sql = "SELECT * FROM teams WHERE game = ? ORDER BY is_banned ASC, points DESC, wins DESC";
        } else {
            sql = "SELECT * FROM teams WHERE game = ? ORDER BY is_banned ASC, points DESC, wins DESC";
        }

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, game);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Team t = new Team(rs.getInt("id"), rs.getString("name"), rs.getString("game"),
                            rs.getInt("wins"), rs.getBoolean("is_banned"), rs.getInt("points"));
                    try {
                        t.setBanReason(rs.getString("ban_reason"));
                    } catch (SQLException e) {
                    }
                    teams.add(t);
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

    public boolean setTeamBanned(int teamId, boolean banned, String reason) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (banned) {
                String sql = "UPDATE teams SET is_banned = TRUE, points_before_ban = points, points = 0, ban_reason = ? WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, reason);
                    stmt.setInt(2, teamId);
                    boolean updated = stmt.executeUpdate() > 0;
                    if (updated) {
                        new MatchDAO().resolveBansForParticipant(teamId, true);
                        removeFromAllTournaments(conn, teamId);
                        // Auto-ban all players in this team
                        banAllPlayersInTeam(conn, teamId, reason);
                    }
                    return updated;
                }
            } else {
                String sql = "UPDATE teams SET is_banned = FALSE, points = points_before_ban, points_before_ban = 0, ban_reason = NULL WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, teamId);
                    boolean updated = stmt.executeUpdate() > 0;
                    if (updated) {
                        // Auto-unban all players in this team
                        unbanAllPlayersInTeam(conn, teamId);
                    }
                    return updated;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Overload for backward compatibility */
    public boolean setTeamBanned(int teamId, boolean banned) {
        return setTeamBanned(teamId, banned, null);
    }

    /** Ban all players in a team — cascade from team ban */
    private void banAllPlayersInTeam(Connection conn, int teamId, String teamBanReason) {
        String reason = "Team ban: " + (teamBanReason != null ? teamBanReason : "Team banned");
        // Only ban players who are NOT already individually banned — preserves existing
        // bans
        String sql = "UPDATE players SET is_banned = TRUE, points_before_ban = points, points = 0, ban_reason = ? "
                + "WHERE id IN (SELECT player_id FROM team_players WHERE team_id = ?) AND is_banned = FALSE";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, reason);
            stmt.setInt(2, teamId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Also remove these players from all tournaments
        String removeSql = "DELETE FROM tournament_participants WHERE participant_id IN "
                + "(SELECT player_id FROM team_players WHERE team_id = ?)";
        try (PreparedStatement stmt = conn.prepareStatement(removeSql)) {
            stmt.setInt(1, teamId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Auto-forfeit matches for each banned player
        String playersSql = "SELECT player_id FROM team_players WHERE team_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(playersSql)) {
            stmt.setInt(1, teamId);
            try (ResultSet rs = stmt.executeQuery()) {
                MatchDAO matchDAO = new MatchDAO();
                while (rs.next()) {
                    matchDAO.resolveBansForParticipant(rs.getInt(1), false);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Unban all players in a team — cascade from team unban */
    private void unbanAllPlayersInTeam(Connection conn, int teamId) {
        String sql = "UPDATE players SET is_banned = FALSE, points = points_before_ban, points_before_ban = 0, ban_reason = NULL "
                + "WHERE id IN (SELECT player_id FROM team_players WHERE team_id = ?) AND ban_reason LIKE 'Team ban:%'";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void removeFromAllTournaments(Connection conn, int teamId) {
        String sql = "DELETE FROM tournament_participants WHERE participant_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean updateTeamPoints(int teamId, int points) {
        String sql = "UPDATE teams SET points = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, points);
            stmt.setInt(2, teamId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Team> getTeamsForPlayer(int userId) {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT DISTINCT t.* FROM teams t JOIN team_players tp ON t.id = tp.team_id JOIN players p ON p.id = tp.player_id WHERE p.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String game = "General"; // Default or fallback
                    try {
                        game = rs.getString("game");
                    } catch (SQLException e) {
                    }
                    teams.add(new Team(rs.getInt("id"), rs.getString("name"), game, rs.getInt("wins"),
                            rs.getBoolean("is_banned"), rs.getInt("points")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }

    public void deleteTeam(int teamId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM team_players WHERE team_id = ?")) {
                stmt.setInt(1, teamId);
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = conn
                    .prepareStatement("DELETE FROM tournament_participants WHERE participant_id = ?")) {
                stmt.setInt(1, teamId);
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM teams WHERE id = ?")) {
                stmt.setInt(1, teamId);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removePlayerFromTeam(int teamId, int playerId) {
        String sql = "DELETE FROM team_players WHERE team_id = ? AND player_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            stmt.setInt(2, playerId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
