package com.tournament.ui;

import com.tournament.dao.TournamentDAO;
import com.tournament.model.Tournament;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TournamentPanel extends JPanel {
    private TournamentDAO dao = new TournamentDAO();
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilterBox;

    private com.tournament.model.User currentUser;

    public TournamentPanel(MainFrame mainFrame, com.tournament.model.User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new FlowLayout());
        formPanel.add(new JLabel("Name:"));
        JTextField nameField = new JTextField(10);
        formPanel.add(nameField);

        formPanel.add(new JLabel("Game:"));
        JTextField gameField = new JTextField(10);
        formPanel.add(gameField);

        formPanel.add(new JLabel("Type:"));
        JComboBox<String> typeBox = new JComboBox<>(new String[] { "Solo", "Team" });
        formPanel.add(typeBox);

        formPanel.add(new JLabel("Min Skill:"));
        JTextField minSkillField = new JTextField(5);
        formPanel.add(minSkillField);

        JButton addBtn = new JButton("Add");
        JButton backBtn = new JButton("Back");
        formPanel.add(addBtn);
        formPanel.add(backBtn);

        if ("ADMIN".equals(currentUser.getRole())) {
            topPanel.add(formPanel, BorderLayout.NORTH);
        } else {
            JPanel joinPanel = new JPanel(new FlowLayout());
            joinPanel.add(new JLabel("Tournament ID:"));
            JTextField tidField = new JTextField(5);
            joinPanel.add(tidField);
            JButton joinBtn = new JButton("Join");
            joinPanel.add(joinBtn);
            joinPanel.add(backBtn);
            topPanel.add(joinPanel, BorderLayout.NORTH);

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
                        if (p.getSkillLevel() >= t.getMinSkillLevel()) {
                            JOptionPane.showMessageDialog(this, "Successfully joined tournament " + t.getName() + "!");
                        } else {
                            JOptionPane.showMessageDialog(this,
                                    "Failed to join: Player skill level (" + p.getSkillLevel()
                                            + ") is below minimum requirement (" + t.getMinSkillLevel() + ").",
                                    "Skill Requirement Not Met", JOptionPane.ERROR_MESSAGE);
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

        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.add(new JLabel("Filter Status:"));
        statusFilterBox = new JComboBox<>(new String[] { "All", "Upcoming", "Ongoing", "Completed" });
        statusFilterBox.addActionListener(e -> loadData());
        filterPanel.add(statusFilterBox);
        topPanel.add(filterPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[] { "ID", "Name", "Game", "Type", "Status", "Min Skill" }, 0);
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        backBtn.addActionListener(e -> mainFrame.showPanel("Dashboard"));
        addBtn.addActionListener(e -> {
            String name = nameField.getText();
            String game = gameField.getText();
            String type = (String) typeBox.getSelectedItem();
            String minSkillStr = minSkillField.getText();
            if (!name.isEmpty() && !game.isEmpty() && !minSkillStr.isEmpty()) {
                try {
                    int minSkillLevel = Integer.parseInt(minSkillStr);
                    dao.addTournament(new Tournament(0, name, game, type, "Upcoming", minSkillLevel));
                    nameField.setText("");
                    gameField.setText("");
                    minSkillField.setText("");
                    loadData();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Min Skill must be a number.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
            }
        });

        loadData();
    } // Closes constructor

    public TournamentPanel(MainFrame mainFrame) {
        this(mainFrame, new com.tournament.model.User(-1, "admin", "pass", "ADMIN"));
    }

    private void loadData() {
        tableModel.setRowCount(0);
        String filter = statusFilterBox != null ? (String) statusFilterBox.getSelectedItem() : "All";
        List<Tournament> tournaments = dao.getAllTournaments();
        for (Tournament t : tournaments) {
            if ("All".equals(filter) || t.getStatus().equals(filter)) {
                tableModel.addRow(new Object[] { t.getId(), t.getName(), t.getGame(), t.getType(), t.getStatus(),
                        t.getMinSkillLevel() });
            }
        }
    }
}
