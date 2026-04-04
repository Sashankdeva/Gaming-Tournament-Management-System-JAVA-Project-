package com.tournament.ui;

import com.tournament.dao.MatchDAO;
import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.dao.TournamentDAO;
import com.tournament.model.Match;
import com.tournament.model.Player;
import com.tournament.model.Team;
import com.tournament.model.Tournament;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.tournament.util.UITheme;
import com.tournament.util.PointsRules;

public class FixturePanel extends JPanel {
    private TournamentDAO tournamentDAO = new TournamentDAO();
    private MatchDAO matchDAO = new MatchDAO();
    private PlayerDAO playerDAO = new PlayerDAO();
    private TeamDAO teamDAO = new TeamDAO();

    private JComboBox<TournamentItem> tournamentCombo;
    private JPanel fixtureContainer;
    private com.tournament.model.User currentUser;

    // Status color scheme
    private static final Color STATUS_SCHEDULED = new Color(60, 60, 80);
    private static final Color STATUS_COMPLETED = new Color(25, 60, 25);
    private static final Color WINNER_COLOR = new Color(80, 200, 120);
    private static final Color LOSER_COLOR = new Color(150, 80, 80);
    private static final Color SCORE_COLOR = new Color(255, 215, 0);

    public FixturePanel(MainFrame mainFrame, com.tournament.model.User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Fixture Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        topPanel.add(titleLabel);

        tournamentCombo = new JComboBox<>();
        UITheme.setComboBoxPlaceholder(tournamentCombo, "Tournaments");
        topPanel.add(tournamentCombo);

        loadTournaments();

        JButton autoGenerateBtn = UITheme.createPrimaryButton("Auto-Generate Fixture");
        JButton generateSemisBtn = UITheme.createPrimaryButton("Generate Semis");
        JButton simulateBtn = UITheme.createButton("🎲 Simulate All", new Color(128, 90, 213),
                new Color(147, 112, 219));
        if ("ADMIN".equals(currentUser.getRole())) {
            topPanel.add(autoGenerateBtn);
            topPanel.add(generateSemisBtn);
            topPanel.add(simulateBtn);
        }

        Runnable updateButtonState = () -> {
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null) {
                Tournament Tournament = item.tournament;
                boolean isSolo = "Solo".equalsIgnoreCase(Tournament.getType());
                String status = Tournament.getStatus();

                // Refresh status from DB in case it changed
                List<com.tournament.model.Tournament> allT = tournamentDAO.getAllTournaments();
                for (com.tournament.model.Tournament t : allT) {
                    if (t.getId() == Tournament.getId()) {
                        Tournament.setStatus(t.getStatus());
                        status = t.getStatus();
                        break;
                    }
                }

                boolean isActive = "Ongoing".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status);

                // Auto-Generate: disabled if tournament has fixtures already
                List<Match> existingMatches = matchDAO.getMatchesByTournament(Tournament.getId());
                autoGenerateBtn.setEnabled(!isActive && existingMatches.isEmpty());

                // Generate Semis: enabled when ALL matches are Completed
                // AND it's not a Solo tournament AND semis haven't been generated yet
                if (isSolo) {
                    generateSemisBtn.setEnabled(false);
                    generateSemisBtn.setToolTipText("Semi-finals are only for Team tournaments");
                } else if (existingMatches.isEmpty()) {
                    generateSemisBtn.setEnabled(false);
                    generateSemisBtn.setToolTipText("Generate fixtures first");
                } else {
                    boolean allDone = existingMatches.stream()
                            .allMatch(m -> "Completed".equals(m.getStatus()));
                    // Check if semi-final matches already exist (round > max group round)
                    int maxGroupRound = existingMatches.stream()
                            .mapToInt(Match::getRound).max().orElse(1);
                    // If semis were already generated, there will be matches with
                    // nextMatchId linking them (SE bracket pattern). A simple heuristic:
                    // if we already have exactly 3 matches (2 semis + 1 final), semis exist.
                    boolean semisAlreadyGenerated = existingMatches.stream()
                            .anyMatch(m -> m.getNextMatchId() != null && m.getNextMatchId() > 0);

                    if (allDone && !semisAlreadyGenerated) {
                        generateSemisBtn.setEnabled(true);
                        generateSemisBtn.setToolTipText("Generate Semi-Final bracket from top 4");
                    } else if (semisAlreadyGenerated) {
                        generateSemisBtn.setEnabled(false);
                        generateSemisBtn.setToolTipText("Semi-finals have already been generated");
                    } else {
                        generateSemisBtn.setEnabled(false);
                        generateSemisBtn.setToolTipText("All group stage matches must be completed first");
                    }
                }
            } else {
                autoGenerateBtn.setEnabled(false);
                generateSemisBtn.setEnabled(false);
            }
        };

        tournamentCombo.addActionListener(e -> {
            updateButtonState.run();
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null && item.tournament.getId() != 0) {
                renderFixture(item.tournament);
            } else {
                fixtureContainer.removeAll();
                fixtureContainer.revalidate();
                fixtureContainer.repaint();
            }
        });
        updateButtonState.run();

        add(topPanel, BorderLayout.NORTH);

        fixtureContainer = new ScrollablePanel();
        fixtureContainer.setLayout(new BorderLayout());

        JScrollPane scrollPane = new JScrollPane(fixtureContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Load initial fixture
        TournamentItem initialItem = (TournamentItem) tournamentCombo.getSelectedItem();
        if (initialItem != null && initialItem.tournament.getId() != 0) {
            renderFixture(initialItem.tournament);
        }

        // Actions

        autoGenerateBtn.addActionListener(e -> {
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null && item.tournament.getId() != 0) {
                String algorithm = determineAlgorithm(item.tournament.getGame());
                autoGenerateFixture(item.tournament, algorithm);
            }
        });

        generateSemisBtn.addActionListener(e -> {
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null && item.tournament.getId() != 0) {
                int res = JOptionPane.showConfirmDialog(FixturePanel.this,
                        "This will delete existing matches and create a 4-team Semi-Final bracket based on current leaderboards. Proceed?",
                        "Generate Semis", JOptionPane.YES_NO_OPTION);
                if (res == JOptionPane.YES_OPTION) {
                    tournamentDAO.generateSemis(item.tournament.getId(), item.tournament.getType(),
                            item.tournament.getGame());
                    renderFixture(item.tournament);
                }
            }
        });

        simulateBtn.addActionListener(e -> {
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item == null || item.tournament.getId() == 0)
                return;
            Tournament t = item.tournament;
            if ("Completed".equalsIgnoreCase(t.getStatus())) {
                JOptionPane.showMessageDialog(this, "Tournament is already completed.");
                return;
            }
            List<Match> scheduled = matchDAO.getMatchesByTournament(t.getId()).stream()
                    .filter(m -> "Scheduled".equals(m.getStatus())
                            && m.getParticipant1Id() > 0 && m.getParticipant2Id() > 0)
                    .collect(java.util.stream.Collectors.toList());
            if (scheduled.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No scheduled matches to simulate.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Simulate " + scheduled.size() + " scheduled match(es) with weighted random results?",
                    "Confirm Simulation", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION)
                return;

            java.util.Random rng = new java.util.Random();
            boolean isTeam = !"Solo".equalsIgnoreCase(t.getType());

            // Phase 1: DB-only loop — no Swing operations inside
            for (Match m : scheduled) {
                int p1 = m.getParticipant1Id();
                int p2 = m.getParticipant2Id();
                int pts1 = isTeam ? getTeamPoints(p1) : getPlayerPoints(p1);
                int pts2 = isTeam ? getTeamPoints(p2) : getPlayerPoints(p2);
                int total = pts1 + pts2;
                Integer winnerId = (total == 0)
                        ? (rng.nextBoolean() ? p1 : p2)
                        : (rng.nextInt(total) < pts1 ? p1 : p2);
                int ws = 3 + rng.nextInt(8);
                int ls = rng.nextInt(ws);
                int s1 = (winnerId.equals(p1)) ? ws : ls;
                int s2 = (winnerId.equals(p2)) ? ws : ls;
                // DB-only: record score + award game-specific points + advance bracket
                matchDAO.updateMatchScore(m.getId(), s1, s2, winnerId);
                int winPts = PointsRules.getWinPoints(t.getGame());
                if (isTeam) {
                    teamDAO.addWinAndPoints(winnerId, winPts);
                } else {
                    playerDAO.addPoints(winnerId, winPts);
                }
                if (m.getNextMatchId() != null && m.getNextMatchId() > 0) {
                    advanceWinnerToNextMatch(m.getId(), winnerId);
                }
            }

            // Phase 2: One UI refresh after all DB work is done
            List<Match> allMatches = matchDAO.getMatchesByTournament(t.getId());
            long completedCount = allMatches.stream().filter(m -> "Completed".equals(m.getStatus())).count();
            boolean hasSemiBracket = allMatches.stream()
                    .anyMatch(m -> m.getNextMatchId() != null && m.getNextMatchId() > 0);

            if (completedCount == allMatches.size() && !allMatches.isEmpty()) {
                // Only mark as Completed if it's Solo, OR if it's Team and semis have been
                // played
                if (!isTeam || hasSemiBracket) {
                    tournamentDAO.updateTournamentStatus(t.getId(), "Completed");
                    t.setStatus("Completed");
                }
                // else Team with no semis: keep Ongoing so user can generate semis
            } else if ("Upcoming".equalsIgnoreCase(t.getStatus())) {
                tournamentDAO.updateTournamentStatus(t.getId(), "Ongoing");
                t.setStatus("Ongoing");
            }
            renderFixture(t);
            updateButtonState.run();

            String statusMsg = "Completed".equals(t.getStatus())
                    ? "\nTournament is now COMPLETED!"
                    : "";
            JOptionPane.showMessageDialog(this,
                    "Simulation complete! " + scheduled.size() + " match(es) resolved." + statusMsg,
                    "Simulation Done", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private String determineAlgorithm(String game) {
        if (game == null)
            return "Single Elimination";
        if (game.equalsIgnoreCase("VALORANT") || game.equalsIgnoreCase("League of Legends")
                || game.equalsIgnoreCase("LoL")) {
            return "Round Robin";
        } else if (game.equalsIgnoreCase("Counter-Strike 2") || game.equalsIgnoreCase("CS2")) {
            return "Swiss System";
        } else if (game.equalsIgnoreCase("Dota 2") || game.equalsIgnoreCase("Dota")) {
            return "Round Robin";
        } else if (game.equalsIgnoreCase("Fortnite") || game.equalsIgnoreCase("PUBG: Battlegrounds")
                || game.equalsIgnoreCase("PUBG")) {
            return "Lobby System";
        } else {
            return "Single Elimination";
        }
    }

    private void loadTournaments() {
        tournamentCombo.removeAllItems();
        // Sentinel item for the UITheme placeholder to work gracefully
        tournamentCombo.addItem(new TournamentItem(new Tournament(0, "Select Tournament", "", "", "", "")));
        List<Tournament> list = tournamentDAO.getAllTournaments();
        for (Tournament t : list) {
            tournamentCombo.addItem(new TournamentItem(t));
        }
    }

    private void renderFixture(Tournament tournament) {
        fixtureContainer.removeAll();
        List<Match> matches = matchDAO.getMatchesByTournament(tournament.getId());

        // #6: Auto-correct tournament status based on actual match data
        if (!matches.isEmpty()) {
            long completedCount = matches.stream().filter(m -> "Completed".equals(m.getStatus())).count();
            boolean allDone = completedCount == matches.size();
            String currentStatus = tournament.getStatus();
            if (allDone && !"Completed".equalsIgnoreCase(currentStatus)) {
                boolean isTeam = !"Solo".equalsIgnoreCase(tournament.getType());
                boolean hasSemiBracket = matches.stream().anyMatch(m -> m.getNextMatchId() != null && m.getNextMatchId() > 0);
                if (!isTeam || hasSemiBracket) {
                    tournamentDAO.updateTournamentStatus(tournament.getId(), "Completed");
                    tournament.setStatus("Completed");
                }
            } else if (!allDone && "Completed".equalsIgnoreCase(currentStatus)) {
                tournamentDAO.updateTournamentStatus(tournament.getId(), "Ongoing");
                tournament.setStatus("Ongoing");
            } else if (completedCount > 0 && "Upcoming".equalsIgnoreCase(currentStatus)) {
                tournamentDAO.updateTournamentStatus(tournament.getId(), "Ongoing");
                tournament.setStatus("Ongoing");
            } else if (completedCount == 0 && "Upcoming".equalsIgnoreCase(currentStatus)) {
                // Fixtures generated but no matches completed yet -> Ongoing
                tournamentDAO.updateTournamentStatus(tournament.getId(), "Ongoing");
                tournament.setStatus("Ongoing");
            }
        }

        if (matches.isEmpty()) {
            JLabel emptyLabel = new JLabel("No fixture generated yet. Please manage participants and generate.");
            emptyLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            fixtureContainer.add(emptyLabel, BorderLayout.CENTER);
            fixtureContainer.revalidate();
            fixtureContainer.repaint();
            return;
        }

        // Stats bar
        long total = matches.size();
        long completed = matches.stream().filter(m -> "Completed".equals(m.getStatus())).count();
        long scheduled = total - completed;

        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        statsBar.add(createStatLabel("Total Matches: " + total, Color.WHITE));
        statsBar.add(createStatLabel("[v] Completed: " + completed, WINNER_COLOR));
        statsBar.add(createStatLabel("Scheduled: " + scheduled, new Color(100, 180, 255)));
        if (total > 0) {
            int pct = (int) (completed * 100 / total);
            statsBar.add(createStatLabel("Progress: " + pct + "%", SCORE_COLOR));
        }

        // Show Tournament Winner if Completed
        if ("Completed".equalsIgnoreCase(tournament.getStatus()) && !matches.isEmpty()) {
            boolean isTeam = !"Solo".equalsIgnoreCase(tournament.getType());
            Match finalMatch = matches.stream()
                .filter(m -> m.getNextMatchId() == null || m.getNextMatchId() == 0)
                .findFirst()
                .orElse(null);

            if (finalMatch != null && finalMatch.getWinnerId() != null && finalMatch.getWinnerId() > 0) {
                String winnerName = "Unknown";
                if (isTeam) {
                    Team wTeam = teamDAO.getTeamById(finalMatch.getWinnerId());
                    if (wTeam != null) winnerName = wTeam.getName();
                } else {
                    Player wPlayer = playerDAO.getPlayerById(finalMatch.getWinnerId());
                    if (wPlayer != null) winnerName = wPlayer.getName();
                }

                JLabel winnerBadge = new JLabel("  Tournament Winner: " + winnerName + "  ");
                winnerBadge.setFont(new Font("Segoe UI", Font.BOLD, 18));
                winnerBadge.setForeground(UITheme.STAT_PURPLE);
                winnerBadge.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.STAT_PURPLE, 2, true),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
                ));
                statsBar.add(winnerBadge);
            }
        }

        fixtureContainer.add(statsBar, BorderLayout.NORTH);

        // Determine max rounds
        int maxRounds = 0;
        for (Match m : matches) {
            if (m.getRound() > maxRounds)
                maxRounds = m.getRound();
        }

        DrawPanel drawPanel = new DrawPanel(matches, tournament.getType(), maxRounds);
        fixtureContainer.add(drawPanel, BorderLayout.CENTER);

        fixtureContainer.revalidate();
        fixtureContainer.repaint();
    }

    private JLabel createStatLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(color);
        return label;
    }

    private void autoGenerateFixture(Tournament tournament, String algorithm) {
        List<Integer> registeredIds = tournamentDAO.getParticipants(tournament.getId());
        String participantType = "Solo".equalsIgnoreCase(tournament.getType()) ? "players" : "teams";

        if (registeredIds.size() < 2) {
            JOptionPane.showMessageDialog(this,
                    "Not enough participants registered for this tournament.\n"
                            + "Please add at least 2 "
                            + ("Solo".equalsIgnoreCase(tournament.getType()) ? "players" : "teams")
                            + " in the Tournaments → Manage tab before generating a fixture.",
                    "Insufficient Participants", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (registeredIds.size() % 2 != 0) {
            JOptionPane.showMessageDialog(this,
                    "This tournament has " + registeredIds.size() + " registered " + participantType + ".\n"
                            + "An even number of participants is required to generate a valid fixture.\n"
                            + "Please add or remove a participant before generating fixtures.",
                    "Odd Number of Participants", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int res = JOptionPane.showConfirmDialog(this,
                "Generate fixture for " + registeredIds.size() + " registered participants?\n"
                        + "Any existing fixture will be deleted.",
                "Confirm Generate", JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION)
            return;

        List<Match> existing = matchDAO.getMatchesByTournament(tournament.getId());
        if (!existing.isEmpty()) {
            try (java.sql.Connection c = com.tournament.util.DatabaseConnection.getConnection();
                    java.sql.PreparedStatement st = c
                            .prepareStatement("DELETE FROM matches WHERE tournament_id = ?")) {
                st.setInt(1, tournament.getId());
                st.executeUpdate();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        tournamentDAO.generateFixture(tournament.getId(), algorithm);
        // #3/#6: Auto-set status to Ongoing when fixtures are first generated
        if ("Upcoming".equalsIgnoreCase(tournament.getStatus())) {
            tournamentDAO.updateTournamentStatus(tournament.getId(), "Ongoing");
            tournament.setStatus("Ongoing");
        }
        renderFixture(tournament);
    }

    // Helper: get team points for simulation weighting
    private int getTeamPoints(int teamId) {
        com.tournament.model.Team t = teamDAO.getAllTeams().stream()
                .filter(x -> x.getId() == teamId).findFirst().orElse(null);
        return t != null ? t.getPoints() : 0;
    }

    // Helper: get player points for simulation weighting
    private int getPlayerPoints(int playerId) {
        com.tournament.model.Player p = playerDAO.getPlayerById(playerId);
        return p != null ? p.getPoints() : 0;
    }

    /**
     * Shared result-recording logic used by both manual winner selection
     * and the Simulate All button. Updates match, awards points/wins,
     * advances bracket, and handles status transitions.
     */
    private void recordMatchResult(Match match, int s1, int s2, Integer winnerId, Tournament curTournament) {
        matchDAO.updateMatchScore(match.getId(), s1, s2, winnerId);

        // Points formula: game-specific win points via PointsRules
        int winPts = PointsRules.getWinPoints(curTournament.getGame());
        boolean isTeam = !"Solo".equalsIgnoreCase(curTournament.getType());
        if (winnerId != null && winnerId > 0) {
            if (isTeam) {
                teamDAO.addWinAndPoints(winnerId, winPts);
            } else {
                playerDAO.addPoints(winnerId, winPts);
            }
        }

        // Advance winner to next bracket slot
        if (match.getNextMatchId() != null && match.getNextMatchId() > 0) {
            advanceWinnerToNextMatch(match.getId(), winnerId);
        }

        // Auto-status transitions
        List<Match> allMatches = matchDAO.getMatchesByTournament(curTournament.getId());
        long completedCount = allMatches.stream().filter(m -> "Completed".equals(m.getStatus())).count();
        boolean allDone = completedCount == allMatches.size() && !allMatches.isEmpty();

        if (allDone) {
            boolean hasSemiBracket = allMatches.stream()
                    .anyMatch(m -> m.getNextMatchId() != null && m.getNextMatchId() > 0);
            // For Team tournaments, only mark Completed if semis have been played
            if (!isTeam || hasSemiBracket) {
                tournamentDAO.updateTournamentStatus(curTournament.getId(), "Completed");
                curTournament.setStatus("Completed");
                Match finalMatch = allMatches.stream()
                        .filter(m -> m.getNextMatchId() == null || m.getNextMatchId() == 0)
                        .reduce((a, b) -> b).orElse(null);
                if (finalMatch != null && finalMatch.getWinnerId() != null) {
                    String fw = resolveName(finalMatch.getWinnerId(), curTournament.getType());
                    JOptionPane.showMessageDialog(FixturePanel.this,
                            "🏆 Tournament COMPLETED!\n\nWINNER: " + fw + "\n\nCongratulations!",
                            "Tournament Complete", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            // else Team with no semis: keep Ongoing so Generate Semis can activate
        } else if (completedCount == 1 && "Upcoming".equalsIgnoreCase(curTournament.getStatus())) {
            tournamentDAO.updateTournamentStatus(curTournament.getId(), "Ongoing");
            curTournament.setStatus("Ongoing");
        }

        renderFixture(curTournament);
    }

    /** Show score dialog for admin to record match result */
    private void showScoreDialog(Match match, String tourneyType) {
        if (!"ADMIN".equals(currentUser.getRole()))
            return;
        if ("Completed".equals(match.getStatus())) {
            // Show result info for completed matches
            String p1Name = resolveName(match.getParticipant1Id(), tourneyType);
            String p2Name = resolveName(match.getParticipant2Id(), tourneyType);
            String winnerName = resolveName(match.getWinnerId(), tourneyType);
            JOptionPane.showMessageDialog(this,
                    "Match Result:\n\n" + p1Name + "  " + match.getParticipant1Score()
                            + " - " + match.getParticipant2Score() + "  " + p2Name
                            + "\n\n🏆 Winner: " + winnerName,
                    "Match Result", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (match.getParticipant1Id() <= 0 || match.getParticipant2Id() <= 0) {
            JOptionPane.showMessageDialog(this, "Both participants must be determined before recording a score.",
                    "Cannot Record", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String p1Name = resolveName(match.getParticipant1Id(), tourneyType);
        String p2Name = resolveName(match.getParticipant2Id(), tourneyType);

        // --- Winner Selection UI ---
        JPanel winPanel = new JPanel();
        winPanel.setLayout(new BoxLayout(winPanel, BoxLayout.Y_AXIS));
        winPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Header info
        JLabel headerLabel = new JLabel("<html><b>Round " + match.getRound() + "</b>   "
                + (match.getMatchDate() != null ? "<i>" + match.getMatchDate() + "</i>" : "") + "</html>");
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        winPanel.add(headerLabel);
        winPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel vsLabel = new JLabel("<html><font size='+1'><b>" + p1Name + "</b></font>"
                + "  <font color='gray'>vs</font>  "
                + "<font size='+1'><b>" + p2Name + "</b></font></html>");
        vsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        winPanel.add(vsLabel);
        winPanel.add(Box.createRigidArea(new Dimension(0, 16)));

        JLabel selectLabel = new JLabel("🏆  Select Winner:");
        selectLabel.setFont(selectLabel.getFont().deriveFont(Font.BOLD));
        selectLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        winPanel.add(selectLabel);
        winPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        ButtonGroup group = new ButtonGroup();
        JRadioButton rb1 = new JRadioButton("🏆  " + p1Name);
        JRadioButton rb2 = new JRadioButton("🏆  " + p2Name);
        rb1.setFont(rb1.getFont().deriveFont(14f));
        rb2.setFont(rb2.getFont().deriveFont(14f));
        rb1.setAlignmentX(Component.LEFT_ALIGNMENT);
        rb2.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(rb1);
        group.add(rb2);
        winPanel.add(rb1);
        winPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        winPanel.add(rb2);

        int result = JOptionPane.showConfirmDialog(this, winPanel,
                "Select Match Winner", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION)
            return;

        if (!rb1.isSelected() && !rb2.isSelected()) {
            JOptionPane.showMessageDialog(this, "Please select a winner before confirming.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer winnerId = rb1.isSelected() ? match.getParticipant1Id() : match.getParticipant2Id();
        // Winner gets score 1, loser 0 (symbolic; actual record is the winnerId)
        int s1 = rb1.isSelected() ? 1 : 0;
        int s2 = rb1.isSelected() ? 0 : 1;

        TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
        if (item == null || item.tournament.getId() == 0)
            return;
        recordMatchResult(match, s1, s2, winnerId, item.tournament);
    }

    /** Advance winner to next match in the bracket */
    private void advanceWinnerToNextMatch(int matchId, int winnerId) {
        try (java.sql.Connection conn = com.tournament.util.DatabaseConnection.getConnection()) {
            String findNextSql = "SELECT next_match_id FROM matches WHERE id = ?";
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(findNextSql)) {
                stmt.setInt(1, matchId);
                try (java.sql.ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Integer nextMatchId = (Integer) rs.getObject("next_match_id");
                        if (nextMatchId != null && nextMatchId > 0) {
                            String checkSlots = "SELECT participant1_id, participant2_id FROM matches WHERE id = ?";
                            try (java.sql.PreparedStatement checkStmt = conn.prepareStatement(checkSlots)) {
                                checkStmt.setInt(1, nextMatchId);
                                try (java.sql.ResultSet slotRs = checkStmt.executeQuery()) {
                                    if (slotRs.next()) {
                                        int p1 = slotRs.getInt("participant1_id");
                                        boolean p1Null = slotRs.wasNull();
                                        int p2 = slotRs.getInt("participant2_id");
                                        boolean p2Null = slotRs.wasNull();

                                        String updateSql;
                                        if (p1Null || p1 == 0) {
                                            updateSql = "UPDATE matches SET participant1_id = ? WHERE id = ?";
                                        } else if (p2Null || p2 == 0) {
                                            updateSql = "UPDATE matches SET participant2_id = ? WHERE id = ?";
                                        } else {
                                            return;
                                        }
                                        try (java.sql.PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                                            updateStmt.setInt(1, winnerId);
                                            updateStmt.setInt(2, nextMatchId);
                                            updateStmt.executeUpdate();
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String resolveName(Integer id, String tourneyType) {
        if (id == null || id <= 0)
            return "TBD/Bye";
        if ("Solo".equalsIgnoreCase(tourneyType)) {
            Player p = playerDAO.getPlayerById(id);
            return p != null ? p.getName() : "ID:" + id;
        } else {
            Team t = teamDAO.getAllTeams().stream().filter(x -> x.getId() == id).findFirst().orElse(null);
            return t != null ? t.getName() : "Team:" + id;
        }
    }

    // Custom panel to draw the bracket tree and handle drag-and-drop
    private class DrawPanel extends JPanel {
        private List<Match> matches;
        private String tourneyType;
        private int maxRounds;
        private Map<Integer, Point> matchNodeLocations = new HashMap<>();
        private Map<Integer, MatchNodePanel> nodePanels = new HashMap<>();

        public DrawPanel(List<Match> matches, String tourneyType, int maxRounds) {
            this.matches = matches;
            this.tourneyType = tourneyType;
            this.maxRounds = maxRounds;
            setLayout(null); // Absolute positioning

            for (Match m : matches) {
                MatchNodePanel node = new MatchNodePanel(m, tourneyType, m.getRound());
                nodePanels.put(m.getId(), node);
                add(node);
            }

            // Compute preferred size dynamically based on match count
            boolean hasTree = matches.stream().anyMatch(m -> m.getNextMatchId() != null && m.getNextMatchId() > 0);
            if (hasTree) {
                int requiredW = (maxRounds + 1) * 220 + 50;
                // Scale height based on first-round matches (leaves of the tree)
                long leafCount = matches.stream().filter(m -> {
                    return matches.stream()
                            .noneMatch(child -> child.getNextMatchId() != null && child.getNextMatchId() == m.getId());
                }).count();
                int requiredH = (int) Math.max(leafCount, 2) * 90 + 100;
                setPreferredSize(new Dimension(requiredW, Math.max(400, requiredH)));
            } else {
                // Grid layout: compute based on match count
                int cols = Math.max(1, 4);
                int rows = (int) Math.ceil((double) matches.size() / cols);
                int requiredW = cols * (170 + 20) + 40;
                int requiredH = rows * (70 + 20) + 100;
                setPreferredSize(new Dimension(requiredW, Math.max(300, requiredH)));
            }
        }

        @Override
        public void doLayout() {
            super.doLayout();
            recalculateLayout();
        }

        private void recalculateLayout() {
            if (matches == null || matches.isEmpty())
                return;

            boolean isTree = false;
            for (Match m : matches) {
                if (m.getNextMatchId() != null && m.getNextMatchId() > 0) {
                    isTree = true;
                    break;
                }
            }

            int boxWidth = 170;
            int boxHeight = 70;

            if (!isTree) {
                // Grid layout for Round Robin / Lobbies
                int xMargin = 20;
                int yMargin = 20;
                int cols = Math.max(1, getWidth() / (boxWidth + xMargin));

                int r = 0, c = 0;
                for (Match m : matches) {
                    int x = xMargin + c * (boxWidth + xMargin);
                    int y = yMargin + r * (boxHeight + yMargin);

                    MatchNodePanel node = nodePanels.get(m.getId());
                    if (node != null) {
                        node.setBounds(x, y, boxWidth, boxHeight);
                    }

                    c++;
                    if (c >= cols) {
                        c = 0;
                        r++;
                    }
                }

                setPreferredSize(new Dimension(getWidth(), Math.max(800, (r + 1) * (boxHeight + yMargin) + 100)));
                return;
            }

            Match root = matches.stream().filter(m -> m.getNextMatchId() == null || m.getNextMatchId() == 0).findFirst()
                    .orElse(null);
            if (root == null)
                return;

            int xSpacing = 220;
            int startYSpacing = 80;

            int requiredW = maxRounds * xSpacing + 100;
            int requiredH = (int) Math.pow(2, Math.max(0, maxRounds - 1)) * startYSpacing * 2;

            int w = getWidth();
            int h = getHeight();

            int startX = Math.max(0, (w - requiredW) / 2);
            int yCenter = Math.max(h / 2, requiredH / 2);

            matchNodeLocations.clear();
            layoutNodesDynamic(root, maxRounds, yCenter, boxWidth, boxHeight, xSpacing, startYSpacing, startX);
        }

        private int layoutNodesDynamic(Match m, int currentRound, int yCenter, int bw, int bh, int xs, int ys,
                int startX) {
            List<Match> children = matches.stream()
                    .filter(x -> x.getNextMatchId() != null && x.getNextMatchId() == m.getId()).toList();

            int x = startX + (maxRounds - currentRound) * xs + 20;

            int ySpacing = ys * (int) Math.pow(2, Math.max(0, currentRound - 1));

            int myY = yCenter;

            if (children.size() == 2) {
                int y1 = layoutNodesDynamic(children.get(0), currentRound - 1, yCenter - ySpacing / 2, bw, bh, xs, ys,
                        startX);
                int y2 = layoutNodesDynamic(children.get(1), currentRound - 1, yCenter + ySpacing / 2, bw, bh, xs, ys,
                        startX);
                myY = (y1 + y2) / 2;
            } else if (children.size() == 1) {
                myY = layoutNodesDynamic(children.get(0), currentRound - 1, yCenter, bw, bh, xs, ys, startX);
            }

            matchNodeLocations.put(m.getId(), new Point(x + bw, myY + bh / 2));

            MatchNodePanel node = nodePanels.get(m.getId());
            if (node != null) {
                node.setBounds(x, myY, bw, bh);
            }

            return myY;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(2f));

            // Draw connecting lines
            for (Match m : matches) {
                if (m.getNextMatchId() != null && m.getNextMatchId() > 0) {
                    Point start = matchNodeLocations.get(m.getId());
                    Point endNode = matchNodeLocations.get(m.getNextMatchId());

                    if (start != null && endNode != null) {
                        // Color line based on match status
                        if ("Completed".equals(m.getStatus())) {
                            g2.setColor(WINNER_COLOR.darker());
                        } else {
                            g2.setColor(new Color(100, 100, 120));
                        }

                        int endX = endNode.x - 170;
                        int endY = endNode.y;

                        int midX = start.x + (endX - start.x) / 2;
                        g2.drawLine(start.x, start.y, midX, start.y);
                        g2.drawLine(midX, start.y, midX, endY);
                        g2.drawLine(midX, endY, endX, endY);
                    }
                }
            }
        }
    }

    private class MatchNodePanel extends JPanel {
        private Match match;

        public MatchNodePanel(Match match, String tourneyType, int round) {
            this.match = match;
            setLayout(new BorderLayout(0, 2));

            boolean isCompleted = "Completed".equals(match.getStatus());

            // Background color based on status
            Color bgColor = isCompleted ? STATUS_COMPLETED : STATUS_SCHEDULED;
            Color borderColor = isCompleted ? WINNER_COLOR.darker() : new Color(80, 80, 100);

            setBackground(bgColor);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderColor, isCompleted ? 2 : 1),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));

            // Round label
            String roundLabel = "R" + round;
            if (match.getNextMatchId() == null || match.getNextMatchId() == 0) {
                roundLabel = "🏆 FINAL";
            }
            JLabel roundLbl = new JLabel(roundLabel, SwingConstants.RIGHT);
            roundLbl.setFont(new Font("SansSerif", Font.BOLD, 9));
            roundLbl.setForeground(new Color(150, 150, 170));
            add(roundLbl, BorderLayout.NORTH);

            String p1Name = resolveName(match.getParticipant1Id(), tourneyType);
            String p2Name = resolveName(match.getParticipant2Id(), tourneyType);

            JPanel namesPanel = new JPanel(new GridLayout(2, 1, 0, 1));
            namesPanel.setOpaque(false);

            JLabel p1Label = new JLabel(" " + p1Name);
            JLabel p2Label = new JLabel(" " + p2Name);
            p1Label.setFont(new Font("SansSerif", Font.PLAIN, 11));
            p2Label.setFont(new Font("SansSerif", Font.PLAIN, 11));

            // Highlight winner/loser for completed matches
            if (isCompleted && match.getWinnerId() != null) {
                if (match.getWinnerId() == match.getParticipant1Id()) {
                    p1Label.setText(" ✓ " + p1Name + "  (" + match.getParticipant1Score() + ")");
                    p1Label.setForeground(WINNER_COLOR);
                    p1Label.setFont(new Font("SansSerif", Font.BOLD, 11));
                    p2Label.setText("   " + p2Name + "  (" + match.getParticipant2Score() + ")");
                    p2Label.setForeground(LOSER_COLOR);
                } else {
                    p1Label.setText("   " + p1Name + "  (" + match.getParticipant1Score() + ")");
                    p1Label.setForeground(LOSER_COLOR);
                    p2Label.setText(" ✓ " + p2Name + "  (" + match.getParticipant2Score() + ")");
                    p2Label.setForeground(WINNER_COLOR);
                    p2Label.setFont(new Font("SansSerif", Font.BOLD, 11));
                }
            }

            namesPanel.add(p1Label);
            namesPanel.add(p2Label);
            add(namesPanel, BorderLayout.CENTER);

            // Date / Status label - always visible
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            bottomPanel.setOpaque(false);
            String dateText = (match.getMatchDate() != null) ? match.getMatchDate() : "Date: TBD";
            JLabel dateLabel = new JLabel(dateText);
            dateLabel.setFont(new Font("SansSerif", Font.ITALIC, 9));
            dateLabel.setForeground(new Color(130, 130, 150));
            bottomPanel.add(dateLabel);
            if (isCompleted) {
                JLabel statusLabel = new JLabel("  [v]");
                statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
                bottomPanel.add(statusLabel);
            }
            add(bottomPanel, BorderLayout.SOUTH);

            // Click to record score (admin only)
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    showScoreDialog(match, tourneyType);
                }

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(SCORE_COLOR, 2),
                            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(borderColor, isCompleted ? 2 : 1),
                            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
                }
            });

            // Drag and drop for round 1 only
            if (round == 1 && !isCompleted) {
                setupDragAndDrop(p1Label, match.getId(), match.getParticipant1Id());
                setupDragAndDrop(p2Label, match.getId(), match.getParticipant2Id());
            }
        }

        private void setupDragAndDrop(JLabel label, int dragMatchId, int dragParticipantId) {
            DragSource ds = new DragSource();
            ds.createDefaultDragGestureRecognizer(label, DnDConstants.ACTION_MOVE, dge -> {
                if (dragParticipantId <= 0)
                    return;
                String data = dragMatchId + ":" + dragParticipantId;
                StringSelection transferable = new StringSelection(data);
                ds.startDrag(dge, DragSource.DefaultMoveDrop, transferable, null);
            });

            new DropTarget(label, new DropTargetAdapter() {
                @Override
                public void drop(DropTargetDropEvent dtde) {
                    try {
                        dtde.acceptDrop(DnDConstants.ACTION_MOVE);
                        Transferable t = dtde.getTransferable();
                        String data = (String) t.getTransferData(DataFlavor.stringFlavor);
                        String[] parts = data.split(":");
                        int sourceMatchId = Integer.parseInt(parts[0]);
                        int sourceParticipantId = Integer.parseInt(parts[1]);

                        if (sourceMatchId != dragMatchId || sourceParticipantId != dragParticipantId) {
                            matchDAO.swapParticipants(sourceMatchId, sourceParticipantId, dragMatchId,
                                    dragParticipantId);
                            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
                            if (item != null) {
                                renderFixture(item.tournament);
                            }
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });
        }
    }

    private static class TournamentItem {
        Tournament tournament;

        public TournamentItem(Tournament t) {
            this.tournament = t;
        }

        @Override
        public String toString() {
            return tournament.getId() + " - " + tournament.getName() + " (" + tournament.getStatus() + ")";
        }
    }

    private class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 100;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            if (getParent() instanceof JViewport) {
                return getParent().getWidth() > getPreferredSize().width;
            }
            return false;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            if (getParent() instanceof JViewport) {
                return getParent().getHeight() > getPreferredSize().height;
            }
            return false;
        }
    }
}
