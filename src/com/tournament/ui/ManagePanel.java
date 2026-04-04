package com.tournament.ui;

import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.model.Player;
import com.tournament.model.Team;
import com.tournament.util.RankManager;
import com.tournament.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ManagePanel extends JPanel {
    private PlayerDAO playerDAO = new PlayerDAO();
    private TeamDAO teamDAO = new TeamDAO();

    private DefaultTableModel playersTableModel;
    private DefaultTableModel teamsTableModel;
    private DefaultTableModel teamPlayersTableModel;

    private JTable playersTable;
    private JTable teamsTable;
    private JTable teamPlayersTable;

    private JComboBox<String> gameBox;
    private JComboBox<String> viewTypeBox;

    private JPanel dynamicFormPanel;
    private JPanel centerPanel;

    private JTextField pNameField;
    private JTextField tNameField;
    private JTextField tpIdField;

    private MainFrame mainFrame;

    public ManagePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        // Header Title
        JLabel headerLabel = new JLabel("Participant Management");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        topContainer.add(headerLabel, BorderLayout.NORTH);

        // Control panel for switching views and selecting game
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));

        gameBox = new JComboBox<>();
        gameBox.addItem("All Games");
        for (String g : RankManager.getGames())
            gameBox.addItem(g);
        UITheme.setComboBoxPlaceholder(gameBox, "Game");
        controlPanel.add(gameBox);

        viewTypeBox = new JComboBox<>(new String[] { "Players", "Teams" });
        UITheme.setComboBoxPlaceholder(viewTypeBox, "View");
        controlPanel.add(viewTypeBox);

        JButton banBtn = UITheme.createButton("Ban", UITheme.errorColor, new Color(200, 50, 50));
        banBtn.addActionListener(e -> setBanStatus(true));
        controlPanel.add(banBtn);

        JButton unbanBtn = UITheme.createButton("Unban", UITheme.successColor, new Color(14, 160, 110));
        unbanBtn.addActionListener(e -> setBanStatus(false));
        controlPanel.add(unbanBtn);

        JButton updatePointsBtn = UITheme.createButton("Update Points", UITheme.primaryColor, UITheme.primaryHover);
        updatePointsBtn.addActionListener(e -> updatePoints());
        controlPanel.add(updatePointsBtn);

        JButton deleteBtn = UITheme.createButton("Delete", UITheme.errorColor, new Color(200, 50, 50));
        deleteBtn.addActionListener(e -> deleteSelected());
        controlPanel.add(deleteBtn);

        // Search field
        JTextField searchField = UITheme.createTextField("Search...");
        searchField.setPreferredSize(new Dimension(160, 38));
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String query = searchField.getText().toLowerCase();
                filterTable(query);
            }
        });
        controlPanel.add(searchField);

        topContainer.add(controlPanel, BorderLayout.CENTER);

        // Forms for adding
        dynamicFormPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        dynamicFormPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, UITheme.bdColor),
                BorderFactory.createEmptyBorder(10, 5, 10, 5)));
        topContainer.add(dynamicFormPanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);

        // Setup Tables
        playersTableModel = new DefaultTableModel(new String[] { "User ID", "Name", "Game", "Points" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playersTable = new JTable(playersTableModel);
        playersTable.getTableHeader().setReorderingAllowed(false);

        teamsTableModel = new DefaultTableModel(new String[] { "ID", "Team Name", "Game", "Wins", "Points" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teamsTable = new JTable(teamsTableModel);
        teamsTable.getTableHeader().setReorderingAllowed(false);

        teamPlayersTableModel = new DefaultTableModel(
                new String[] { "User ID", "Name", "Game", "Points" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teamPlayersTable = new JTable(teamPlayersTableModel);
        teamPlayersTable.getTableHeader().setReorderingAllowed(false);

        // Apply Custom Banned Renderer
        TableCellRenderer bannedRenderer = new BannedCellRenderer();
        playersTable.setDefaultRenderer(Object.class, bannedRenderer);
        teamsTable.setDefaultRenderer(Object.class, bannedRenderer);
        teamPlayersTable.setDefaultRenderer(Object.class, bannedRenderer);

        // Set row height and spacing to prevent text clipping
        playersTable.setRowHeight(40);
        playersTable.setIntercellSpacing(new Dimension(1, 6));
        teamsTable.setRowHeight(40);
        teamsTable.setIntercellSpacing(new Dimension(1, 6));
        teamPlayersTable.setRowHeight(40);
        teamPlayersTable.setIntercellSpacing(new Dimension(1, 6));

        // Center table headers
        if (playersTable.getTableHeader().getDefaultRenderer() instanceof JLabel) {
            ((JLabel) playersTable.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        }
        if (teamsTable.getTableHeader().getDefaultRenderer() instanceof JLabel) {
            ((JLabel) teamsTable.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        }
        if (teamPlayersTable.getTableHeader().getDefaultRenderer() instanceof JLabel) {
            ((JLabel) teamPlayersTable.getTableHeader().getDefaultRenderer())
                    .setHorizontalAlignment(SwingConstants.CENTER);
        }

        // Set proportional column widths
        // playersTable: ID, Name, Game, Points
        UITheme.setColumnWidths(playersTable, new int[] { 1, 4, 3, 2 });
        // teamsTable: ID, Team Name, Game, Wins, Points
        UITheme.setColumnWidths(teamsTable, new int[] { 1, 4, 3, 2, 2 });
        // teamPlayersTable: Player ID, Name, Game, Points
        UITheme.setColumnWidths(teamPlayersTable, new int[] { 1, 4, 3, 2 });

        centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        add(centerPanel, BorderLayout.CENTER);

        // Event Listeners
        gameBox.addActionListener(e -> {
            updateFormVisibility();
            loadData();
        });

        viewTypeBox.addActionListener(e -> {
            updateFormVisibility();
            loadData();
        });

        // Table listeners for navigation and expanding
        playersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = playersTable.getSelectedRow();
                    if (row >= 0) {
                        String name = playersTable.getValueAt(row, 1).toString();
                        String game = playersTable.getValueAt(row, 2).toString();
                        mainFrame.redirectToPlayerLeaderboard(name, game);
                    }
                }
            }
        });

        teamsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = teamsTable.getSelectedRow();
                if (row >= 0) {
                    int teamId = Integer.parseInt(teamsTable.getValueAt(row, 0).toString());
                    loadTeamPlayers(teamId);
                }
            }
        });

        teamPlayersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = teamPlayersTable.getSelectedRow();
                    if (row >= 0) {
                        String name = teamPlayersTable.getValueAt(row, 1).toString();
                        String game = teamPlayersTable.getValueAt(row, 2).toString();
                        mainFrame.redirectToPlayerLeaderboard(name, game);
                    }
                }
            }
        });

        // Initialize view
        updateFormVisibility();
        loadData();
    }

    private void updateFormVisibility() {
        dynamicFormPanel.removeAll();
        centerPanel.removeAll();

        String view = (String) viewTypeBox.getSelectedItem();

        if ("Players".equals(view)) {
            pNameField = new JTextField(10);
            pNameField.setBorder(BorderFactory.createTitledBorder("Username"));
            dynamicFormPanel.add(pNameField);

            JButton addPlayerBtn = UITheme.createPrimaryButton("Add Player");
            addPlayerBtn.addActionListener(e -> addPlayer());
            dynamicFormPanel.add(addPlayerBtn);

            centerPanel.add(new JScrollPane(playersTable), BorderLayout.CENTER);

        } else {
            tNameField = new JTextField(10);
            tNameField.setBorder(BorderFactory.createTitledBorder("Team Name"));
            dynamicFormPanel.add(tNameField);

            JButton addTeamBtn = UITheme.createPrimaryButton("Add Team");
            addTeamBtn.addActionListener(e -> addTeam());
            dynamicFormPanel.add(addTeamBtn);

            dynamicFormPanel.add(Box.createHorizontalStrut(20));
            tpIdField = new JTextField(12);
            tpIdField.setBorder(BorderFactory.createTitledBorder("User ID to Add"));
            dynamicFormPanel.add(tpIdField);
            JButton addPlayerToTeamBtn = UITheme.createPrimaryButton("Add to Selected Team");
            addPlayerToTeamBtn.addActionListener(e -> addPlayerToTeam());
            dynamicFormPanel.add(addPlayerToTeamBtn);

            JButton transferBtn = UITheme.createPrimaryButton("Transfer Player");
            transferBtn.addActionListener(e -> transferPlayer());
            dynamicFormPanel.add(transferBtn);

            // JSplitPane for Teams and their players
            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

            JPanel topHalf = new JPanel(new BorderLayout());
            topHalf.add(new JLabel("Teams (Click to view players)"), BorderLayout.NORTH);
            topHalf.add(new JScrollPane(teamsTable), BorderLayout.CENTER);

            JPanel bottomHalf = new JPanel(new BorderLayout());
            JPanel bottomHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            bottomHeader.add(new JLabel("Players in Selected Team (Double-click player for leaderboard)"));

            JButton banPlayerInTeamBtn = UITheme.createButton("Ban Player", UITheme.errorColor, new Color(200, 50, 50));
            banPlayerInTeamBtn.addActionListener(e -> {
                int playerRow = teamPlayersTable.getSelectedRow();
                if (playerRow >= 0) {
                    int userId = (int) teamPlayersTable.getValueAt(playerRow, 0);
                    String game = (String) teamPlayersTable.getValueAt(playerRow, 2);
                    Player p = playerDAO.getAllPlayers().stream()
                            .filter(pl -> pl.getUserId() == userId && pl.getGame().equals(game)).findFirst()
                            .orElse(null);
                    if (p != null) {
                        int playerId = p.getId();
                        if (p.isBanned()) {
                            JOptionPane.showMessageDialog(this, "Player is already banned!");
                            return;
                        }
                        String reason = showBanDialog("Player", p.getName(), p.getPoints());
                        if (reason == null)
                            return;
                        playerDAO.setPlayerBanned(playerId, true, reason);
                        JOptionPane.showMessageDialog(this,
                                "[!] Player \"" + p.getName() + "\" has been BANNED.\nReason: " + reason,
                                "Ban Hammer", JOptionPane.WARNING_MESSAGE);
                        // Save selected team ID before loadData clears the selection
                        int teamRow = teamsTable.getSelectedRow();
                        int selectedTeamId = teamRow >= 0 ? (int) teamsTable.getValueAt(teamRow, 0) : -1;
                        loadData();
                        // Refresh team players sub-table
                        if (selectedTeamId >= 0)
                            loadTeamPlayers(selectedTeamId);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a player in the team to ban.");
                }
            });
            bottomHeader.add(banPlayerInTeamBtn);

            JButton unbanPlayerInTeamBtn = UITheme.createButton("Unban Player", UITheme.successColor,
                    new Color(50, 200, 100));
            unbanPlayerInTeamBtn.addActionListener(e -> {
                int playerRow = teamPlayersTable.getSelectedRow();
                if (playerRow >= 0) {
                    int userId = (int) teamPlayersTable.getValueAt(playerRow, 0);
                    String game = (String) teamPlayersTable.getValueAt(playerRow, 2);
                    Player p = playerDAO.getAllPlayers().stream()
                            .filter(pl -> pl.getUserId() == userId && pl.getGame().equals(game)).findFirst()
                            .orElse(null);
                    if (p != null) {
                        int playerId = p.getId();
                        if (!p.isBanned()) {
                            JOptionPane.showMessageDialog(this, "Player is not banned!");
                            return;
                        }
                        int confirm = JOptionPane.showConfirmDialog(this,
                                "Unban player \"" + p.getName() + "\"?\n\n"
                                        + "• Points will be restored from backup\n"
                                        + "• Player can rejoin tournaments",
                                "Confirm Unban", JOptionPane.YES_NO_OPTION);
                        if (confirm != JOptionPane.YES_OPTION)
                            return;
                        playerDAO.setPlayerBanned(playerId, false);
                        JOptionPane.showMessageDialog(this,
                                "[OK] Player \"" + p.getName() + "\" has been unbanned. Points restored.");
                        // Save selected team ID before loadData clears the selection
                        int teamRow = teamsTable.getSelectedRow();
                        int selectedTeamId = teamRow >= 0 ? (int) teamsTable.getValueAt(teamRow, 0) : -1;
                        loadData();
                        // Refresh team players sub-table
                        if (selectedTeamId >= 0)
                            loadTeamPlayers(selectedTeamId);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a player in the team to unban.");
                }
            });
            bottomHeader.add(unbanPlayerInTeamBtn);

            bottomHalf.add(bottomHeader, BorderLayout.NORTH);
            bottomHalf.add(new JScrollPane(teamPlayersTable), BorderLayout.CENTER);

            splitPane.setTopComponent(topHalf);
            splitPane.setBottomComponent(bottomHalf);
            splitPane.setDividerLocation(200);

            centerPanel.add(splitPane, BorderLayout.CENTER);
            teamPlayersTableModel.setRowCount(0); // Clear on view switch
        }

        revalidate();
        repaint();
    }

    private void loadData() {
        String view = (String) viewTypeBox.getSelectedItem();
        String game = (String) gameBox.getSelectedItem();

        if ("Players".equals(view)) {
            playersTableModel.setRowCount(0);
            List<Player> players = playerDAO.getAllPlayers();
            for (Player p : players) {
                if ("All Games".equals(game) || p.getGame().equals(game)) {
                    String banTag = p.isBanned()
                            ? (p.getBanReason() != null && p.getBanReason().startsWith("Team ban:") ? " (TEAM BANNED)"
                                    : " (BANNED)")
                            : "";
                    String displayName = p.getName() + banTag;
                    playersTableModel.addRow(
                            new Object[] { p.getUserId(), displayName, p.getGame(), p.getPoints() });
                }
            }
        } else {
            teamsTableModel.setRowCount(0);
            List<Team> teams = teamDAO.getAllTeams();
            for (Team t : teams) {
                if ("All Games".equals(game) || game.equals(t.getGame())) {
                    String displayName = t.getName() + (t.isBanned() ? " (BANNED)" : "");
                    teamsTableModel
                            .addRow(new Object[] { t.getId(), displayName, t.getGame(), t.getWins(), t.getPoints() });
                }
            }
        }
    }

    private void loadTeamPlayers(int teamId) {
        teamPlayersTableModel.setRowCount(0);
        List<Player> players = teamDAO.getPlayersInTeam(teamId);
        for (Player p : players) {
            String banTag = p.isBanned()
                    ? (p.getBanReason() != null && p.getBanReason().startsWith("Team ban:") ? " (TEAM BANNED)"
                            : " (BANNED)")
                    : "";
            String displayName = p.getName() + banTag;
            teamPlayersTableModel
                    .addRow(new Object[] { p.getUserId(), displayName, p.getGame(), p.getPoints() });
        }
    }

    private void addPlayer() {
        String username = pNameField.getText();
        String game = (String) gameBox.getSelectedItem();

        if (!username.isEmpty() && game != null && !game.equals("All Games")) {
            com.tournament.dao.UserDAO uDao = new com.tournament.dao.UserDAO();
            com.tournament.model.User user = uDao.getUserByUserId(username);

            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "No user found with that username! Players must have a user account.");
                return;
            }

            if (playerDAO.isPlayerRegisteredForGame(user.getId(), game)) {
                JOptionPane.showMessageDialog(this,
                        "This user is already registered as a player for " + game + ".");
                return;
            }

            try {
                Player p = new Player(0, username, game, "Unranked");
                p.setUserId(user.getId());
                boolean success = playerDAO.addPlayer(p);

                if (success) {
                    pNameField.setText("");
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to register player.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error registering player.");
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Please fill in Username and select a specific game from the top filter.");
        }
    }

    private void addTeam() {
        String name = tNameField.getText();
        String game = (String) gameBox.getSelectedItem();

        if (!name.isEmpty() && game != null && !game.equals("All Games")) {
            teamDAO.addTeam(new Team(0, name, game, 0));
            tNameField.setText("");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Team name cannot be empty and a specific game must be selected from the top filter.");
        }
    }

    private void addPlayerToTeam() {
        int row = teamsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a team from the top list first.");
            return;
        }

        String idStr = tpIdField.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a User ID.");
            return;
        }

        int teamId = Integer.parseInt(teamsTable.getValueAt(row, 0).toString());
        String teamGame = teamsTable.getValueAt(row, 2).toString();

        Player player = null;
        for (Player p : playerDAO.getAllPlayers()) {
            if (p.getName().equalsIgnoreCase(idStr) && p.getGame().equals(teamGame)) {
                player = p;
                break;
            }
        }

        if (player == null) {
            JOptionPane.showMessageDialog(this,
                    "User '" + idStr + "' not found or not registered as a player for " + teamGame + ".");
            return;
        }

        int playerId = player.getId();

        // One-team-per-game constraint
        List<Team> allTeams = teamDAO.getAllTeams();
        for (Team t : allTeams) {
            if (t.getId() != teamId && t.getGame().equals(teamGame)) {
                List<Player> teamPlayers = teamDAO.getPlayersInTeam(t.getId());
                boolean alreadyInTeam = teamPlayers.stream().anyMatch(p -> p.getId() == playerId);
                if (alreadyInTeam) {
                    JOptionPane.showMessageDialog(this,
                            "[!] Player '" + player.getName() + "' is already on team '" + t.getName()
                                    + "' for " + teamGame + ".\n"
                                    + "A player can only be on one team per game.",
                            "Constraint Violation", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }

        teamDAO.addPlayerToTeam(teamId, playerId);

        // Give visual feedback and update
        tpIdField.setText("");
        loadTeamPlayers(teamId);
        JOptionPane.showMessageDialog(this, "Player successfully added to team!");
    }

    private void setBanStatus(boolean targetBanStatus) {
        String view = (String) viewTypeBox.getSelectedItem();

        if ("Players".equals(view)) {
            int row = playersTable.getSelectedRow();
            if (row >= 0) {
                int userId = (int) playersTable.getValueAt(row, 0);
                String game = (String) playersTable.getValueAt(row, 2);
                Player p = playerDAO.getAllPlayers().stream()
                        .filter(pl -> pl.getUserId() == userId && pl.getGame().equals(game)).findFirst().orElse(null);
                if (p != null) {
                    int playerId = p.getId();
                    if (p.isBanned() == targetBanStatus) {
                        JOptionPane.showMessageDialog(this,
                                "Player is already " + (targetBanStatus ? "banned" : "unbanned") + "!");
                        return;
                    }

                    if (targetBanStatus) {
                        // Show ban reason dialog with consequences
                        String reason = showBanDialog("Player", p.getName(), p.getPoints());
                        if (reason == null)
                            return; // User cancelled
                        playerDAO.setPlayerBanned(playerId, true, reason);
                        JOptionPane.showMessageDialog(this,
                                "[!] Player \"" + p.getName() + "\" has been BANNED.\n\n"
                                        + "• Points reset to 0 (saved: " + p.getPoints() + ")\n"
                                        + "• All scheduled matches forfeited\n"
                                        + "• Removed from all tournaments\n"
                                        + "• Reason: " + reason,
                                "Ban Hammer", JOptionPane.WARNING_MESSAGE);
                    } else {
                        int confirm = JOptionPane.showConfirmDialog(this,
                                "Unban player \"" + p.getName() + "\"?\n\n"
                                        + "• Points will be restored from backup\n"
                                        + "• Player can rejoin tournaments",
                                "Confirm Unban", JOptionPane.YES_NO_OPTION);
                        if (confirm != JOptionPane.YES_OPTION)
                            return;
                        playerDAO.setPlayerBanned(playerId, false);
                        JOptionPane.showMessageDialog(this,
                                "[OK] Player \"" + p.getName() + "\" has been unbanned. Points restored.");
                    }
                    loadData();
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a player to " + (targetBanStatus ? "ban" : "unban") + ".");
            }
        } else {
            int row = teamsTable.getSelectedRow();
            if (row >= 0) {
                int teamId = (int) teamsTable.getValueAt(row, 0);
                List<Team> teams = teamDAO.getAllTeams();
                Team t = teams.stream().filter(tm -> tm.getId() == teamId).findFirst().orElse(null);

                if (t != null) {
                    if (t.isBanned() == targetBanStatus) {
                        JOptionPane.showMessageDialog(this,
                                "Team is already " + (targetBanStatus ? "banned" : "unbanned") + "!");
                        return;
                    }

                    if (targetBanStatus) {
                        String reason = showBanDialog("Team", t.getName(), t.getPoints());
                        if (reason == null)
                            return;
                        teamDAO.setTeamBanned(teamId, true, reason);
                        JOptionPane.showMessageDialog(this,
                                "[!] Team \"" + t.getName() + "\" has been BANNED.\n\n"
                                        + "• Points reset to 0 (saved: " + t.getPoints() + ")\n"
                                        + "• All scheduled matches forfeited\n"
                                        + "• Removed from all tournaments\n"
                                        + "• Reason: " + reason,
                                "Ban Hammer", JOptionPane.WARNING_MESSAGE);
                    } else {
                        int confirm = JOptionPane.showConfirmDialog(this,
                                "Unban team \"" + t.getName() + "\"?\n\n"
                                        + "• Points will be restored from backup\n"
                                        + "• Team can rejoin tournaments",
                                "Confirm Unban", JOptionPane.YES_NO_OPTION);
                        if (confirm != JOptionPane.YES_OPTION)
                            return;
                        teamDAO.setTeamBanned(teamId, false);
                        JOptionPane.showMessageDialog(this,
                                "[OK] Team \"" + t.getName() + "\" has been unbanned. Points restored.");
                    }
                    loadData();
                    loadTeamPlayers(teamId);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select a team to " + (targetBanStatus ? "ban" : "unban") + ".");
            }
        }
    }

    /**
     * Shows a ban confirmation dialog with a reason input field.
     * Lists all the consequences of banning.
     * Returns the ban reason, or null if cancelled.
     */
    private String showBanDialog(String entityType, String name, int currentPoints) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel warningLabel = new JLabel("⚠ BAN HAMMER — " + entityType + ": " + name);
        warningLabel.setFont(UITheme.boldFont);
        warningLabel.setForeground(Color.RED);
        panel.add(warningLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel consequencesTitle = new JLabel("This action will:");
        consequencesTitle.setFont(UITheme.mainFont);
        panel.add(consequencesTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));

        String[] consequences = {
                "• Reset points to 0 (current: " + currentPoints + ")",
                "• Auto-forfeit all scheduled matches",
                "• Remove from all active tournaments",
                "• Move to bottom of leaderboard"
        };
        for (String c : consequences) {
            JLabel lbl = new JLabel(c);
            lbl.setFont(UITheme.mainFont);
            panel.add(lbl);
        }

        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        JLabel reasonLabel = new JLabel("Ban Reason (required):");
        reasonLabel.setFont(UITheme.mainFont);
        panel.add(reasonLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));

        JTextField reasonField = UITheme.createTextField("Enter ban reason...");
        reasonField.setColumns(25);
        panel.add(reasonField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Confirm Ban",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String reason = reasonField.getText().trim();
            if (reason.isEmpty()) {
                reason = "No reason provided";
            }
            return reason;
        }
        return null; // cancelled
    }

    private void updatePoints() {
        String view = (String) viewTypeBox.getSelectedItem();

        if ("Players".equals(view)) {
            int row = playersTable.getSelectedRow();
            if (row >= 0) {
                int userId = (int) playersTable.getValueAt(row, 0);
                String game = (String) playersTable.getValueAt(row, 2);
                Player p = playerDAO.getAllPlayers().stream()
                        .filter(pl -> pl.getUserId() == userId && pl.getGame().equals(game)).findFirst().orElse(null);
                if (p == null)
                    return;

                String input = JOptionPane.showInputDialog(this, "Enter new Points amount:");
                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int points = Integer.parseInt(input.trim());
                        playerDAO.updatePlayerPoints(p.getId(), points);
                        JOptionPane.showMessageDialog(this, "Player points updated successfully.");
                        loadData();
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this, "Invalid number format.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a player to update points.");
            }
        } else {
            int row = teamsTable.getSelectedRow();
            if (row >= 0) {
                int teamId = (int) teamsTable.getValueAt(row, 0);
                String input = JOptionPane.showInputDialog(this, "Enter new Points amount:");
                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int points = Integer.parseInt(input.trim());
                        teamDAO.updateTeamPoints(teamId, points);
                        JOptionPane.showMessageDialog(this, "Team points updated successfully.");
                        loadData();
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this, "Invalid number format.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a team to update points.");
            }
        }
    }

    private void deleteSelected() {
        String view = (String) viewTypeBox.getSelectedItem();
        if ("Players".equals(view)) {
            int row = playersTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a player to delete.");
                return;
            }
            int userId = (int) playersTable.getValueAt(row, 0);
            String game = (String) playersTable.getValueAt(row, 2);
            Player p = playerDAO.getAllPlayers().stream()
                    .filter(pl -> pl.getUserId() == userId && pl.getGame().equals(game)).findFirst().orElse(null);
            if (p == null)
                return;

            String name = playersTable.getValueAt(row, 1).toString();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "⚠ Delete player '" + name + "'?\n\nThis will remove them from all teams and tournaments.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                playerDAO.deletePlayer(p.getId());
                loadData();
            }
        } else {
            int row = teamsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a team to delete.");
                return;
            }
            int teamId = (int) teamsTable.getValueAt(row, 0);
            String name = teamsTable.getValueAt(row, 1).toString();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "⚠ Delete team '" + name + "'?\n\nThis will remove all team-player links and tournament entries.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                teamDAO.deleteTeam(teamId);
                loadData();
            }
        }
    }

    private void filterTable(String query) {
        String view = (String) viewTypeBox.getSelectedItem();
        JTable targetTable = "Players".equals(view) ? playersTable : teamsTable;
        DefaultTableModel model = "Players".equals(view) ? playersTableModel : teamsTableModel;

        if (query.isEmpty()) {
            targetTable.setRowSorter(null);
            return;
        }

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query)));
        targetTable.setRowSorter(sorter);
    }

    private void transferPlayer() {
        int playerRow = teamPlayersTable.getSelectedRow();
        int teamRow = teamsTable.getSelectedRow();
        if (playerRow < 0 || teamRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a team and then select a player from that team to transfer.");
            return;
        }

        int userId = (int) teamPlayersTable.getValueAt(playerRow, 0);
        String game = (String) teamPlayersTable.getValueAt(playerRow, 2);
        Player p = playerDAO.getAllPlayers().stream()
                .filter(pl -> pl.getUserId() == userId && pl.getGame().equals(game)).findFirst().orElse(null);
        if (p == null)
            return;

        int playerId = p.getId();
        String playerName = teamPlayersTable.getValueAt(playerRow, 1).toString();
        int fromTeamId = (int) teamsTable.getValueAt(teamRow, 0);
        String fromTeamName = teamsTable.getValueAt(teamRow, 1).toString();

        // Get list of all teams for the target dropdown
        List<Team> allTeams = teamDAO.getAllTeams();
        String[] teamOptions = allTeams.stream()
                .filter(t -> t.getId() != fromTeamId)
                .map(t -> t.getId() + " - " + t.getName())
                .toArray(String[]::new);

        if (teamOptions.length == 0) {
            JOptionPane.showMessageDialog(this, "No other teams available for transfer.");
            return;
        }

        String selected = (String) JOptionPane.showInputDialog(this,
                "Transfer '" + playerName + "' from '" + fromTeamName + "' to:",
                "Transfer Player", JOptionPane.PLAIN_MESSAGE, null, teamOptions, teamOptions[0]);

        if (selected != null) {
            int toTeamId = Integer.parseInt(selected.split(" - ")[0].trim());
            teamDAO.removePlayerFromTeam(fromTeamId, playerId);
            teamDAO.addPlayerToTeam(toTeamId, playerId);
            JOptionPane.showMessageDialog(this,
                    "[OK] '" + playerName + "' transferred to '" + selected.split(" - ")[1] + "'");
            loadData();
            loadTeamPlayers(fromTeamId);
        }
    }

    // Custom renderer for coloring banned entities deeply red
    private class BannedCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);

            boolean isBanned = false;

            try {
                int nameColumnIndex = 1;
                String name = table.getModel().getValueAt(table.convertRowIndexToModel(row), nameColumnIndex)
                        .toString();
                if (name != null && (name.endsWith("(BANNED)") || name.endsWith("(TEAM BANNED)"))) {
                    isBanned = true;
                }
            } catch (Exception e) {
            }

            if (isBanned) {
                c.setBackground(new Color(80, 20, 20)); // dark red background
                c.setForeground(new Color(255, 100, 100)); // bright red text
                setToolTipText("[!] BANNED");
            } else {
                c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                setToolTipText(null);
            }

            return c;
        }
    }
}
