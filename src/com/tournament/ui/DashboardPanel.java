package com.tournament.ui;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private com.tournament.model.User currentUser;

    public DashboardPanel(MainFrame mainFrame, com.tournament.model.User user) {
        this.currentUser = user;
        String role = user.getRole();
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        add(titleLabel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JButton manageBtn = new JButton("Manage Participants");
        JButton tourneyBtn = new JButton(role.equals("ADMIN") ? "Manage Tournaments" : "View Tournaments");
        JButton matchBtn = new JButton(role.equals("ADMIN") ? "Manage Matches" : "View Matches");
        JButton myTeamsBtn = new JButton("My Teams");
        JButton leaderboardBtn = new JButton("View Leaderboard");
        JButton logoutBtn = new JButton("Logout");

        manageBtn.addActionListener(e -> mainFrame.showPanel("Manage"));
        tourneyBtn.addActionListener(e -> {
            // Re-initialize TournamentPanel with user to show/hide admin controls
            mainFrame.showTournamentPanel(currentUser);
        });
        matchBtn.addActionListener(e -> mainFrame.showPanel("Matches"));
        myTeamsBtn.addActionListener(e -> mainFrame.showPanel("My Teams"));
        leaderboardBtn.addActionListener(e -> mainFrame.showPanel("Leaderboard"));
        logoutBtn.addActionListener(e -> mainFrame.showPanel("Login"));

        // Only Admins get the unified Manage Participants button
        if ("ADMIN".equals(role)) {
            menuPanel.add(manageBtn);
        } else {
            menuPanel.add(myTeamsBtn);
        }

        menuPanel.add(tourneyBtn);
        menuPanel.add(matchBtn);
        menuPanel.add(leaderboardBtn);
        menuPanel.add(logoutBtn);

        add(menuPanel, BorderLayout.CENTER);
    }
}
