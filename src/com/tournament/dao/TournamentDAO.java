package com.tournament.dao;

import com.tournament.model.Tournament;
import com.tournament.model.Match;
import com.tournament.model.Player;
import com.tournament.model.Team;
import com.tournament.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class TournamentDAO {
    public void addTournament(Tournament tournament) {
        String sql = "INSERT INTO tournaments (name, game, type, status, minSkillLevel) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, tournament.getName());
            stmt.setString(2, tournament.getGame());
            stmt.setString(3, tournament.getType());
            stmt.setString(4, tournament.getStatus());
            stmt.setString(5, tournament.getMinSkillLevel());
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
                        rs.getString("minSkillLevel")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tournaments;
    }

    public void updateTournamentStatus(int id, String status) {
        String sql = "UPDATE tournaments SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteTournament(int id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Delete matches first
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM matches WHERE tournament_id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
            // Delete participants
            try (PreparedStatement stmt = conn
                    .prepareStatement("DELETE FROM tournament_participants WHERE tournament_id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
            // Delete tournament
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM tournaments WHERE id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getParticipantCount(int tournamentId) {
        String sql = "SELECT COUNT(*) FROM tournament_participants WHERE tournament_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void addParticipant(int tournamentId, int participantId) {
        String sql = "INSERT IGNORE INTO tournament_participants (tournament_id, participant_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            stmt.setInt(2, participantId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Integer> getParticipants(int tournamentId) {
        List<Integer> participants = new ArrayList<>();
        String sql = "SELECT participant_id FROM tournament_participants WHERE tournament_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    participants.add(rs.getInt("participant_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return participants;
    }

    public List<Player> getPlayerParticipants(int tournamentId) {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT p.* FROM players p JOIN tournament_participants tp ON p.id = tp.participant_id WHERE tp.tournament_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // user_id not in this query — pass 0 as placeholder
                    players.add(new Player(rs.getInt("id"), 0, rs.getString("name"), rs.getString("game"),
                            rs.getString("skillLevel"), rs.getBoolean("is_banned"), rs.getInt("points")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public List<Team> getTeamParticipants(int tournamentId) {
        List<Team> teams = new ArrayList<>();
        String sql = "SELECT t.* FROM teams t JOIN tournament_participants tp ON t.id = tp.participant_id WHERE tp.tournament_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    teams.add(new Team(rs.getInt("id"), rs.getString("name"), rs.getString("game"),
                            rs.getInt("wins"), rs.getBoolean("is_banned"), rs.getInt("points")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return teams;
    }

    public void removeParticipant(int tournamentId, int participantId) {
        String sql = "DELETE FROM tournament_participants WHERE tournament_id = ? AND participant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            stmt.setInt(2, participantId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void generateFixture(int tournamentId, String format) {
        if ("Round Robin".equals(format)) {
            generateRoundRobin(tournamentId);
        } else if ("Double Elimination".equals(format)) {
            generateDoubleElimination(tournamentId);
        } else if ("Swiss System".equals(format)) {
            generateSwissSystem(tournamentId);
        } else if ("Lobby System".equals(format)) {
            generateLobbies(tournamentId);
        } else {
            generateSingleElimination(tournamentId);
        }
    }

    private void generateRoundRobin(int tournamentId) {
        List<Integer> participants = getParticipants(tournamentId);
        int numParticipants = participants.size();
        if (numParticipants < 2)
            return;

        // Circle method requires even number of participants
        List<Integer> list = new ArrayList<>(participants);
        if (numParticipants % 2 != 0) {
            list.add(-1); // -1 represents a 'Bye'
            numParticipants++;
        }

        int numDays = numParticipants - 1;
        int halfSize = numParticipants / 2;

        List<Match> generatedMatches = new ArrayList<>();
        int roundCount = 1;

        for (int day = 0; day < numDays; day++) {
            for (int i = 0; i < halfSize; i++) {
                int p1 = list.get(i);
                int p2 = list.get(numParticipants - 1 - i);

                // Ignore the dummy -1 participant ('Bye')
                if (p1 != -1 && p2 != -1) {
                    Match m = new Match();
                    m.setTournamentId(tournamentId);
                    m.setParticipant1Id(p1);
                    m.setParticipant2Id(p2);
                    m.setStatus("Scheduled");
                    m.setRound(roundCount);
                    generatedMatches.add(m);
                }
            }
            // Rotate the participants (keeping index 0 fixed)
            Integer last = list.remove(list.size() - 1);
            list.add(1, last);
            roundCount++;
        }

        // Assign strict future dates spaced chronologically by round to avoid same-day
        // overlays
        Random rand = new Random();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMM dd, yyyy - HH:mm");
        LocalDateTime baseDate = LocalDateTime.now().plusDays(1); // Tourney starts tomorrow

        for (Match m : generatedMatches) {
            // Guarantee a minimum of 2 days gap between sequential rounds
            int gapDays = (m.getRound() - 1) * 2;

            // Random time of the day between 10:xx AM and 10:xx PM
            int randomHours = 10 + rand.nextInt(13);

            // Round the minutes to 00 or 30
            int randomMins = rand.nextBoolean() ? 0 : 30;

            LocalDateTime matchTime = baseDate.plusDays(gapDays).withHour(randomHours).withMinute(randomMins);
            m.setMatchDate(matchTime.format(dtf));
        }

        // Shuffle all matches *after* dates are assigned to randomize the visual order
        // in FixturePanel
        Collections.shuffle(generatedMatches);

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            String insertMatchSql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, match_date, next_match_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertMatchSql)) {
                for (Match m : generatedMatches) {
                    stmt.setInt(1, m.getTournamentId());
                    stmt.setInt(2, m.getParticipant1Id());
                    stmt.setInt(3, m.getParticipant2Id());
                    stmt.setString(4, m.getStatus());
                    stmt.setInt(5, m.getRound());
                    stmt.setString(6, m.getMatchDate());
                    stmt.setNull(7, Types.INTEGER);
                    stmt.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void generateDoubleElimination(int tournamentId) {
        // Simplified: generates the upper bracket identical to single elimination.
        // Lower bracket matches would ideally be dynamically spun up upon match
        // resolution.
        generateSingleElimination(tournamentId);
    }

    private void generateSwissSystem(int tournamentId) {
        List<Integer> participants = getParticipants(tournamentId);
        if (participants.size() < 2)
            return;
        Collections.shuffle(participants);

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            String insertMatchSql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, next_match_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertMatchSql)) {
                for (int i = 0; i < participants.size(); i += 2) {
                    stmt.setInt(1, tournamentId);
                    stmt.setInt(2, participants.get(i));
                    if (i + 1 < participants.size()) {
                        stmt.setInt(3, participants.get(i + 1));
                    } else {
                        stmt.setNull(3, Types.INTEGER); // Bye
                    }
                    stmt.setString(4, "Scheduled");
                    stmt.setInt(5, 1); // Only generates round 1 pairings initially
                    stmt.setNull(6, Types.INTEGER);
                    stmt.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void generateLobbies(int tournamentId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            String insertMatchSql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, next_match_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertMatchSql)) {
                for (int i = 1; i <= 5; i++) { // Generate 5 lobby stages
                    stmt.setInt(1, tournamentId);
                    stmt.setNull(2, Types.INTEGER);
                    stmt.setNull(3, Types.INTEGER);
                    stmt.setString(4, "Scheduled");
                    stmt.setInt(5, i);
                    stmt.setNull(6, Types.INTEGER);
                    stmt.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void generateSingleElimination(int tournamentId) {
        List<Integer> participants = getParticipants(tournamentId);
        if (participants.size() < 2)
            return; // Need at least 2 participants

        Collections.shuffle(participants);

        // Determine number of rounds (power of 2)
        int numParticipants = participants.size();
        int rounds = (int) Math.ceil(Math.log(numParticipants) / Math.log(2));
        int fixtureSize = (int) Math.pow(2, rounds);

        int byes = fixtureSize - numParticipants;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Generate matches from final back to first round
            int totalMatches = fixtureSize - 1;
            int[] matchIds = new int[totalMatches + 1];

            String insertMatchSql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, next_match_id) VALUES (?, ?, ?, ?, ?, ?)";

            // First, create all match skeleton from root (final) to leaves
            // We use array 1-indexed to match binary tree math
            for (int i = 1; i <= totalMatches; i++) {
                int currentRound = rounds - (int) (Math.log(i) / Math.log(2));
                int nextMatchTreeIndex = i / 2;

                try (PreparedStatement stmt = conn.prepareStatement(insertMatchSql, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setInt(1, tournamentId);
                    stmt.setNull(2, Types.INTEGER); // TBD
                    stmt.setNull(3, Types.INTEGER); // TBD
                    stmt.setString(4, "Scheduled");
                    stmt.setInt(5, currentRound);

                    if (nextMatchTreeIndex > 0 && matchIds[nextMatchTreeIndex] != 0) {
                        stmt.setInt(6, matchIds[nextMatchTreeIndex]);
                    } else {
                        stmt.setNull(6, Types.INTEGER); // Final match
                    }

                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            matchIds[i] = rs.getInt(1);
                        }
                    }
                }
            }

            // Assign participants to the outermost round matches
            int firstRoundMatchesStart = fixtureSize / 2;
            int participantIndex = 0;

            String updateParticipantSql = "UPDATE matches SET participant1_id = ?, participant2_id = ? WHERE id = ?";

            for (int i = firstRoundMatchesStart; i <= totalMatches; i++) {
                int p1 = (participantIndex < participants.size()) ? participants.get(participantIndex++) : -1;
                int p2 = (participantIndex < participants.size() && byes == 0) ? participants.get(participantIndex++)
                        : -1;

                if (byes > 0 && p1 != -1) {
                    byes--;
                }

                try (PreparedStatement stmt = conn.prepareStatement(updateParticipantSql)) {
                    if (p1 != -1)
                        stmt.setInt(1, p1);
                    else
                        stmt.setNull(1, Types.INTEGER);
                    if (p2 != -1)
                        stmt.setInt(2, p2);
                    else
                        stmt.setNull(2, Types.INTEGER);
                    stmt.setInt(3, matchIds[i]);
                    stmt.executeUpdate();
                }
            }

            conn.commit();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns true if the given participant (player or team) is already enrolled in
     * the tournament.
     */
    public boolean isParticipantInTournament(int tournamentId, int participantId) {
        String sql = "SELECT COUNT(*) FROM tournament_participants WHERE tournament_id = ? AND participant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            stmt.setInt(2, participantId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * For TEAM tournaments: checks whether any player belonging to teamId is
     * already enrolled in tournamentId via a different team. Returns null if safe;
     * returns the blocking team name if there is a conflict.
     */
    public String getConflictingTeamName(int tournamentId, int newTeamId) {
        // Get all players in the new team
        TeamDAO tDao = new TeamDAO();
        List<Player> newTeamPlayers = tDao.getPlayersInTeam(newTeamId);
        if (newTeamPlayers.isEmpty())
            return null;

        // Get all teams already registered in the tournament
        List<Team> registeredTeams = getTeamParticipants(tournamentId);
        for (Team registeredTeam : registeredTeams) {
            if (registeredTeam.getId() == newTeamId)
                continue; // same team — caught by duplicate check elsewhere
            List<Player> registeredPlayers = tDao.getPlayersInTeam(registeredTeam.getId());
            for (Player rp : registeredPlayers) {
                for (Player np : newTeamPlayers) {
                    if (rp.getId() == np.getId()) {
                        return registeredTeam.getName(); // conflict found
                    }
                }
            }
        }
        return null;
    }

    /**
     * Calculates tournament-scoped points for every participant based on
     * match outcomes within this tournament only. Returns a map of
     * participantId -> points. Does NOT modify global player/team points.
     */
    public java.util.Map<Integer, Integer> calculatePointsForTournament(int tournamentId) {
        // Fetch tournament game for point rules
        String metaSql = "SELECT type, game FROM tournaments WHERE id = ?";
        String game = null;
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(metaSql)) {
            stmt.setInt(1, tournamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    game = rs.getString("game");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new java.util.HashMap<>();
        }

        int winPts = com.tournament.util.PointsRules.getWinPoints(game);

        // Tally points per participant from completed matches in this tournament
        String matchSql = "SELECT winner_id, participant1_id, participant2_id FROM matches "
                + "WHERE tournament_id = ? AND status = 'Completed' AND winner_id IS NOT NULL";
        java.util.Map<Integer, Integer> pointsMap = new java.util.HashMap<>();

        // Initialize all participants with 0 points
        List<Integer> allParticipants = getParticipants(tournamentId);
        for (int pid : allParticipants) {
            pointsMap.put(pid, 0);
        }

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(matchSql)) {
            stmt.setInt(1, tournamentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int winnerId = rs.getInt("winner_id");
                    int p1 = rs.getInt("participant1_id");
                    int p2 = rs.getInt("participant2_id");
                    pointsMap.merge(winnerId, winPts, Integer::sum);
                    // Ensure loser also appears in map with 0 if not already set
                    int loserId = (winnerId == p1) ? p2 : p1;
                    pointsMap.putIfAbsent(loserId, 0);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pointsMap;
    }

    public void generateSemis(int tournamentId, String tourneyType, String game) {
        // Delete existing matches
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM matches WHERE tournament_id = ?")) {
            stmt.setInt(1, tournamentId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // #5: Use tournament-scoped standings (not global) for top 4
        java.util.Map<Integer, Integer> pointsMap = calculatePointsForTournament(tournamentId);
        // Sort participants by tournament-scoped points descending
        List<java.util.Map.Entry<Integer, Integer>> sorted = new java.util.ArrayList<>(pointsMap.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        List<Integer> topIds = new java.util.ArrayList<>();
        for (int i = 0; i < Math.min(4, sorted.size()); i++) {
            topIds.add(sorted.get(i).getKey());
        }

        if (topIds.size() < 2)
            return; // Not enough to make a valid bracket

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Final Match (Round 2)
            String insertFinalSql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, next_match_id) VALUES (?, ?, ?, ?, ?, ?)";
            int finalMatchId = -1;
            try (PreparedStatement stmt = conn.prepareStatement(insertFinalSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, tournamentId);
                stmt.setNull(2, Types.INTEGER);
                stmt.setNull(3, Types.INTEGER);
                stmt.setString(4, "Scheduled");
                stmt.setInt(5, 2);
                stmt.setNull(6, Types.INTEGER);
                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next())
                        finalMatchId = rs.getInt(1);
                }
            }

            if (finalMatchId == -1) {
                conn.rollback();
                return;
            }

            String insertSemiSql = "INSERT INTO matches (tournament_id, participant1_id, participant2_id, status, round, next_match_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertSemiSql)) {
                // Semi 1 (Round 1): Rank 1 vs Rank 4
                stmt.setInt(1, tournamentId);
                stmt.setInt(2, topIds.get(0));
                if (topIds.size() > 3)
                    stmt.setInt(3, topIds.get(3));
                else
                    stmt.setNull(3, Types.INTEGER);
                stmt.setString(4, "Scheduled");
                stmt.setInt(5, 1);
                stmt.setInt(6, finalMatchId);
                stmt.executeUpdate();

                // Semi 2 (Round 1): Rank 2 vs Rank 3
                if (topIds.size() > 1) {
                    stmt.setInt(1, tournamentId);
                    stmt.setInt(2, topIds.get(1));
                    if (topIds.size() > 2)
                        stmt.setInt(3, topIds.get(2));
                    else
                        stmt.setNull(3, Types.INTEGER);
                    stmt.setString(4, "Scheduled");
                    stmt.setInt(5, 1);
                    stmt.setInt(6, finalMatchId);
                    stmt.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
