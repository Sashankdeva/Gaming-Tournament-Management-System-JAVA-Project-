package com.tournament.dao;

import com.tournament.model.Match;
import java.sql.*;
import java.util.List;

public class MatchDAO extends BaseDAO {

    private Match mapMatch(ResultSet rs) throws SQLException {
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
        return m;
    }

    public void addMatch(Match match) {
        executeInsert(
                "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, next_match_id, match_date) VALUES (?, ?, ?, ?, ?, ?, ?)",
                s -> {
                    s.setInt(1, match.getTournamentId());
                    if (match.getParticipant1Id() > 0)
                        s.setInt(2, match.getParticipant1Id());
                    else
                        s.setNull(2, Types.INTEGER);
                    if (match.getParticipant2Id() > 0)
                        s.setInt(3, match.getParticipant2Id());
                    else
                        s.setNull(3, Types.INTEGER);
                    s.setString(4, match.getStatus() != null ? match.getStatus() : "Scheduled");
                    s.setInt(5, match.getRound());
                    if (match.getNextMatchId() != null)
                        s.setInt(6, match.getNextMatchId());
                    else
                        s.setNull(6, Types.INTEGER);
                    if (match.getMatchDate() != null)
                        s.setString(7, match.getMatchDate());
                    else
                        s.setNull(7, Types.VARCHAR);
                },
                match::setId);
    }

    public void updateMatchScore(int matchId, int score1, int score2, Integer winnerId) {
        execute("UPDATE matches SET participant1_score = ?, participant2_score = ?, winner_id = ?, status = 'Completed' WHERE id = ?",
                s -> {
                    s.setInt(1, score1);
                    s.setInt(2, score2);
                    if (winnerId != null)
                        s.setInt(3, winnerId);
                    else
                        s.setNull(3, Types.INTEGER);
                    s.setInt(4, matchId);
                });
    }

    public List<Match> getMatchesByTournament(int tournamentId) {
        return queryList("SELECT * FROM matches WHERE tournament_id = ?", s -> s.setInt(1, tournamentId),
                this::mapMatch);
    }

    public List<Match> getAllMatches() {
        return queryList("SELECT * FROM matches", null, this::mapMatch);
    }

    public boolean isUserInTeam(int userId, int teamId) {
        return queryInt("SELECT COUNT(*) FROM team_players WHERE team_id = ? AND player_id = ?",
                s -> {
                    s.setInt(1, teamId);
                    s.setInt(2, userId);
                }) > 0;
    }

    public void swapParticipants(int match1Id, int participant1Id, int match2Id, int participant2Id) {
        try (Connection conn = com.tournament.util.DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            String findPosSql = "SELECT participant1_id, participant2_id FROM matches WHERE id = ?";
            int m1Col = 0, m2Col = 0;
            try (PreparedStatement check = conn.prepareStatement(findPosSql)) {
                check.setInt(1, match1Id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        if (rs.getInt("participant1_id") == participant1Id)
                            m1Col = 1;
                        else if (rs.getInt("participant2_id") == participant1Id)
                            m1Col = 2;
                    }
                }
                check.setInt(1, match2Id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        if (rs.getInt("participant1_id") == participant2Id)
                            m2Col = 1;
                        else if (rs.getInt("participant2_id") == participant2Id)
                            m2Col = 2;
                    }
                }
            }
            if (m1Col > 0 && m2Col > 0) {
                executeInConn(conn,
                        m1Col == 1 ? "UPDATE matches SET participant1_id = ? WHERE id = ?"
                                : "UPDATE matches SET participant2_id = ? WHERE id = ?",
                        s -> {
                            s.setInt(1, participant2Id);
                            s.setInt(2, match1Id);
                        });
                executeInConn(conn,
                        m2Col == 1 ? "UPDATE matches SET participant1_id = ? WHERE id = ?"
                                : "UPDATE matches SET participant2_id = ? WHERE id = ?",
                        s -> {
                            s.setInt(1, participant1Id);
                            s.setInt(2, match2Id);
                        });
                conn.commit();
            } else {
                conn.rollback();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void resolveBansForParticipant(int participantId, boolean isTeam) {
        List<Match> scheduled = queryList(
                "SELECT * FROM matches WHERE (participant1_id = ? OR participant2_id = ?) AND status = 'Scheduled'",
                s -> {
                    s.setInt(1, participantId);
                    s.setInt(2, participantId);
                }, this::mapMatch);
        for (Match m : scheduled) {
            int p1 = m.getParticipant1Id(), p2 = m.getParticipant2Id();
            Integer autoWinner = null;
            if (p1 == participantId && p2 != 0) {
                autoWinner = p2;
            } else if (p2 == participantId && p1 != 0) {
                autoWinner = p1;
            }
            final Integer winner = autoWinner;
            execute("UPDATE matches SET status = 'Completed', winner_id = ? WHERE id = ?",
                    s -> {
                        if (winner != null)
                            s.setInt(1, winner);
                        else
                            s.setNull(1, Types.INTEGER);
                        s.setInt(2, m.getId());
                    });
        }
    }
}
