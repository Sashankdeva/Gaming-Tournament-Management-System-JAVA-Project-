package com.tournament.dao;

import com.tournament.model.Match;
import com.tournament.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {
    public void addMatch(Match match) {
        String sql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, next_match_id, match_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, match.getTournamentId());
            if (match.getParticipant1Id() > 0)
                stmt.setInt(2, match.getParticipant1Id());
            else
                stmt.setNull(2, Types.INTEGER);
            if (match.getParticipant2Id() > 0)
                stmt.setInt(3, match.getParticipant2Id());
            else
                stmt.setNull(3, Types.INTEGER);
            stmt.setString(4, match.getStatus() != null ? match.getStatus() : "Scheduled");
            stmt.setInt(5, match.getRound());
            if (match.getNextMatchId() != null) {
                stmt.setInt(6, match.getNextMatchId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            if (match.getMatchDate() != null) {
                stmt.setString(7, match.getMatchDate());
            } else {
                stmt.setNull(7, Types.VARCHAR);
            }
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    match.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateMatchScore(int matchId, int score1, int score2, Integer winnerId) {
        String sql = "UPDATE matches SET participant1_score = ?, participant2_score = ?, winner_id = ?, status = 'Completed' WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, score1);
            stmt.setInt(2, score2);
            if (winnerId != null) {
                stmt.setInt(3, winnerId);
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setInt(4, matchId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Match> getMatchesByTournament(int tournamentId) {
        List<Match> matches = new ArrayList<>();
        String sql = "SELECT * FROM matches WHERE tournament_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Match m = new Match();
                    m.setId(rs.getInt("id"));
                    m.setTournamentId(rs.getInt("tournament_id"));
                    m.setParticipant1Id(rs.getInt("participant1_id"));
                    m.setParticipant2Id(rs.getInt("participant2_id"));
                    m.setParticipant1Score(rs.getInt("participant1_score"));
                    m.setParticipant2Score(rs.getInt("participant2_score"));
                    m.setWinnerId((Integer) rs.getObject("winner_id"));
                    m.setStatus(rs.getString("status"));
                    m.setRound(rs.getInt("round"));
                    m.setNextMatchId((Integer) rs.getObject("next_match_id"));
                    m.setMatchDate(rs.getString("match_date"));
                    matches.add(m);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return matches;
    }

    public List<Match> getAllMatches() {
        List<Match> matches = new ArrayList<>();
        String sql = "SELECT * FROM matches";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Match m = new Match();
                m.setId(rs.getInt("id"));
                m.setTournamentId(rs.getInt("tournament_id"));
                m.setParticipant1Id(rs.getInt("participant1_id"));
                m.setParticipant2Id(rs.getInt("participant2_id"));
                m.setParticipant1Score(rs.getInt("participant1_score"));
                m.setParticipant2Score(rs.getInt("participant2_score"));
                m.setWinnerId((Integer) rs.getObject("winner_id"));
                m.setStatus(rs.getString("status"));
                m.setRound(rs.getInt("round"));
                m.setNextMatchId((Integer) rs.getObject("next_match_id"));
                m.setMatchDate(rs.getString("match_date"));
                matches.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return matches;
    }

    public boolean isUserInTeam(int userId, int teamId) {
        String sql = "SELECT * FROM team_players WHERE team_id = ? AND player_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teamId);
            stmt.setInt(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void swapParticipants(int match1Id, int participant1Id, int match2Id, int participant2Id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Note: Since a participant can be either participant1_id or participant2_id,
            // we need to find which column to update for each match.
            String findPosSql = "SELECT participant1_id, participant2_id FROM matches WHERE id = ?";

            int m1Col = 0, m2Col = 0;
            try (PreparedStatement checkStmt = conn.prepareStatement(findPosSql)) {
                checkStmt.setInt(1, match1Id);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        if (rs.getInt("participant1_id") == participant1Id)
                            m1Col = 1;
                        else if (rs.getInt("participant2_id") == participant1Id)
                            m1Col = 2;
                    }
                }

                checkStmt.setInt(1, match2Id);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        if (rs.getInt("participant1_id") == participant2Id)
                            m2Col = 1;
                        else if (rs.getInt("participant2_id") == participant2Id)
                            m2Col = 2;
                    }
                }
            }

            if (m1Col > 0 && m2Col > 0) {
                String update1 = m1Col == 1 ? "UPDATE matches SET participant1_id = ? WHERE id = ?"
                        : "UPDATE matches SET participant2_id = ? WHERE id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(update1)) {
                    updateStmt.setInt(1, participant2Id);
                    updateStmt.setInt(2, match1Id);
                    updateStmt.executeUpdate();
                }

                String update2 = m2Col == 1 ? "UPDATE matches SET participant1_id = ? WHERE id = ?"
                        : "UPDATE matches SET participant2_id = ? WHERE id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(update2)) {
                    updateStmt.setInt(1, participant1Id);
                    updateStmt.setInt(2, match2Id);
                    updateStmt.executeUpdate();
                }

                conn.commit();
            } else {
                conn.rollback();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void resolveBansForParticipant(int participantId, boolean isTeam) {
        String queryMatchesSql = "SELECT * FROM matches WHERE (participant1_id = ? OR participant2_id = ?) AND status = 'Scheduled'";
        String updateMatchSql = "UPDATE matches SET status = 'Completed', winner_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement queryStmt = conn.prepareStatement(queryMatchesSql)) {

            queryStmt.setInt(1, participantId);
            queryStmt.setInt(2, participantId);

            try (ResultSet rs = queryStmt.executeQuery()) {
                while (rs.next()) {
                    int matchId = rs.getInt("id");
                    int p1 = rs.getInt("participant1_id");
                    int p2 = rs.getInt("participant2_id");

                    Integer autoWinnerId = null;
                    if (p1 == participantId && p2 != 0) {
                        autoWinnerId = p2; // p2 wins by default
                    } else if (p2 == participantId && p1 != 0) {
                        autoWinnerId = p1; // p1 wins by default
                    }

                    try (PreparedStatement updateStmt = conn.prepareStatement(updateMatchSql)) {
                        if (autoWinnerId != null) {
                            updateStmt.setInt(1, autoWinnerId);
                        } else {
                            updateStmt.setNull(1, Types.INTEGER); // Both participants deleted/banned? Null.
                        }
                        updateStmt.setInt(2, matchId);
                        updateStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
