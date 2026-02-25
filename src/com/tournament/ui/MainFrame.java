package com.tournament.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LeaderboardPanel leaderboardPanel;

    public MainFrame() {
        setTitle("Gaming Tournament Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // We will add panels to the CardLayout here
        mainPanel.add(new LoginPanel(this), "Login");
        mainPanel.add(new RegisterPanel(this), "Register");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

    public void redirectToPlayerLeaderboard(String playerName, String game) {
        showPanel("Leaderboard");
        if (leaderboardPanel != null) {
            leaderboardPanel.highlightPlayer(playerName, game);
        }
    }

    public void showTournamentPanel(com.tournament.model.User user) {
        mainPanel.add(new TournamentPanel(this, user), "Tournaments");
        cardLayout.show(mainPanel, "Tournaments");
    }

    public void showMatchPanel(com.tournament.model.User user) {
        mainPanel.add(new MatchPanel(this, user), "Matches");
        cardLayout.show(mainPanel, "Matches");
    }

    public void initDashboard(String role) {
        // Fallback for Admin initialization if needed
        initDashboard(new com.tournament.model.User(-1, "admin", "pass", role));
    }

    public void initDashboard(com.tournament.model.User user) {
        String role = user.getRole();
        mainPanel.add(new DashboardPanel(this, user), "Dashboard");
        if ("ADMIN".equals(role)) {
            mainPanel.add(new ManagePanel(this), "Manage");
        } else {
            mainPanel.add(new MyTeamsPanel(this, user), "My Teams");
        }
        mainPanel.add(new TournamentPanel(this, user), "Tournaments");
        mainPanel.add(new MatchPanel(this, user), "Matches");

        leaderboardPanel = new LeaderboardPanel(this, role);
        mainPanel.add(leaderboardPanel, "Leaderboard");

        showPanel("Dashboard");
    }
}
