package com.tournament.ui;

import com.tournament.dao.TeamDAO;
import com.tournament.model.Team;
import com.tournament.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MyTeamsPanel extends JPanel {
    private TeamDAO teamDAO = new TeamDAO();
    private DefaultTableModel tableModel;

    public MyTeamsPanel(MainFrame mainFrame, User currentUser) {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> mainFrame.showPanel("Dashboard"));
        topPanel.add(backBtn);

        JLabel titleLabel = new JLabel("Teams I Belong To");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(titleLabel);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[] { "Team ID", "Team Name", "Game", "Total Wins" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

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
