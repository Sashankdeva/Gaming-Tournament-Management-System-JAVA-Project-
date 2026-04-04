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
import com.tournament.dao.PlayerDAO;

public class TournamentPanel extends JPanel {
    private TournamentDAO dao = new TournamentDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JComboBox<String> statusFilterBox;
    private JComboBox<String> gameFilterBox;
    private JComboBox<String> typeFilterBox;
    // minSkillFilterBox removed per requirement
    private DefaultTableModel pointsTableModel;
    private JPanel statsContainer; // holds the stats cards, rebuilt on refresh
    private javax.swing.Timer refreshTimer;

    private com.tournament.model.User currentUser;

    public TournamentPanel(MainFrame mainFrame, com.tournament.model.User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        if ("ADMIN".equals(currentUser.getRole())) {
            JTabbedPane tabbedPane = new JTabbedPane();

            // --- Manage Tab ---
            JPanel managePanel = new JPanel(new BorderLayout());

            // Top form: row 1 = create fields, row 2 = action buttons
            JPanel topFormContainer = new JPanel();
            topFormContainer.setLayout(new BoxLayout(topFormContainer, BoxLayout.Y_AXIS));
            topFormContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

            JPanel createRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

            JTextField nameField = UITheme.createTextField("Tournament Name");
            nameField.setColumns(10);
            createRow.add(nameField);

            JComboBox<String> gameBox = new JComboBox<>();
            gameBox.addItem("Select Game");
            for (String g : RankManager.getGames())
                gameBox.addItem(g);
            UITheme.setComboBoxPlaceholder(gameBox, "Game");
            createRow.add(gameBox);

            JComboBox<String> typeBox = new JComboBox<>();
            typeBox.addItem("Select Type");
            UITheme.setComboBoxPlaceholder(typeBox, "Type");
            createRow.add(typeBox);

            JComboBox<String> minSkillBox = new JComboBox<>();
            minSkillBox.addItem("Select Rank");
            for (String r : RankManager.getBasicRanks((String) gameBox.getSelectedItem()))
                minSkillBox.addItem(r);
            UITheme.setComboBoxPlaceholder(minSkillBox, "Min Skill");
            createRow.add(minSkillBox);

            JButton addBtn = UITheme.createPrimaryButton("Create Tournament");
            createRow.add(addBtn);

            topFormContainer.add(createRow);

            Runnable updateTypeBox = () -> {
                String selectedGame = (String) gameBox.getSelectedItem();
                String currentType = (String) typeBox.getSelectedItem();
                typeBox.removeAllItems();
                typeBox.addItem("Select Type");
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
                minSkillBox.addItem("Select Rank");
                for (String rank : RankManager.getBasicRanks((String) gameBox.getSelectedItem())) {
                    minSkillBox.addItem(rank);
                }
                updateTypeBox.run();
            });

            JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

            JButton deleteTournamentBtn = UITheme.createButton("Delete Tournament", UITheme.errorColor,
                    new Color(200, 50, 50));
            actionRow.add(deleteTournamentBtn);

            topFormContainer.add(actionRow);

            managePanel.add(topFormContainer, BorderLayout.NORTH);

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
            table.setRowHeight(40);
            table.setIntercellSpacing(new Dimension(1, 6));

            // Status pill badge renderer
            table.getColumnModel().getColumn(4).setCellRenderer(new StatusPillRenderer());

            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
            splitPane.setTopComponent(new JScrollPane(table));
            
            // Track if user has manually moved the divider — if so, don't auto-reset it
            splitPane.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, evt -> {
                if (splitPane.getUI() instanceof javax.swing.plaf.basic.BasicSplitPaneUI) {
                    java.awt.Component dividerComp = ((javax.swing.plaf.basic.BasicSplitPaneUI) splitPane.getUI()).getDivider();
                    if (dividerComp != null) {
                        boolean alreadyAdded = java.util.Arrays.stream(dividerComp.getMouseListeners())
                                .anyMatch(ml -> ml.getClass().getSimpleName().equals("DividerDragListener"));
                        if (!alreadyAdded) {
                            dividerComp.addMouseListener(new java.awt.event.MouseAdapter() {
                                @Override
                                public void mouseReleased(java.awt.event.MouseEvent e) {
                                    splitPane.putClientProperty("dividerManuallySet", Boolean.TRUE);
                                }

                                @Override
                                public String toString() { return "DividerDragListener"; }
                            });
                        }
                    }
                }
            });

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
            UITheme.setColumnWidths(participantTable, new int[] { 1, 4, 3, 2, 2 });
            participantTable.setRowHeight(40);
            participantTable.setIntercellSpacing(new Dimension(1, 6));
            bottomPanel.add(new JScrollPane(participantTable), BorderLayout.CENTER);

