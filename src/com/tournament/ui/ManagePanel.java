package com.tournament.ui;

import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.model.Player;
import com.tournament.model.Team;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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
    private JTextField pSkillField;
    private JTextField tNameField;
    private JTextField tpIdField;

    private MainFrame mainFrame;

    public ManagePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());

        // Control panel for switching views and selecting game
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.add(new JLabel("Game:"));
        gameBox = new JComboBox<>(new String[] { "Valorant", "League of Legends", "CS:GO", "Dota 2", "Overwatch" });
        controlPanel.add(gameBox);

        controlPanel.add(new JLabel("View:"));
        viewTypeBox = new JComboBox<>(new String[] { "Players", "Teams" });
        controlPanel.add(viewTypeBox);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Dashboard"));
        controlPanel.add(backBtn);

        topPanel.add(controlPanel, BorderLayout.NORTH);

        // Forms for adding
        dynamicFormPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(dynamicFormPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Setup Tables
        playersTableModel = new DefaultTableModel(new String[] { "ID", "Name", "Game", "Skill Level" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playersTable = new JTable(playersTableModel);

        teamsTableModel = new DefaultTableModel(new String[] { "ID", "Team Name", "Game", "Wins" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teamsTable = new JTable(teamsTableModel);

        teamPlayersTableModel = new DefaultTableModel(new String[] { "Player ID", "Name", "Game", "Skill Level" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teamPlayersTable = new JTable(teamPlayersTableModel);

        centerPanel = new JPanel(new BorderLayout());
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
            dynamicFormPanel.add(new JLabel("Username:"));
            pNameField = new JTextField(10);
            dynamicFormPanel.add(pNameField);

            dynamicFormPanel.add(new JLabel("Skill Level:"));
            pSkillField = new JTextField(5);
            dynamicFormPanel.add(pSkillField);

            JButton addPlayerBtn = new JButton("Add Player");
            addPlayerBtn.addActionListener(e -> addPlayer());
            dynamicFormPanel.add(addPlayerBtn);

            centerPanel.add(new JScrollPane(playersTable), BorderLayout.CENTER);

        } else {
            dynamicFormPanel.add(new JLabel("Team Name:"));
            tNameField = new JTextField(10);
            dynamicFormPanel.add(tNameField);

            JButton addTeamBtn = new JButton("Add Team");
            addTeamBtn.addActionListener(e -> addTeam());
            dynamicFormPanel.add(addTeamBtn);

            dynamicFormPanel.add(new JLabel("   |   Player ID to Add:"));
            tpIdField = new JTextField(5);
            dynamicFormPanel.add(tpIdField);
            JButton addPlayerToTeamBtn = new JButton("Add to Selected Team");
            addPlayerToTeamBtn.addActionListener(e -> addPlayerToTeam());
            dynamicFormPanel.add(addPlayerToTeamBtn);

            // JSplitPane for Teams and their players
            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

            JPanel topHalf = new JPanel(new BorderLayout());
            topHalf.add(new JLabel("Teams (Click to view players)"), BorderLayout.NORTH);
            topHalf.add(new JScrollPane(teamsTable), BorderLayout.CENTER);

            JPanel bottomHalf = new JPanel(new BorderLayout());
            bottomHalf.add(new JLabel("Players in Selected Team (Double-click player for leaderboard)"),
                    BorderLayout.NORTH);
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
                if (p.getGame().equals(game)) {
                    playersTableModel.addRow(new Object[] { p.getId(), p.getName(), p.getGame(), p.getSkillLevel() });
                }
            }
        } else {
            teamsTableModel.setRowCount(0);
            List<Team> teams = teamDAO.getAllTeams();
            for (Team t : teams) {
                if (game.equals(t.getGame())) {
                    teamsTableModel.addRow(new Object[] { t.getId(), t.getName(), t.getGame(), t.getWins() });
                }
            }
        }
    }

    private void loadTeamPlayers(int teamId) {
        teamPlayersTableModel.setRowCount(0);
        List<Player> players = teamDAO.getPlayersInTeam(teamId);
        for (Player p : players) {
            teamPlayersTableModel.addRow(new Object[] { p.getId(), p.getName(), p.getGame(), p.getSkillLevel() });
        }
    }

    private void addPlayer() {
        String username = pNameField.getText();
        String game = (String) gameBox.getSelectedItem();
        String skillStr = pSkillField.getText();

        if (!username.isEmpty() && !skillStr.isEmpty()) {
            com.tournament.dao.UserDAO uDao = new com.tournament.dao.UserDAO();
            com.tournament.model.User user = uDao.getUserByUsername(username);

            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "No user found with that username! Players must have a user account.");
                return;
            }

            try {
                int skill = Integer.parseInt(skillStr);
                boolean success = playerDAO.addPlayer(new Player(user.getId(), username, game, skill));

                if (success) {
                    pNameField.setText("");
                    pSkillField.setText("");
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to register! They might already be registered in the system.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Skill must be a number.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please fill all player fields.");
        }
    }

    private void addTeam() {
        String name = tNameField.getText();
        String game = (String) gameBox.getSelectedItem();

        if (!name.isEmpty()) {
            teamDAO.addTeam(new Team(0, name, game, 0));
            tNameField.setText("");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Team name cannot be empty.");
        }
    }

    private void addPlayerToTeam() {
        int row = teamsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a team from the top list first.");
            return;
        }

        String idStr = tpIdField.getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Player ID.");
            return;
        }

        try {
            int playerId = Integer.parseInt(idStr);

            Player player = playerDAO.getPlayerById(playerId);
            if (player == null) {
                JOptionPane.showMessageDialog(this,
                        "Player ID not found. Ensure the user is registered as a player first.");
                return;
            }

            int teamId = Integer.parseInt(teamsTable.getValueAt(row, 0).toString());
            teamDAO.addPlayerToTeam(teamId, playerId);

            // Give visual feedback and update
            tpIdField.setText("");
            loadTeamPlayers(teamId);
            JOptionPane.showMessageDialog(this, "Player successfully added to team!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Player ID must be a valid number.");
        }
    }
}
