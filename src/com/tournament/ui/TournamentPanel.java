package com.tournament.ui;

import com.tournament.dao.TournamentDAO;
import com.tournament.model.Tournament;
import com.tournament.model.Player;
import com.tournament.model.Team;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import com.tournament.util.RankManager;
import com.tournament.util.UITheme;

public class TournamentPanel extends JPanel {
    private TournamentDAO dao = new TournamentDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JComboBox<String> statusFilterBox;
    private JComboBox<String> gameFilterBox;
    private JComboBox<String> typeFilterBox;
    private JComboBox<String> minSkillFilterBox;

    private com.tournament.model.User currentUser;

    public TournamentPanel(MainFrame mainFrame, com.tournament.model.User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        if ("ADMIN".equals(currentUser.getRole())) {
            JTabbedPane tabbedPane = new JTabbedPane();

            // --- Manage Tab ---
            JPanel managePanel = new JPanel(new BorderLayout());

            JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField nameField = UITheme.createTextField("Tournament Name");
            nameField.setColumns(10);
            formPanel.add(nameField);

            JComboBox<String> gameBox = new JComboBox<>(RankManager.getGames().toArray(new String[0]));
            UITheme.setComboBoxPlaceholder(gameBox, "Game");
            formPanel.add(gameBox);

            JComboBox<String> typeBox = new JComboBox<>();
            UITheme.setComboBoxPlaceholder(typeBox, "Type");
            formPanel.add(typeBox);

            JComboBox<String> minSkillBox = new JComboBox<>(
                    RankManager.getBasicRanks((String) gameBox.getSelectedItem()).toArray(new String[0]));
            UITheme.setComboBoxPlaceholder(minSkillBox, "Min Skill");
            formPanel.add(minSkillBox);

            Runnable updateTypeBox = () -> {
                String selectedGame = (String) gameBox.getSelectedItem();
                String currentType = (String) typeBox.getSelectedItem();
                typeBox.removeAllItems();
                if (selectedGame != null && (selectedGame.toLowerCase().contains("fortnite")
                        || selectedGame.toLowerCase().contains("pubg"))) {
                    typeBox.addItem("Solo");
                    typeBox.addItem("Team");
                } else {
                    typeBox.addItem("Team");
                }
                if (currentType != null) {
                    if (currentType.equals("Solo")
                            && !(selectedGame != null && (selectedGame.toLowerCase().contains("fortnite")
                                    || selectedGame.toLowerCase().contains("pubg")))) {
                        typeBox.setSelectedItem("Team");
                    } else {
                        typeBox.setSelectedItem(currentType);
                    }
                }
            };

            updateTypeBox.run();

            gameBox.addActionListener(e -> {
                minSkillBox.removeAllItems();
                for (String rank : RankManager.getBasicRanks((String) gameBox.getSelectedItem())) {
                    minSkillBox.addItem(rank);
                }
                updateTypeBox.run();
            });

            JButton addBtn = UITheme.createPrimaryButton("Create Tournament");
            formPanel.add(addBtn);

            JButton changeStatusBtn = UITheme.createPrimaryButton("Change Status");
            formPanel.add(changeStatusBtn);

            JButton deleteTournamentBtn = UITheme.createButton("Delete Tournament", UITheme.errorColor,
                    new Color(200, 50, 50));
            formPanel.add(deleteTournamentBtn);

            managePanel.add(formPanel, BorderLayout.NORTH);

            tableModel = new DefaultTableModel(
                    new String[] { "ID", "Name", "Game", "Type", "Status", "Min Skill", "Participants" },
                    0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            table = new JTable(tableModel);
            UITheme.centerTableText(table);
            UITheme.setColumnWidths(table, new int[] { 1, 4, 3, 1, 2, 2, 1 });

            // Status pill badge renderer
            table.getColumnModel().getColumn(4).setCellRenderer(new StatusPillRenderer());

            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
            splitPane.setTopComponent(new JScrollPane(table));

            JPanel bottomPanel = new JPanel(new BorderLayout());

            DefaultTableModel participantTableModel = new DefaultTableModel(
                    new String[] { "ID", "Name", "Game", "Rank/Wins", "Points" }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            JTable participantTable = new JTable(participantTableModel);
            UITheme.centerTableText(participantTable);
            // ID, Name, Game, Rank/Wins, Points
            UITheme.setColumnWidths(participantTable, new int[] { 1, 4, 3, 2, 2 });
            bottomPanel.add(new JScrollPane(participantTable), BorderLayout.CENTER);

            JPanel participantControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            participantControlPanel
                    .setBorder(BorderFactory.createTitledBorder("Manage Participants for Selected Tournament"));
            JTextField pIdField = UITheme.createTextField("Participant ID");
            pIdField.setColumns(8);
            participantControlPanel.add(pIdField);

            JButton addParticipantBtn = UITheme.createPrimaryButton("Add Participant");
            participantControlPanel.add(addParticipantBtn);

            bottomPanel.add(participantControlPanel, BorderLayout.NORTH);
            splitPane.setBottomComponent(bottomPanel);
            splitPane.setDividerLocation(200);

            managePanel.add(splitPane, BorderLayout.CENTER);

            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        String type = table.getValueAt(row, 3).toString();
                        if ("Solo".equalsIgnoreCase(type.trim())) {
                            participantControlPanel.setBorder(BorderFactory.createTitledBorder(
                                    BorderFactory.createLineBorder(Color.GRAY),
                                    "Manage Participants for: " + table.getValueAt(row, 1) + " (Solo)",
                                    javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                                    javax.swing.border.TitledBorder.DEFAULT_POSITION,
                                    new Font("SansSerif", Font.PLAIN, 12),
                                    Color.GRAY));
                            pIdField.putClientProperty("placeholder", "Player ID to Add");
                            addParticipantBtn.setText("Add Player");
                            participantTableModel.setColumnCount(0);
                            participantTableModel.setColumnIdentifiers(
                                    new Object[] { "Player ID", "Name", "Game", "Rank", "Points" });
                        } else {
                            participantControlPanel.setBorder(BorderFactory.createTitledBorder(
                                    BorderFactory.createLineBorder(Color.GRAY),
                                    "Manage Participants for: " + table.getValueAt(row, 1) + " (Team)",
                                    javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                                    javax.swing.border.TitledBorder.DEFAULT_POSITION,
                                    new Font("SansSerif", Font.PLAIN, 12),
                                    Color.GRAY));
                            pIdField.putClientProperty("placeholder", "Team ID to Add");
                            addParticipantBtn.setText("Add Team");
                            participantTableModel.setColumnCount(0);
                            participantTableModel
                                    .setColumnIdentifiers(new Object[] { "Team ID", "Name", "Game", "Wins", "Points" });
                        }
                        pIdField.repaint();
                        participantControlPanel.revalidate();
                        participantControlPanel.repaint();
                        loadParticipants(row, participantTableModel);
                    }
                }
            });

            addParticipantBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Please select a tournament from the table first.");
                    return;
                }

                String idStr = pIdField.getText();
                if (idStr.isEmpty()) {
                    String p = (String) pIdField.getClientProperty("placeholder");
                    JOptionPane.showMessageDialog(this,
                            "Please enter a " + (p != null ? p.replace(" to Add", "") : "Participant ID"));
                    return;
                }

                try {
                    int participantId = Integer.parseInt(idStr);
                    int tournamentId = Integer.parseInt(table.getValueAt(row, 0).toString());

                    // Check if participant is banned before allowing enrollment
                    String tournamentType = table.getValueAt(row, 3).toString();
                    if ("Solo".equalsIgnoreCase(tournamentType)) {
                        com.tournament.model.Player p = new com.tournament.dao.PlayerDAO().getPlayerById(participantId);
                        if (p != null && p.isBanned()) {
                            JOptionPane.showMessageDialog(this,
                                    "[!] Cannot add player -- BANNED!\n"
                                            + (p.getBanReason() != null ? "Reason: " + p.getBanReason() : ""),
                                    "Enrollment Blocked", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    } else {
                        java.util.List<com.tournament.model.Team> allTeams = new com.tournament.dao.TeamDAO()
                                .getAllTeams();
                        com.tournament.model.Team t = allTeams.stream()
                                .filter(tm -> tm.getId() == participantId).findFirst().orElse(null);
                        if (t != null && t.isBanned()) {
                            JOptionPane.showMessageDialog(this,
                                    "[!] Cannot add team -- BANNED!\n"
                                            + (t.getBanReason() != null ? "Reason: " + t.getBanReason() : ""),
                                    "Enrollment Blocked", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }

                    dao.addParticipant(tournamentId, participantId);

                    pIdField.setText("");
                    loadParticipants(row, participantTableModel);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "ID must be a valid number.");
                }
            });

            addBtn.addActionListener(e -> {
                String name = nameField.getText();
                String game = (String) gameBox.getSelectedItem();
                String type = (String) typeBox.getSelectedItem();
                String minSkillLevel = (String) minSkillBox.getSelectedItem();
                if (!name.isEmpty() && game != null && minSkillLevel != null) {
                    try {
                        dao.addTournament(new Tournament(0, name, game, type, "Upcoming", minSkillLevel));
                        nameField.setText("");
                        gameBox.setSelectedIndex(0);
                        minSkillBox.setSelectedIndex(0);
                        loadData();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error creating tournament.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please fill all fields.");
                }
            });

            changeStatusBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Select a tournament first.");
                    return;
                }
                int tournamentId = Integer.parseInt(table.getValueAt(row, 0).toString());
                String currentStatus = table.getValueAt(row, 4).toString();
                String[] options = { "Upcoming", "Ongoing", "Completed" };
                String newStatus = (String) JOptionPane.showInputDialog(this,
                        "Current Status: " + currentStatus + "\nSelect new status:",
                        "Change Tournament Status", JOptionPane.PLAIN_MESSAGE,
                        null, options, currentStatus);
                if (newStatus != null && !newStatus.equals(currentStatus)) {
                    dao.updateTournamentStatus(tournamentId, newStatus);
                    loadData();
                }
            });

            deleteTournamentBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Select a tournament first.");
                    return;
                }
                int tournamentId = Integer.parseInt(table.getValueAt(row, 0).toString());
                String name2 = table.getValueAt(row, 1).toString();
                int confirm = JOptionPane.showConfirmDialog(this,
                        "⚠ Delete tournament '" + name2
                                + "'?\n\nThis will also delete all matches and participant entries.",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    dao.deleteTournament(tournamentId);
                    loadData();
                }
            });

            tabbedPane.addTab("Manage", managePanel);

            // --- Browse Tab ---
            JPanel browsePanel = new JPanel(new BorderLayout());

            JPanel browseTopWrapper = new JPanel();
            browseTopWrapper.setLayout(new BoxLayout(browseTopWrapper, BoxLayout.Y_AXIS));
            browseTopWrapper.add(createStatsPanel());
            JPanel browseTopPanel = createFilterPanel();
            browseTopWrapper.add(browseTopPanel);
            browsePanel.add(browseTopWrapper, BorderLayout.NORTH);

            JTable browseTable = new JTable(tableModel);
            UITheme.centerTableText(browseTable);
            UITheme.setColumnWidths(browseTable, new int[] { 1, 4, 3, 1, 2, 2, 1 });
            browseTable.getColumnModel().getColumn(4).setCellRenderer(new StatusPillRenderer());
            browsePanel.add(new JScrollPane(browseTable), BorderLayout.CENTER);

            tabbedPane.addTab("Browse", browsePanel);

            add(tabbedPane, BorderLayout.CENTER);
            tabbedPane.setSelectedIndex(1); // Default to Browse tab

        } else {
            // Filter and Join functionality for USERS
            JPanel topPanel = new JPanel(new BorderLayout());

            JPanel userControlPanel = new JPanel(new BorderLayout());

            // Stats cards at top for user
            userControlPanel.add(createStatsPanel(), BorderLayout.NORTH);

            JPanel joinAndFilterPanel = new JPanel();
            joinAndFilterPanel.setLayout(new BoxLayout(joinAndFilterPanel, BoxLayout.Y_AXIS));

            JPanel joinPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
            joinPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField tidField = UITheme.createTextField("Tournament ID (To Join)");
            tidField.setColumns(8);
            joinPanel.add(tidField);

            JButton joinBtn = UITheme.createPrimaryButton("Join Tournament");
            joinPanel.add(joinBtn);

            joinAndFilterPanel.add(joinPanel);

            JPanel filterPanel = createFilterPanel();
            joinAndFilterPanel.add(filterPanel);

            userControlPanel.add(joinAndFilterPanel, BorderLayout.CENTER);

            topPanel.add(userControlPanel, BorderLayout.CENTER);
            add(topPanel, BorderLayout.NORTH);

            tableModel = new DefaultTableModel(
                    new String[] { "ID", "Name", "Game", "Type", "Status", "Min Skill", "Participants" },
                    0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            table = new JTable(tableModel);
            table.getTableHeader().setReorderingAllowed(false);
            UITheme.centerTableText(table);
            UITheme.setColumnWidths(table, new int[] { 1, 4, 3, 1, 2, 2, 1 });

            JPanel tableContainer = new JPanel(new BorderLayout());
            tableContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);

            add(tableContainer, BorderLayout.CENTER);

            joinBtn.addActionListener(e -> {
                try {
                    int tId = Integer.parseInt(tidField.getText());
                    int pId = currentUser.getId();

                    Tournament t = dao.getAllTournaments().stream().filter(x -> x.getId() == tId).findFirst()
                            .orElse(null);
                    com.tournament.dao.PlayerDAO pDao = new com.tournament.dao.PlayerDAO();
                    com.tournament.model.Player p = pDao.getAllPlayers().stream().filter(x -> x.getId() == pId)
                            .findFirst().orElse(null);

                    if (t != null && p != null) {
                        if (RankManager.meetsRequirement(p.getGame(), p.getSkillLevel(), t.getMinSkillLevel())) {
                            JOptionPane.showMessageDialog(this, "Successfully joined tournament " + t.getName() + "!");
                        } else {
                            JOptionPane.showMessageDialog(this,
                                    "Failed to join: Player rank (" + p.getSkillLevel()
                                            + ") is below minimum requirement (" + t.getMinSkillLevel() + ").",
                                    "Rank Requirement Not Met", JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Invalid Tournament ID or you are not a registered player.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid Tournament ID.");
                }
            });
        }

        loadData();
    } // Closes constructor

    public TournamentPanel(MainFrame mainFrame) {
        this(mainFrame, new com.tournament.model.User(-1, "admin", "pass", "ADMIN"));
    }

    private void loadData() {
        if (tableModel == null)
            return;
        tableModel.setRowCount(0);
        String statusFilter = statusFilterBox != null ? (String) statusFilterBox.getSelectedItem() : "All";
        String gameFilter = gameFilterBox != null ? (String) gameFilterBox.getSelectedItem() : "All";
        String typeFilter = typeFilterBox != null ? (String) typeFilterBox.getSelectedItem() : "All";
        String minSkillFilter = minSkillFilterBox != null ? (String) minSkillFilterBox.getSelectedItem() : "All";

        List<Tournament> tournaments = dao.getAllTournaments();
        for (Tournament t : tournaments) {
            boolean statusMatch = "All".equals(statusFilter) || statusFilter == null
                    || t.getStatus().equals(statusFilter);
            boolean gameMatch = "All".equals(gameFilter) || gameFilter == null || t.getGame().equals(gameFilter);
            boolean typeMatch = "All".equals(typeFilter) || typeFilter == null || t.getType().equals(typeFilter);
            boolean skillMatch = "All".equals(minSkillFilter) || minSkillFilter == null
                    || t.getMinSkillLevel().equals(minSkillFilter);

            if (statusMatch && gameMatch && typeMatch && skillMatch) {
                int pCount = dao.getParticipantCount(t.getId());
                tableModel.addRow(new Object[] { t.getId(), t.getName(), t.getGame(), t.getType(), t.getStatus(),
                        t.getMinSkillLevel(), pCount });
            }
        }
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        statusFilterBox = new JComboBox<>(new String[] { "All", "Upcoming", "Ongoing", "Completed" });
        UITheme.setComboBoxPlaceholder(statusFilterBox, "Status");
        statusFilterBox.addActionListener(e -> loadData());
        filterPanel.add(statusFilterBox);

        gameFilterBox = new JComboBox<>();
        gameFilterBox.addItem("All");
        for (String g : RankManager.getGames())
            gameFilterBox.addItem(g);
        UITheme.setComboBoxPlaceholder(gameFilterBox, "Game");
        gameFilterBox.addActionListener(e -> {
            updateMinSkillFilter();
            loadData();
        });
        filterPanel.add(gameFilterBox);

        typeFilterBox = new JComboBox<>(new String[] { "All", "Solo", "Team" });
        UITheme.setComboBoxPlaceholder(typeFilterBox, "Type");
        typeFilterBox.addActionListener(e -> loadData());
        filterPanel.add(typeFilterBox);

        minSkillFilterBox = new JComboBox<>(new String[] { "All" });
        UITheme.setComboBoxPlaceholder(minSkillFilterBox, "More");
        minSkillFilterBox.addActionListener(e -> loadData());
        filterPanel.add(minSkillFilterBox);

        return filterPanel;
    }

    private void updateMinSkillFilter() {
        if (minSkillFilterBox == null)
            return;
        String selectedGame = (String) gameFilterBox.getSelectedItem();
        minSkillFilterBox.removeAllItems();
        minSkillFilterBox.addItem("All");
        if (!"All".equals(selectedGame) && selectedGame != null) {
            for (String rank : RankManager.getBasicRanks(selectedGame)) {
                minSkillFilterBox.addItem(rank);
            }
        }
    }

    private void loadParticipants(int row, DefaultTableModel participantTableModel) {
        participantTableModel.setRowCount(0);
        int tournamentId = Integer.parseInt(table.getValueAt(row, 0).toString());
        String type = table.getValueAt(row, 3).toString();

        if ("Solo".equalsIgnoreCase(type.trim())) {
            List<Player> players = dao.getPlayerParticipants(tournamentId);
            for (Player p : players) {
                String displayName = p.getName() + (p.isBanned() ? " (BANNED)" : "");
                participantTableModel
                        .addRow(new Object[] { p.getId(), displayName, p.getGame(), p.getSkillLevel(), p.getPoints() });
            }
        } else {
            List<Team> teams = dao.getTeamParticipants(tournamentId);
            for (Team t : teams) {
                String displayName = t.getName() + (t.isBanned() ? " (BANNED)" : "");
                participantTableModel
                        .addRow(new Object[] { t.getId(), displayName, t.getGame(), t.getWins(), t.getPoints() });
            }
        }
    }

    private JPanel createStatsPanel() {
        List<Tournament> all = dao.getAllTournaments();
        int total = all.size();
        int upcoming = (int) all.stream().filter(t -> "Upcoming".equals(t.getStatus())).count();
        int ongoing = (int) all.stream().filter(t -> "Ongoing".equals(t.getStatus())).count();
        int completed = (int) all.stream().filter(t -> "Completed".equals(t.getStatus())).count();

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        statsPanel.setOpaque(false);

        statsPanel.add(createStatCard("T", String.valueOf(total), "Total Tournaments", UITheme.STAT_BLUE));
        statsPanel.add(createStatCard("U", String.valueOf(upcoming), "Upcoming", UITheme.STAT_ORANGE));
        statsPanel.add(createStatCard("O", String.valueOf(ongoing), "Ongoing", UITheme.STAT_GREEN));
        statsPanel.add(createStatCard("C", String.valueOf(completed), "Completed", UITheme.STAT_PURPLE));

        return statsPanel;
    }

    private JPanel createStatCard(String iconLetter, String value, String label, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Glossy gradient for cards
                Color lighterBg = new Color(
                        Math.min(255, UITheme.bgPanel.getRed() + 15),
                        Math.min(255, UITheme.bgPanel.getGreen() + 15),
                        Math.min(255, UITheme.bgPanel.getBlue() + 15));
                GradientPaint cardGradient = new GradientPaint(0, 0, lighterBg, 0, getHeight(), UITheme.bgDark);
                g2.setPaint(cardGradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // Outer highlight border
                g2.setColor(new Color(255, 255, 255, 10));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                // Accent strip
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 12));

        // Painted circle icon
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 50));
                g2.fillOval(2, 2, 28, 28);
                g2.setColor(accentColor);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (32 - fm.stringWidth(iconLetter)) / 2;
                int ty = (32 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(iconLetter, tx, ty);
                g2.dispose();
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(34, 34));
        iconPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        card.add(iconPanel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(UITheme.textLight);
        textPanel.add(valueLabel);

        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelText.setForeground(UITheme.textMuted);
        textPanel.add(labelText);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    // Custom renderer that draws status as colored pill badges
    private class StatusPillRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel pill = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (value == null)
                        return;
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    String status = value.toString();
                    Color pillColor;
                    switch (status) {
                        case "Upcoming":
                            pillColor = new Color(59, 130, 246);
                            break;
                        case "Ongoing":
                            pillColor = new Color(34, 197, 94);
                            break;
                        case "Completed":
                            pillColor = new Color(249, 115, 22);
                            break;
                        default:
                            pillColor = UITheme.bdColor;
                            break;
                    }

                    // Draw pill background
                    FontMetrics fm = g2.getFontMetrics(new Font("Segoe UI", Font.BOLD, 11));
                    int textWidth = fm.stringWidth(status);
                    int pillW = textWidth + 16;
                    int pillH = 22;
                    int x = (getWidth() - pillW) / 2;
                    int y = (getHeight() - pillH) / 2;

                    g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 40));
                    g2.fillRoundRect(x, y, pillW, pillH, 12, 12);
                    g2.setColor(pillColor);
                    g2.drawRoundRect(x, y, pillW, pillH, 12, 12);

                    // Draw text
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g2.setColor(pillColor);
                    int textX = x + (pillW - textWidth) / 2;
                    int textY = y + (pillH - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(status, textX, textY);

                    g2.dispose();
                }
            };
            pill.setOpaque(true);
            pill.setBackground(isSelected ? table.getSelectionBackground() : UITheme.bgPanel);
            return pill;
        }
    }
}