            JPanel participantControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            participantControlPanel
                    .setBorder(BorderFactory.createTitledBorder("Manage Participants for Selected Tournament"));
            JTextField pIdField = UITheme.createTextField("Participant ID");
            pIdField.setColumns(8);
            participantControlPanel.add(pIdField);

            JButton addParticipantBtn = UITheme.createPrimaryButton("Add Participant");
            participantControlPanel.add(addParticipantBtn);

            JButton removeParticipantBtn = UITheme.createButton("Remove", UITheme.errorColor, new Color(200, 50, 50));
            participantControlPanel.add(removeParticipantBtn);

            removeParticipantBtn.addActionListener(e -> {
                int selRow = participantTable.getSelectedRow();
                int tRow = table.getSelectedRow();
                if (selRow < 0 || tRow < 0) {
                    JOptionPane.showMessageDialog(this, "Select a tournament and then a participant to remove.");
                    return;
                }
                int tournamentId = Integer.parseInt(table.getValueAt(tRow, 0).toString());
                int participantId = Integer.parseInt(participantTable.getValueAt(selRow, 0).toString());
                dao.removeParticipant(tournamentId, participantId);
                loadParticipants(tRow, participantTableModel);
            });

            bottomPanel.add(participantControlPanel, BorderLayout.NORTH);
            splitPane.setBottomComponent(bottomPanel);
            splitPane.setResizeWeight(0.0);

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
                    String tournamentType = table.getValueAt(row, 3).toString();

