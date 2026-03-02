package com.tournament.ui;

import com.tournament.dao.TeamDAO;
import com.tournament.model.Team;
import com.tournament.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import com.tournament.util.UITheme;

public class MyTeamsPanel extends JPanel {
    private TeamDAO teamDAO = new TeamDAO();
    private DefaultTableModel tableModel;

    public MyTeamsPanel(MainFrame mainFrame, User currentUser) {
        setLayout(new BorderLayout());

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel titleLabel = new JLabel("Teams I Belong To");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        topContainer.add(titleLabel, BorderLayout.NORTH);

        add(topContainer, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[] { "Team ID", "Team Name", "Game", "Total Wins" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.getTableHeader().setReorderingAllowed(false);
        UITheme.centerTableText(table);
        // Team ID, Team Name, Game, Total Wins
        UITheme.setColumnWidths(table, new int[] { 1, 4, 3, 2 });

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);

        add(tableContainer, BorderLayout.CENTER);

        loadData(currentUser.getId());
    }

    private void loadData(int userId) {
        tableModel.setRowCount(0);
        List<Team> teams = teamDAO.getTeamsForPlayer(userId);

        if (teams.isEmpty()) {
            tableModel.addRow(new Object[] { "-", "You are not in any teams.", "-", "-" });
        } else {
            for (Team t : teams) {
                tableModel.addRow(new Object[] { t.getId(), t.getName(), t.getGame(), t.getWins() });
            }
        }
    }
}
