package com.tournament.dao;

import com.tournament.model.Match;
import com.tournament.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {
    public void addMatch(Match match) {
        String sql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, match.getTournamentId());
            stmt.setInt(2, match.getParticipant1Id());
            stmt.setInt(3, match.getParticipant2Id());
            stmt.setString(4, "Scheduled");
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
}
