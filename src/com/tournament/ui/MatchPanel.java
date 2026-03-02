package com.tournament.ui;

import com.tournament.dao.MatchDAO;
import com.tournament.model.Match;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.tournament.util.UITheme;

public class MatchPanel extends JPanel {
    private MatchDAO dao = new MatchDAO();
    private DefaultTableModel tableModel;
    private com.tournament.model.User currentUser;
    private JComboBox<String> typeFilterBox;

    public MatchPanel(MainFrame mainFrame, com.tournament.model.User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new FlowLayout());

        JTextField tIdField = new JTextField(8);
        tIdField.setBorder(BorderFactory.createTitledBorder("Tourney ID"));
        formPanel.add(tIdField);

        JTextField p1Field = new JTextField(8);
        p1Field.setBorder(BorderFactory.createTitledBorder("P1 ID"));
        formPanel.add(p1Field);

        JTextField p2Field = new JTextField(8);
        p2Field.setBorder(BorderFactory.createTitledBorder("P2 ID"));
        formPanel.add(p2Field);

        JButton addBtn = UITheme.createPrimaryButton("Schedule");
        JButton backBtn = UITheme.createButton("Back", new Color(100, 100, 100), new Color(80, 80, 80));
        formPanel.add(addBtn);
        formPanel.add(backBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        if ("ADMIN".equals(currentUser.getRole())) {
            topPanel.add(formPanel, BorderLayout.NORTH);
        } else {
            JPanel filterPanel = new JPanel(new FlowLayout());
            typeFilterBox = new JComboBox<>(new String[] { "All", "Solo", "Team" });
            UITheme.setComboBoxPlaceholder(typeFilterBox, "Match Type");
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
        UITheme.centerTableText(table);
        // Match ID, Tourney ID, P1 ID, P2 ID, P1 Score, P2 Score, Winner, Status
        UITheme.setColumnWidths(table, new int[] { 1, 1, 1, 1, 1, 1, 1, 2 });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel scorePanel = new JPanel(new FlowLayout());
        JTextField mIdField = new JTextField(8);
        mIdField.setBorder(BorderFactory.createTitledBorder("Match ID"));
        scorePanel.add(mIdField);

        JTextField s1Field = new JTextField(8);
        s1Field.setBorder(BorderFactory.createTitledBorder("P1 Score"));
        scorePanel.add(s1Field);

        JTextField s2Field = new JTextField(8);
        s2Field.setBorder(BorderFactory.createTitledBorder("P2 Score"));
        scorePanel.add(s2Field);

        JTextField wIdField = new JTextField(8);
        wIdField.setBorder(BorderFactory.createTitledBorder("Winner ID"));
        scorePanel.add(wIdField);

        JButton updateBtn = UITheme.createPrimaryButton("Update Score");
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
