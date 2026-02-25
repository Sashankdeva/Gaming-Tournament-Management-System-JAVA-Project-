package com.tournament.ui;

import com.tournament.dao.MatchDAO;
import com.tournament.model.Match;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MatchPanel extends JPanel {
    private MatchDAO dao = new MatchDAO();
    private DefaultTableModel tableModel;
    private com.tournament.model.User currentUser;
    private JComboBox<String> typeFilterBox;

    public MatchPanel(MainFrame mainFrame, com.tournament.model.User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new FlowLayout());

        formPanel.add(new JLabel("Tourney ID:"));
        JTextField tIdField = new JTextField(5);
        formPanel.add(tIdField);

        formPanel.add(new JLabel("P1 ID:"));
        JTextField p1Field = new JTextField(5);
        formPanel.add(p1Field);

        formPanel.add(new JLabel("P2 ID:"));
        JTextField p2Field = new JTextField(5);
        formPanel.add(p2Field);

        JButton addBtn = new JButton("Schedule");
        JButton backBtn = new JButton("Back");
        formPanel.add(addBtn);
        formPanel.add(backBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        if ("ADMIN".equals(currentUser.getRole())) {
            topPanel.add(formPanel, BorderLayout.NORTH);
        } else {
            JPanel filterPanel = new JPanel(new FlowLayout());
            filterPanel.add(new JLabel("Match Type:"));
            typeFilterBox = new JComboBox<>(new String[] { "All", "Solo", "Team" });
            typeFilterBox.addActionListener(e -> loadData());
            filterPanel.add(typeFilterBox);
            filterPanel.add(backBtn);
            topPanel.add(filterPanel, BorderLayout.NORTH);
        }

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[] { "Match ID", "Tourney ID", "P1 ID", "P2 ID", "P1 Score", "P2 Score", "Winner", "Status" },
                0);
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel scorePanel = new JPanel(new FlowLayout());
        scorePanel.add(new JLabel("Match ID:"));
        JTextField mIdField = new JTextField(5);
        scorePanel.add(mIdField);

        scorePanel.add(new JLabel("P1 Score:"));
        JTextField s1Field = new JTextField(5);
        scorePanel.add(s1Field);

        scorePanel.add(new JLabel("P2 Score:"));
        JTextField s2Field = new JTextField(5);
        scorePanel.add(s2Field);

        scorePanel.add(new JLabel("Winner ID:"));
        JTextField wIdField = new JTextField(5);
        scorePanel.add(wIdField);

        JButton updateBtn = new JButton("Update Score");
        scorePanel.add(updateBtn);

        if ("ADMIN".equals(currentUser.getRole())) {
            add(scorePanel, BorderLayout.SOUTH);
        }

        backBtn.addActionListener(e -> mainFrame.showPanel("Dashboard"));

        addBtn.addActionListener(e -> {
            try {
                Match m = new Match();
                m.setTournamentId(Integer.parseInt(tIdField.getText()));
                m.setParticipant1Id(Integer.parseInt(p1Field.getText()));
                m.setParticipant2Id(Integer.parseInt(p2Field.getText()));
                dao.addMatch(m);
                JOptionPane.showMessageDialog(this, "Match scheduled!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input.");
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                int matchId = Integer.parseInt(mIdField.getText());
                int score1 = Integer.parseInt(s1Field.getText());
                int score2 = Integer.parseInt(s2Field.getText());
                String wText = wIdField.getText();
                Integer winnerId = wText.isEmpty() ? null : Integer.parseInt(wText);

                dao.updateMatchScore(matchId, score1, score2, winnerId);
                JOptionPane.showMessageDialog(this, "Score updated!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input.");
            }
        });

        loadData();
    }

    public MatchPanel(MainFrame mainFrame) {
        this(mainFrame, new com.tournament.model.User(-1, "admin", "pass", "ADMIN"));
    }

    private void loadData() {
        tableModel.setRowCount(0);
        java.util.List<Match> matches = dao.getAllMatches(); // Assumes getAllMatches exists, we will implement it
        com.tournament.dao.TournamentDAO tDao = new com.tournament.dao.TournamentDAO();
        java.util.List<com.tournament.model.Tournament> tourneys = tDao.getAllTournaments();

        String filterType = (typeFilterBox != null) ? (String) typeFilterBox.getSelectedItem() : "All";

        for (Match m : matches) {
            com.tournament.model.Tournament t = tourneys.stream().filter(x -> x.getId() == m.getTournamentId())
                    .findFirst().orElse(null);

            if ("USER".equals(currentUser.getRole())) {
                boolean isParticipant = false;
                if (t != null && "Solo".equalsIgnoreCase(t.getType())) {
                    if (m.getParticipant1Id() == currentUser.getId() || m.getParticipant2Id() == currentUser.getId()) {
                        isParticipant = true;
                    }
                } else if (t != null && "Team".equalsIgnoreCase(t.getType())) {
                    // Check if user is in team 1 or team 2
                    isParticipant = dao.isUserInTeam(currentUser.getId(), m.getParticipant1Id()) ||
                            dao.isUserInTeam(currentUser.getId(), m.getParticipant2Id());
                }

                if (!isParticipant)
                    continue;

                if (!"All".equals(filterType) && t != null && !filterType.equalsIgnoreCase(t.getType())) {
                    continue;
                }
            }

            tableModel.addRow(new Object[] {
                    m.getId(), m.getTournamentId(), m.getParticipant1Id(), m.getParticipant2Id(),
                    m.getParticipant1Score(), m.getParticipant2Score(), m.getWinnerId(), m.getStatus()
            });
        }
    }
}