                    // --- Duplicate check ---
                    if (dao.isParticipantInTournament(tournamentId, participantId)) {
                        String entity = "Solo".equalsIgnoreCase(tournamentType) ? "Player" : "Team";
                        JOptionPane.showMessageDialog(this,
                                entity + " is already added to this tournament.",
                                "Duplicate Entry", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    // --- Ban check ---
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

                        // --- Player multi-team constraint ---
                        String conflictTeam = dao.getConflictingTeamName(tournamentId, participantId);
                        if (conflictTeam != null) {
                            JOptionPane.showMessageDialog(this,
                                    "Cannot add this team: one or more of its players is already\n"
                                            + "registered in this tournament via team '" + conflictTeam + "'.\n"
                                            + "A player cannot participate in multiple teams per tournament.",
                                    "Player Conflict", JOptionPane.ERROR_MESSAGE);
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
                String name = nameField.getText().trim();
                String game = (String) gameBox.getSelectedItem();
                String type = (String) typeBox.getSelectedItem();
                String minSkillLevel = (String) minSkillBox.getSelectedItem();
                boolean validGame = game != null && !game.equals("Select Game");
                boolean validType = type != null && !type.equals("Select Type");
                boolean validSkill = minSkillLevel != null && !minSkillLevel.equals("Select Rank");
                if (!name.isEmpty() && validGame && validType && validSkill) {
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
                    // Clear preview table immediately
                    participantTableModel.setRowCount(0);
                    participantControlPanel
                            .setBorder(BorderFactory.createTitledBorder("Manage Participants for Selected Tournament"));
                    loadData();
                }
            });

            tabbedPane.addTab("Manage", managePanel);

            // --- Browse Tab ---
            JPanel browsePanel = new JPanel(new BorderLayout());

            JPanel browseTopWrapper = new JPanel();
            browseTopWrapper.setLayout(new BoxLayout(browseTopWrapper, BoxLayout.Y_AXIS));
            statsContainer = new JPanel(new BorderLayout());
            statsContainer.setOpaque(false);
            statsContainer.add(createStatsPanel(), BorderLayout.CENTER);
            browseTopWrapper.add(statsContainer);
            JPanel browseTopPanel = createFilterPanel();
            browseTopWrapper.add(browseTopPanel);
            browsePanel.add(browseTopWrapper, BorderLayout.NORTH);

            JTable browseTable = new JTable(tableModel);
            UITheme.centerTableText(browseTable);
            UITheme.setColumnWidths(browseTable, new int[] { 1, 4, 3, 1, 2, 2, 1 });
            browseTable.setRowHeight(40);
            browseTable.setIntercellSpacing(new Dimension(1, 6));
            browseTable.getColumnModel().getColumn(4).setCellRenderer(new StatusPillRenderer());
            browsePanel.add(new JScrollPane(browseTable), BorderLayout.CENTER);

            tabbedPane.addTab("Browse", browsePanel);

            // --- Points Table Tab ---
            tabbedPane.addTab("Points Table", createPointsTablePanel());

            add(tabbedPane, BorderLayout.CENTER);
            tabbedPane.setSelectedIndex(1); // Default to Browse tab

        } else {
            // Filter and Join functionality for USERS — shown as a tabbed pane
            JTabbedPane userTabs = new JTabbedPane();

            // --- Browse/Join panel ---
            JPanel browseJoinPanel = new JPanel(new BorderLayout());

            JPanel userControlPanel = new JPanel(new BorderLayout());
            statsContainer = new JPanel(new BorderLayout());
            statsContainer.setOpaque(false);
            statsContainer.add(createStatsPanel(), BorderLayout.CENTER);
            userControlPanel.add(statsContainer, BorderLayout.NORTH);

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
            joinAndFilterPanel.add(createFilterPanel());

            userControlPanel.add(joinAndFilterPanel, BorderLayout.CENTER);
            browseJoinPanel.add(userControlPanel, BorderLayout.NORTH);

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
            table.setRowHeight(40);
            table.setIntercellSpacing(new Dimension(1, 6));

            JPanel tableContainer = new JPanel(new BorderLayout());
            tableContainer.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
            tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
            browseJoinPanel.add(tableContainer, BorderLayout.CENTER);

            userTabs.addTab("Browse & Join", browseJoinPanel);
            userTabs.addTab("Points Table", createPointsTablePanel());
            add(userTabs, BorderLayout.CENTER);

            joinBtn.addActionListener(e -> {
                try {
                    int tId = Integer.parseInt(tidField.getText());

                    Tournament t = dao.getAllTournaments().stream().filter(x -> x.getId() == tId).findFirst()
                            .orElse(null);
                    if (t == null) {
                        JOptionPane.showMessageDialog(this, "Invalid Tournament ID.");
                        return;
                    }

                    PlayerDAO pDao = new PlayerDAO();
                    // Find player profile in the tournament's game
                    Player p = pDao.getPlayersByUserId(currentUser.getId()).stream()
                            .filter(x -> x.getGame().equals(t.getGame())).findFirst().orElse(null);

                    if (p == null) {
                        JOptionPane.showMessageDialog(this,
                                "You are not registered as a player for " + t.getGame() + ".",
                                "Not Registered", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (p.isBanned()) {
                        JOptionPane.showMessageDialog(this,
                                "You are banned from " + t.getGame() + " and cannot join tournaments.",
                                "Banned", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (!"Solo".equalsIgnoreCase(t.getType())) {
                        JOptionPane.showMessageDialog(this,
                                "This is a Team tournament. Your team must be added by an admin.",
                                "Team Tournament", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    if (!RankManager.meetsRequirement(p.getGame(), p.getSkillLevel(), t.getMinSkillLevel())) {
                        JOptionPane.showMessageDialog(this,
                                "Your rank (" + p.getSkillLevel() + ") is below the minimum requirement ("
                                        + t.getMinSkillLevel() + ").",
                                "Rank Requirement Not Met", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Check if already enrolled
                    java.util.List<Integer> enrolled = dao.getParticipants(tId);
                    if (enrolled.contains(p.getId())) {
                        JOptionPane.showMessageDialog(this, "You are already enrolled in this tournament.");
                        return;
                    }

                    dao.addParticipant(tId, p.getId());
                    tidField.setText("");
                    loadData();
                    JOptionPane.showMessageDialog(this, "Successfully joined tournament " + t.getName() + "!");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid Tournament ID.");
                }
            });
        }

        loadData();

        // Auto-refresh every 5 seconds for real-time updates
        refreshTimer = new javax.swing.Timer(5000, e -> {
            loadData();
            refreshStats();
        });
        refreshTimer.setRepeats(true);
        refreshTimer.start();
    } // Closes constructor

    public TournamentPanel(MainFrame mainFrame) {
        this(mainFrame, new com.tournament.model.User(-1, "admin", "pass", "ADMIN"));
    }

    private void loadData() {
        if (tableModel == null)
            return;
        int selectedRow = table != null ? table.getSelectedRow() : -1;
        tableModel.setRowCount(0);
        String statusFilter = statusFilterBox != null ? (String) statusFilterBox.getSelectedItem() : "All";
        String gameFilter = gameFilterBox != null ? (String) gameFilterBox.getSelectedItem() : "All";
        String typeFilter = typeFilterBox != null ? (String) typeFilterBox.getSelectedItem() : "All";

        List<Tournament> tournaments = dao.getAllTournaments();
        for (Tournament t : tournaments) {
            boolean statusMatch = "All".equals(statusFilter) || statusFilter == null
                    || t.getStatus().equals(statusFilter);
            boolean gameMatch = "All".equals(gameFilter) || gameFilter == null || t.getGame().equals(gameFilter);
            boolean typeMatch = "All".equals(typeFilter) || typeFilter == null || t.getType().equals(typeFilter);

            if (statusMatch && gameMatch && typeMatch) {
                int pCount = dao.getParticipantCount(t.getId());
                tableModel.addRow(new Object[] { t.getId(), t.getName(), t.getGame(), t.getType(), t.getStatus(),
                        t.getMinSkillLevel(), pCount });
            }
        }
        // Restore selection if possible
        if (selectedRow >= 0 && selectedRow < tableModel.getRowCount()) {
            table.setRowSelectionInterval(selectedRow, selectedRow);
        }

        // --- Dynamic scaling for JSplitPane ---
        if (table != null && table.getParent() != null && table.getParent().getParent() instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) table.getParent().getParent();
            Container parent = scrollPane.getParent();
            while (parent != null) {
                if (parent instanceof JSplitPane) {
                    JSplitPane split = (JSplitPane) parent;
                    
                    // Check if user has manually set the divider — respect their choice
                    Object manualFlag = split.getClientProperty("dividerManuallySet");
                    if (Boolean.TRUE.equals(manualFlag)) {
                        break; // User moved it — don't touch it
                    }
                    
                    int rowCount = tableModel.getRowCount();
                    int rowHeight = table.getRowHeight();
                    int headerHeight = table.getTableHeader().getPreferredSize().height;

                    // Base size + padding for empty space/borders
                    int calculatedHeight = headerHeight + (rowCount * rowHeight) + 40;

                    // Min 200px, Max 450px so it doesn't take over the whole screen
                    calculatedHeight = Math.max(200, Math.min(450, calculatedHeight));

                    int finalHeight = calculatedHeight;
                    SwingUtilities.invokeLater(() -> split.setDividerLocation(finalHeight));
                    break;
                }
                parent = parent.getParent();
            }
        }
    }

    /** Rebuilds the stats cards in-place so counts update in real time */
    private void refreshStats() {
        if (statsContainer == null)
            return;
        statsContainer.removeAll();
        statsContainer.add(createStatsPanel(), java.awt.BorderLayout.CENTER);
        statsContainer.revalidate();
        statsContainer.repaint();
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
        gameFilterBox.addActionListener(e -> loadData());
        filterPanel.add(gameFilterBox);

        typeFilterBox = new JComboBox<>(new String[] { "All", "Solo", "Team" });
        UITheme.setComboBoxPlaceholder(typeFilterBox, "Type");
        typeFilterBox.addActionListener(e -> loadData());
        filterPanel.add(typeFilterBox);
        // NOTE: "More Filter" (minSkill) has been removed per requirement

        return filterPanel;
    }

    private void loadParticipants(int row, DefaultTableModel participantTableModel) {
        participantTableModel.setRowCount(0);
        int tournamentId = Integer.parseInt(table.getValueAt(row, 0).toString());
        String type = table.getValueAt(row, 3).toString();
        String tournamentGame = table.getValueAt(row, 2).toString(); // Use tournament's game

        if ("Solo".equalsIgnoreCase(type.trim())) {
            List<Player> players = dao.getPlayerParticipants(tournamentId);
            for (Player p : players) {
                String displayName = p.getName() + (p.isBanned() ? " (BANNED)" : "");
                participantTableModel
                        .addRow(new Object[] { p.getId(), displayName, tournamentGame, p.getSkillLevel(),
                                p.getPoints() });
            }
        } else {
            List<Team> teams = dao.getTeamParticipants(tournamentId);
            for (Team t : teams) {
                String displayName = t.getName() + (t.isBanned() ? " (BANNED)" : "");
                participantTableModel
                        .addRow(new Object[] { t.getId(), displayName, tournamentGame, t.getWins(), t.getPoints() });
            }
        }
    }

    /** Builds the Points Table tab — strictly scoped to one selected tournament */
    private JPanel createPointsTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // Top bar: tournament selector
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        // Removed redundant JLabel ("Tournament:") because ComboBox placeholder handles
        // it

        JComboBox<String> tournamentFilter = new JComboBox<>();
        List<Tournament> allTournaments = dao.getAllTournaments();
        // Sentinel — shown first, produces blank table
        tournamentFilter.addItem("Select Tournament");
        if (!allTournaments.isEmpty()) {
            for (Tournament t : allTournaments) {
                tournamentFilter.addItem(t.getId() + " - " + t.getName() + " (" + t.getGame() + ")");
            }
        }
        // Apply themed styling (removes the Metal border box); sentinel handles
        // empty-state logic
        UITheme.setComboBoxPlaceholder(tournamentFilter, "Tournament");
        topBar.add(tournamentFilter);

        // Info label showing which tournament is selected
        JLabel infoLabel = new JLabel("Select a tournament to view its points table.");
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        infoLabel.setForeground(new Color(130, 130, 150));
        topBar.add(infoLabel);

        panel.add(topBar, BorderLayout.NORTH);

        pointsTableModel = new DefaultTableModel(
                new String[] { "Rank", "Name", "Game", "Type", "Points" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable pointsTable = new JTable(pointsTableModel);
        UITheme.centerTableText(pointsTable);
        
        // Custom Swing pure renderer for the Rank column to draw the Qualified badge
        pointsTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel panel = new JPanel(new GridBagLayout());
                panel.setOpaque(true);
                panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());

                if (value != null) {
                    String valStr = value.toString();
                    boolean isQualified = valStr.contains(" (Qualified)");
                    String rankText = valStr.replace(" (Qualified)", "");

                    JLabel rankLabel = new JLabel(rankText);
                    rankLabel.setFont(UITheme.mainFont);
                    rankLabel.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                    
                    GridBagConstraints gbc = new GridBagConstraints();
                    gbc.insets = new Insets(0, 0, 0, 5); // 5px right padding
                    panel.add(rankLabel, gbc);

                    if (isQualified) {
                        JLabel qBadge = new JLabel("QUALIFIED") {
                            @Override
                            protected void paintComponent(Graphics g) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(new Color(16, 185, 129, 40));
                                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                                g2.setColor(new Color(16, 185, 129));
                                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                                g2.dispose();
                                super.paintComponent(g);
                            }
                        };
                        qBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
                        qBadge.setForeground(new Color(16, 185, 129));
                        qBadge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8)); // internal padding within the pill
                        
                        gbc.insets = new Insets(0, 0, 0, 0);
                        panel.add(qBadge, gbc);
                    }
                }
                return panel;
            }
        });
        
        UITheme.setColumnWidths(pointsTable, new int[] { 1, 4, 3, 1, 2 });
        panel.add(new JScrollPane(pointsTable), BorderLayout.CENTER);

        Runnable refreshPoints = () -> {
            pointsTableModel.setRowCount(0);
            String sel = (String) tournamentFilter.getSelectedItem();
            // Sentinel or nothing selected — show blank state
            if (sel == null || sel.equals("Select Tournament")) {
                infoLabel.setText("Select a tournament to view its points table.");
                return;
            }
            int tid;
            try {
                tid = Integer.parseInt(sel.split(" - ")[0].trim());
            } catch (NumberFormatException ex) {
                return;
            }

            Tournament selected = dao.getAllTournaments().stream()
                    .filter(t -> t.getId() == tid).findFirst().orElse(null);
            if (selected == null)
                return;

            // Calculate tournament-scoped points (does NOT overwrite global points)
            java.util.Map<Integer, Integer> tournamentPoints = dao.calculatePointsForTournament(tid);

            infoLabel.setText(selected.getGame() + "  |  " + selected.getType());

            // Build rows with tournament-scoped points
            java.util.List<Object[]> rows = new java.util.ArrayList<>();
            if ("Solo".equalsIgnoreCase(selected.getType())) {
                for (Player p : dao.getPlayerParticipants(tid)) {
                    int pts = tournamentPoints.getOrDefault(p.getId(), 0);
                    rows.add(new Object[] { p.getName(), selected.getGame(), "Solo", pts });
                }
            } else {
                for (Team tm : dao.getTeamParticipants(tid)) {
                    int pts = tournamentPoints.getOrDefault(tm.getId(), 0);
                    rows.add(new Object[] { tm.getName(), selected.getGame(), "Team", pts });
                }
            }

            // Sort by points descending
            rows.sort((a, b) -> (int) b[3] - (int) a[3]);

            int rank = 1;
            boolean isTeam = !"Solo".equalsIgnoreCase(selected.getType());
            for (Object[] row : rows) {
                String rankStr = "#" + rank;
                
                // Indicate qualification for top 4 Teams
                if (isTeam && rank <= 4) {
                    rankStr += " (Qualified)";
                }
                
                pointsTableModel.addRow(new Object[] { rankStr, row[0], row[1], row[2], row[3] });
                rank++;
            }
        };

        tournamentFilter.addActionListener(e -> refreshPoints.run());
        // Default to sentinel — table starts blank
        tournamentFilter.setSelectedIndex(0);
        return panel;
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

                // Flat solid card background
                g2.setColor(UITheme.bgPanel);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // Subtle border
                g2.setColor(UITheme.bdColor);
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
                            pillColor = UITheme.STAT_ORANGE;
                            break;
                        case "Ongoing":
                            pillColor = UITheme.STAT_GREEN;
                            break;
                        case "Completed":
                            pillColor = UITheme.STAT_PURPLE;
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
