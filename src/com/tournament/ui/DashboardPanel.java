package com.tournament.ui;

import javax.swing.*;
import java.awt.*;
import com.tournament.util.UITheme;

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

        JButton manageBtn = UITheme.createPrimaryButton("Manage Participants");
        JButton tourneyBtn = UITheme
                .createPrimaryButton(role.equals("ADMIN") ? "Manage Tournaments" : "View Tournaments");
        JButton fixtureBtn = UITheme.createPrimaryButton(role.equals("ADMIN") ? "Manage Fixtures" : "View Fixtures");
        JButton myTeamsBtn = UITheme.createPrimaryButton("My Teams");
        JButton leaderboardBtn = UITheme.createPrimaryButton("View Leaderboard");
        JButton logoutBtn = UITheme.createButton("Logout", UITheme.errorColor, new Color(200, 50, 50));

        manageBtn.addActionListener(e -> mainFrame.showPanel("Manage"));
        tourneyBtn.addActionListener(e -> {
            // Re-initialize TournamentPanel with user to show/hide admin controls
            mainFrame.showTournamentPanel(currentUser);
        });
        fixtureBtn.addActionListener(e -> mainFrame.showFixturePanel(currentUser));
        myTeamsBtn.addActionListener(e -> mainFrame.showPanel("My Teams"));
        leaderboardBtn.addActionListener(e -> mainFrame.showPanel("Leaderboard"));
        logoutBtn.addActionListener(e -> mainFrame.showPanel("Login"));

        // Only Admins get the Manage Participants button
        if ("ADMIN".equals(role)) {
            menuPanel.add(manageBtn);
        } else {
            menuPanel.add(myTeamsBtn);
        }

        menuPanel.add(tourneyBtn);
        menuPanel.add(fixtureBtn);
        menuPanel.add(leaderboardBtn);
        menuPanel.add(logoutBtn);

        add(menuPanel, BorderLayout.CENTER);
    }
}
