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

        JLabel titleLabel = new JLabel("Fixture Management   |   Select Tournament:");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        topPanel.add(titleLabel);

        tournamentCombo = new JComboBox<>();
        UITheme.setComboBoxPlaceholder(tournamentCombo, "Tournaments");
        topPanel.add(tournamentCombo);

        loadTournaments();

        JButton autoGenerateBtn = UITheme.createPrimaryButton("Auto-Generate Fixture");
        JButton generateSemisBtn = UITheme.createPrimaryButton("Generate Semis");
        if ("ADMIN".equals(currentUser.getRole())) {
            topPanel.add(autoGenerateBtn);
            topPanel.add(generateSemisBtn);
        }

        Runnable updateButtonState = () -> {
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null) {
                boolean isSolo = "Solo".equalsIgnoreCase(item.tournament.getType());
                autoGenerateBtn.setEnabled(!isSolo);
                generateSemisBtn.setEnabled(!isSolo);
            } else {
                autoGenerateBtn.setEnabled(false);
                generateSemisBtn.setEnabled(false);
            }
        };

        tournamentCombo.addActionListener(e -> {
            updateButtonState.run();
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null) {
                renderFixture(item.tournament);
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
        if (initialItem != null) {
            renderFixture(initialItem.tournament);
        }

        // Actions

        autoGenerateBtn.addActionListener(e -> {
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null) {
                String algorithm = determineAlgorithm(item.tournament.getGame());
                autoGenerateFixture(item.tournament, algorithm);
            }
        });

        generateSemisBtn.addActionListener(e -> {
            TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
            if (item != null) {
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
        List<Tournament> list = tournamentDAO.getAllTournaments();
        for (Tournament t : list) {
            tournamentCombo.addItem(new TournamentItem(t));
        }
    }

    private void renderFixture(Tournament tournament) {
        fixtureContainer.removeAll();
        List<Match> matches = matchDAO.getMatchesByTournament(tournament.getId());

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
        int res = JOptionPane.showConfirmDialog(this,
                "This will automatically enroll all eligible participants and generate the fixture. Existing fixture will be deleted. Proceed?",
                "Auto-Generate", JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION)
            return;

        List<Integer> existingIds = tournamentDAO.getParticipants(tournament.getId());

        if ("Solo".equalsIgnoreCase(tournament.getType())) {
            List<Player> allPlayers = playerDAO.getAllPlayers();
            for (Player p : allPlayers) {
                if (p.getGame().equals(tournament.getGame()) && !p.isBanned()) {
                    if (com.tournament.util.RankManager.meetsRequirement(p.getGame(), p.getSkillLevel(),
                            tournament.getMinSkillLevel())) {
                        if (!existingIds.contains(p.getId())) {
                            tournamentDAO.addParticipant(tournament.getId(), p.getId());
                            existingIds.add(p.getId());
                        }
                    }
                }
            }
        } else {
            List<Team> allTeams = teamDAO.getAllTeams();
            for (Team t : allTeams) {
                if (t.getGame().equals(tournament.getGame()) && !t.isBanned()) {
                    if (!existingIds.contains(t.getId())) {
                        tournamentDAO.addParticipant(tournament.getId(), t.getId());
                        existingIds.add(t.getId());
                    }
                }
            }
        }

        if (existingIds.size() < 2) {
            JOptionPane.showMessageDialog(this,
                    "Not enough eligible participants found to generate a fixture. Minimum 2 required.");
            return;
        }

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
        renderFixture(tournament);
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

        JPanel scorePanel = new JPanel(new GridLayout(3, 2, 10, 10));
        scorePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JSpinner p1Score = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
        JSpinner p2Score = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));

        scorePanel.add(new JLabel(p1Name + " Score:"));
        scorePanel.add(p1Score);
        scorePanel.add(new JLabel(p2Name + " Score:"));
        scorePanel.add(p2Score);
        scorePanel.add(new JLabel("Round " + match.getRound()));
        if (match.getMatchDate() != null) {
            scorePanel.add(new JLabel(match.getMatchDate()));
        } else {
            scorePanel.add(new JLabel(""));
        }

        int result = JOptionPane.showConfirmDialog(this, scorePanel,
                "Record Match Score", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int s1 = (int) p1Score.getValue();
            int s2 = (int) p2Score.getValue();

            if (s1 == s2) {
                JOptionPane.showMessageDialog(this, "Scores cannot be tied. A winner must be determined.",
                        "Invalid Score", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Integer winnerId = s1 > s2 ? match.getParticipant1Id() : match.getParticipant2Id();
            String winnerName = resolveName(winnerId, tourneyType);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Confirm Result:\n" + p1Name + " " + s1 + " - " + s2 + " " + p2Name
                            + "\n\n🏆 Winner: " + winnerName,
                    "Confirm Score", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                matchDAO.updateMatchScore(match.getId(), s1, s2, winnerId);

                // Advance winner to next bracket match if applicable
                if (match.getNextMatchId() != null && match.getNextMatchId() > 0) {
                    advanceWinnerToNextMatch(match.getId(), winnerId);
                }

                // Refresh
                TournamentItem item = (TournamentItem) tournamentCombo.getSelectedItem();
                if (item != null)
                    renderFixture(item.tournament);
            }
        }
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

            int requiredW = (maxRounds + 1) * 220 + 50;
            int requiredH = (int) Math.pow(2, Math.max(0, maxRounds - 1)) * 80 * 2 + 100;
            setPreferredSize(new Dimension(requiredW, Math.max(800, requiredH)));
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

            // Date / Status label
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            bottomPanel.setOpaque(false);
            if (match.getMatchDate() != null) {
                JLabel dateLabel = new JLabel(match.getMatchDate());
                dateLabel.setFont(new Font("SansSerif", Font.ITALIC, 9));
                dateLabel.setForeground(new Color(130, 130, 150));
                bottomPanel.add(dateLabel);
            }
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
