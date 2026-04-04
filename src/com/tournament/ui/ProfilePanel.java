package com.tournament.ui;

import com.tournament.dao.PlayerDAO;
import com.tournament.dao.TeamDAO;
import com.tournament.model.Player;
import com.tournament.model.Team;
import com.tournament.model.User;
import com.tournament.util.UITheme;
import com.tournament.util.RankManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProfilePanel extends JPanel {
    private PlayerDAO playerDAO = new PlayerDAO();
    private TeamDAO teamDAO = new TeamDAO();

    public ProfilePanel(MainFrame mainFrame, User currentUser) {
        setLayout(new BorderLayout());

        // --- Header ---
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));

        JLabel titleLabel = new JLabel("Player Profile");
        titleLabel.setFont(UITheme.headerFont);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(titleLabel);

        headerPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JLabel usernameLabel = new JLabel("User ID:  " + currentUser.getUserId());
        usernameLabel.setFont(UITheme.mainFont);
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(usernameLabel);

        JLabel idLabel = new JLabel("User ID:  " + currentUser.getId());
        idLabel.setFont(UITheme.mainFont);
        idLabel.setForeground(UITheme.textMuted);
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(idLabel);

        add(headerPanel, BorderLayout.NORTH);

        // --- Content with split pane ---
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 30, 30));
        // === Register for Game Section ===
        if ("USER".equals(currentUser.getRole())) {
            JPanel registerGamePanel = new JPanel();
            registerGamePanel.setLayout(new BoxLayout(registerGamePanel, BoxLayout.Y_AXIS));
            registerGamePanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder(
                            BorderFactory.createLineBorder(UITheme.bdColor),
                            "Register for a Game",
                            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                            javax.swing.border.TitledBorder.DEFAULT_POSITION,
                            UITheme.boldFont,
                            UITheme.textMuted),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            registerGamePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel regFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            regFields.setAlignmentX(Component.LEFT_ALIGNMENT);

            JComboBox<String> regGameBox = new JComboBox<>();
            regGameBox.addItem("Select Game");
            for (String g : RankManager.getGames())
                regGameBox.addItem(g);
            UITheme.setComboBoxPlaceholder(regGameBox, "Game");
            regFields.add(regGameBox);

            JComboBox<String> regRankBox = new JComboBox<>();
            regRankBox.addItem("Select Rank");
            UITheme.setComboBoxPlaceholder(regRankBox, "Rank");
            regFields.add(regRankBox);

            regGameBox.addActionListener(e -> {
                regRankBox.removeAllItems();
                regRankBox.addItem("Select Rank");
                String selGame = (String) regGameBox.getSelectedItem();
                if (selGame != null && !selGame.equals("Select Game")) {
                    for (String rank : RankManager.getExactRanks(selGame)) {
                        regRankBox.addItem(rank);
                    }
                }
            });

            JButton regBtn = UITheme.createPrimaryButton("Register");
            regBtn.addActionListener(e -> {
                String selGame = (String) regGameBox.getSelectedItem();
                String selRank = (String) regRankBox.getSelectedItem();
                if (selGame == null || selGame.equals("Select Game")) {
                    JOptionPane.showMessageDialog(this, "Please select a game.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (selRank == null || selRank.equals("Select Rank")) {
                    JOptionPane.showMessageDialog(this, "Please select your rank.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (playerDAO.isPlayerRegisteredForGame(currentUser.getId(), selGame)) {
                    JOptionPane.showMessageDialog(this, "You are already registered for " + selGame + ".", "Info",
                            JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                Player newPlayer = new Player(0, currentUser.getUserId(), selGame, selRank);
                newPlayer.setUserId(currentUser.getId());
                playerDAO.addPlayer(newPlayer);
                JOptionPane.showMessageDialog(this, "Registered for " + selGame + " as " + selRank + "!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                // Refresh the profile panel
                mainFrame.refreshPanel("Profile");
            });
            regFields.add(regBtn);

            registerGamePanel.add(regFields);
            contentPanel.add(registerGamePanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        // === Game Stats Section ===
        JLabel gameStatsTitle = new JLabel("Game Statistics");
        gameStatsTitle.setFont(UITheme.boldFont);
        gameStatsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(gameStatsTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        java.util.List<Player> playerGames = playerDAO.getPlayersByUserId(currentUser.getId());

        // Stats summary cards
        if (!playerGames.isEmpty()) {
            int totalGames = playerGames.size();
            int totalPoints = playerGames.stream().mapToInt(Player::getPoints).sum();
            long activeBans = playerGames.stream().filter(Player::isBanned).count();

            JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
            statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            statsRow.add(createStatCard("Games", String.valueOf(totalGames), new Color(100, 180, 255)));
            statsRow.add(createStatCard("Points", String.valueOf(totalPoints), new Color(255, 215, 0)));
            if (activeBans > 0) {
                statsRow.add(createStatCard("Bans", String.valueOf(activeBans), new Color(255, 100, 100)));
            } else {
                statsRow.add(createStatCard("Status", "Clean", new Color(80, 200, 120)));
            }

            java.util.List<Team> userTeams = teamDAO.getTeamsForPlayer(currentUser.getId());
            statsRow.add(createStatCard("Teams", String.valueOf(userTeams.size()), new Color(170, 130, 255)));

            contentPanel.add(statsRow);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        if (!playerGames.isEmpty()) {
            // Check if any game is banned and show a ban notice panel
            boolean hasBan = playerGames.stream().anyMatch(Player::isBanned);
            if (hasBan) {
                JPanel banNoticePanel = new JPanel();
                banNoticePanel.setLayout(new BoxLayout(banNoticePanel, BoxLayout.Y_AXIS));
                banNoticePanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 50, 50), 2),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)));
                banNoticePanel.setBackground(new Color(80, 20, 20));
                banNoticePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel banTitle = new JLabel("[!] ACTIVE BAN NOTICE");
                banTitle.setFont(UITheme.boldFont.deriveFont(Font.BOLD, 16f));
                banTitle.setForeground(new Color(255, 100, 100));
                banTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
                banNoticePanel.add(banTitle);
                banNoticePanel.add(Box.createRigidArea(new Dimension(0, 8)));

                for (Player p : playerGames) {
                    if (p.isBanned()) {
                        String banType = (p.getBanReason() != null && p.getBanReason().startsWith("Team ban:"))
                                ? "TEAM BAN"
                                : "PLAYER BAN";
                        String reason = p.getBanReason() != null ? p.getBanReason() : "No reason provided";
                        // Strip "Team ban: " prefix for cleaner display
                        if (reason.startsWith("Team ban: ")) {
                            reason = reason.substring("Team ban: ".length());
                        }

                        JLabel banLine = new JLabel("• " + p.getGame() + "  |  " + banType + "  |  Reason: " + reason);
                        banLine.setFont(UITheme.mainFont);
                        banLine.setForeground(new Color(255, 180, 180));
                        banLine.setAlignmentX(Component.LEFT_ALIGNMENT);
                        banNoticePanel.add(banLine);
                    }
                }

                contentPanel.add(banNoticePanel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }

            // Build a table showing all game registrations
            javax.swing.table.DefaultTableModel gameStatsModel = new javax.swing.table.DefaultTableModel(
                    new String[] { "Game", "Rank", "Points", "Status" }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Player p : playerGames) {
                String status;
                if (p.isBanned()) {
                    status = (p.getBanReason() != null && p.getBanReason().startsWith("Team ban:"))
                            ? "TEAM BANNED"
                            : "BANNED";
                } else {
                    status = "Active";
                }
                gameStatsModel.addRow(new Object[] {
                        p.getGame(),
                        p.getSkillLevel(),
                        p.getPoints(),
                        status
                });
            }

            JTable gameStatsTable = new JTable(gameStatsModel);
            gameStatsTable.getTableHeader().setReorderingAllowed(false);
            UITheme.centerTableText(gameStatsTable);
            // Game, Rank, Points, Status
            UITheme.setColumnWidths(gameStatsTable, new int[] { 3, 2, 2, 2 });

            JScrollPane gameStatsScroll = new JScrollPane(gameStatsTable);
            gameStatsScroll.setPreferredSize(new Dimension(600, Math.min(180, playerGames.size() * 50 + 50)));
            gameStatsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(gameStatsScroll);
        } else {
            JLabel noPlayerLabel = new JLabel("You are not registered as a player in any game yet.");
            noPlayerLabel.setForeground(UITheme.textMuted);
            noPlayerLabel.setFont(UITheme.mainFont.deriveFont(Font.ITALIC));
            noPlayerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(noPlayerLabel);
        }

        contentPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // === Teams Section ===
        JLabel teamsTitle = new JLabel("My Teams");
        teamsTitle.setFont(UITheme.boldFont);
        teamsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(teamsTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        List<Team> teams = teamDAO.getTeamsForPlayer(currentUser.getId());

        if (teams.isEmpty()) {
            JLabel noTeamsLabel = new JLabel("You are not a member of any team yet.");
            noTeamsLabel.setForeground(UITheme.textMuted);
            noTeamsLabel.setFont(UITheme.mainFont.deriveFont(Font.ITALIC));
            noTeamsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(noTeamsLabel);
        } else {
            DefaultTableModel teamTableModel = new DefaultTableModel(
                    new String[] { "Team ID", "Team Name", "Game", "Wins", "Points" }, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Team t : teams) {
                teamTableModel.addRow(new Object[] {
                        t.getId(), t.getName(), t.getGame(), t.getWins(), t.getPoints()
                });
            }

            JTable teamTable = new JTable(teamTableModel);
            teamTable.getTableHeader().setReorderingAllowed(false);
            UITheme.centerTableText(teamTable);
            // Team ID, Team Name, Game, Wins, Points
            UITheme.setColumnWidths(teamTable, new int[] { 1, 4, 3, 2, 2 });

            JScrollPane teamScroll = new JScrollPane(teamTable);
            teamScroll.setPreferredSize(new Dimension(600, Math.min(200, teams.size() * 50 + 50)));
            teamScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(teamScroll);
        }

        contentPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // === Other Game Standings Section ===
        // Show standings for any other games where the user's teams participate
        JLabel otherGamesTitle = new JLabel("Team Game Standings");
        otherGamesTitle.setFont(UITheme.boldFont);
        otherGamesTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(otherGamesTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        if (!teams.isEmpty()) {
            // Group teams by game and show each game standing
            java.util.Map<String, java.util.List<Team>> teamsByGame = new java.util.LinkedHashMap<>();
            for (Team t : teams) {
                teamsByGame.computeIfAbsent(t.getGame(), k -> new java.util.ArrayList<>()).add(t);
            }

            for (java.util.Map.Entry<String, java.util.List<Team>> entry : teamsByGame.entrySet()) {
                String gameName = entry.getKey();
                java.util.List<Team> gameTeams = entry.getValue();

                JPanel gameSection = new JPanel();
                gameSection.setLayout(new BoxLayout(gameSection, BoxLayout.Y_AXIS));
                gameSection.setAlignmentX(Component.LEFT_ALIGNMENT);
                gameSection.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                BorderFactory.createLineBorder(UITheme.bdColor),
                                gameName,
                                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                                UITheme.boldFont,
                                UITheme.textMuted),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));

                // Show top 10 teams in this game for context
                List<Team> topTeams = teamDAO.getTopTeams(gameName);
                if (!topTeams.isEmpty()) {
                    DefaultTableModel standingsModel = new DefaultTableModel(
                            new String[] { "#", "Team Name", "Wins", "Points", "Status" }, 0) {
                        @Override
                        public boolean isCellEditable(int row, int column) {
                            return false;
                        }
                    };

                    int rank = 1;
                    java.util.Set<Integer> myTeamIds = new java.util.HashSet<>();
                    for (Team gt : gameTeams) {
                        myTeamIds.add(gt.getId());
                    }

                    for (Team top : topTeams) {
                        String teamLabel = top.getName();
                        String status = myTeamIds.contains(top.getId()) ? "★ YOUR TEAM" : "";
                        standingsModel.addRow(new Object[] {
                                rank++, teamLabel, top.getWins(), top.getPoints(), status
                        });
                    }

                    JTable standingsTable = new JTable(standingsModel);
                    standingsTable.getTableHeader().setReorderingAllowed(false);
                    UITheme.centerTableText(standingsTable);
                    // #, Team Name, Wins, Points, Status
                    UITheme.setColumnWidths(standingsTable, new int[] { 1, 4, 2, 2, 2 });

                    JScrollPane standingsScroll = new JScrollPane(standingsTable);
                    standingsScroll.setPreferredSize(new Dimension(550, Math.min(250, topTeams.size() * 50 + 50)));
                    standingsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
                    gameSection.add(standingsScroll);
                } else {
                    JLabel noStandings = new JLabel("No standings available for " + gameName + " yet.");
                    noStandings.setForeground(UITheme.textMuted);
                    gameSection.add(noStandings);
                }

                contentPanel.add(gameSection);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        } else {
            JLabel noOtherGames = new JLabel("Join a team to see game standings.");
            noOtherGames.setForeground(UITheme.textMuted);
            noOtherGames.setFont(UITheme.mainFont.deriveFont(Font.ITALIC));
            noOtherGames.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(noOtherGames);
        }

        JScrollPane contentScroll = new JScrollPane(contentPanel);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(contentScroll, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        card.setBackground(new Color(accentColor.getRed() / 8, accentColor.getGreen() / 8, accentColor.getBlue() / 8));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        titleLbl.setForeground(accentColor);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLbl);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        valueLbl.setForeground(Color.WHITE);
        valueLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(valueLbl);

        return card;
    }

}
