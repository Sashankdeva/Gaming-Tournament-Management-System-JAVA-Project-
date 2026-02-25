package com.tournament.ui;

import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.model.Player;
import com.tournament.model.Team;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LeaderboardPanel extends JPanel {
    private PlayerDAO playerDAO = new PlayerDAO();
    private TeamDAO teamDAO = new TeamDAO();
    private DefaultTableModel playersTableModel;
    private DefaultTableModel teamsTableModel;
    private JTable playersTable;
    private JTable teamsTable;
    private JComboBox<String> gameBox;
    private JComboBox<String> viewTypeBox;
    private JPanel centerPanel;
    private JPanel teamsPanel;
    private JPanel playersPanel;
    private String role;

    public LeaderboardPanel(MainFrame mainFrame, String role) {
        this.role = role;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Select Game:"));
        gameBox = new JComboBox<>(new String[] { "Valorant", "League of Legends", "CS:GO", "Dota 2", "Overwatch" });
        gameBox.setEditable(true);
        topPanel.add(gameBox);

        if ("USER".equals(role)) {
            topPanel.add(new JLabel("View:"));
            viewTypeBox = new JComboBox<>(new String[] { "Players", "Teams" });
            topPanel.add(viewTypeBox);
        }

        JButton refreshBtn = new JButton("Refresh");
        topPanel.add(refreshBtn);

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Dashboard"));
        topPanel.add(backBtn);

        add(topPanel, BorderLayout.NORTH);

        centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        // Teams Table
        teamsTableModel = new DefaultTableModel(new String[] { "Team Rank", "Name", "Wins" }, 0);
        teamsTable = new JTable(teamsTableModel);
        teamsPanel = new JPanel(new BorderLayout());
        teamsPanel.add(new JLabel("Top Teams", SwingConstants.CENTER), BorderLayout.NORTH);
        teamsPanel.add(new JScrollPane(teamsTable), BorderLayout.CENTER);

        // Players Table
        playersTableModel = new DefaultTableModel(new String[] { "Player Rank", "Name", "Skill Level" }, 0);
        playersTable = new JTable(playersTableModel);
        playersPanel = new JPanel(new BorderLayout());
        playersPanel.add(new JLabel("Top Players", SwingConstants.CENTER), BorderLayout.NORTH);
        playersPanel.add(new JScrollPane(playersTable), BorderLayout.CENTER);
        playersPanel.add(new JScrollPane(playersTable), BorderLayout.CENTER);

        if ("ADMIN".equals(role)) {
            centerPanel.add(teamsPanel);
            centerPanel.add(playersPanel);
        } else {
            centerPanel.setLayout(new BorderLayout());
            centerPanel.add(playersPanel, BorderLayout.CENTER); // Default
        }

        add(centerPanel, BorderLayout.CENTER);

        refreshBtn.addActionListener(e -> loadData());
        gameBox.addActionListener(e -> loadData());
        if (viewTypeBox != null) {
            viewTypeBox.addActionListener(e -> {
                centerPanel.removeAll();
                if ("Players".equals(viewTypeBox.getSelectedItem())) {
                    centerPanel.add(playersPanel, BorderLayout.CENTER);
                } else {
                    centerPanel.add(teamsPanel, BorderLayout.CENTER);
                }
                centerPanel.revalidate();
                centerPanel.repaint();
            });
        }

        loadData();
    }

    public LeaderboardPanel(MainFrame mainFrame) {
        this(mainFrame, "ADMIN");
    }

    private void loadData() {
        String game = (String) gameBox.getSelectedItem();

        teamsTableModel.setRowCount(0);
        List<Team> teams = teamDAO.getTopTeams(game);
        for (int i = 0; i < teams.size(); i++) {
            teamsTableModel.addRow(new Object[] { i + 1, teams.get(i).getName(), teams.get(i).getWins() });
        }

        playersTableModel.setRowCount(0);
        List<Player> players = playerDAO.getTopPlayers(game);
        for (int i = 0; i < players.size(); i++) {
            playersTableModel.addRow(new Object[] { i + 1, players.get(i).getName(), players.get(i).getSkillLevel() });
        }
    }

    public void highlightPlayer(String playerName, String game) {
        // Set game
        gameBox.setSelectedItem(game);
        // Set view to Players if applicable
        if (viewTypeBox != null) {
            viewTypeBox.setSelectedItem("Players");
        }

        loadData(); // Ensure UI reflects the data before searching

        for (int i = 0; i < playersTable.getRowCount(); i++) {
            if (playersTable.getValueAt(i, 1).toString().equals(playerName)) {
                playersTable.setRowSelectionInterval(i, i);
                playersTable.scrollRectToVisible(playersTable.getCellRect(i, 0, true));
                break;
            }
        }
    }
}
