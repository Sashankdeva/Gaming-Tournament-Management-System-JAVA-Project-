package com.tournament.ui;

import javax.swing.*;
import java.awt.*;
import com.tournament.util.UITheme;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JPanel sidebarPanel;
    private JPanel topBar;
    private JPanel mainArea;
    private LeaderboardPanel leaderboardPanel;
    private com.tournament.model.User currentUser;
    private boolean banNoticeShown = false;
    private JButton activeNavBtn = null;

    public com.tournament.model.User getCurrentUser() {
        return currentUser;
    }

    public MainFrame() {
        initBaseUI();

        // Auto-login

        com.tournament.model.User savedUser = com.tournament.util.SessionManager.loadSession();
        if (savedUser != null) {
            if ("ADMIN".equals(savedUser.getRole())) {
                com.tournament.dao.UserDAO uDao = new com.tournament.dao.UserDAO();
                com.tournament.model.User dbUser = uDao.getUserByUserId(savedUser.getUserId());
                if (dbUser != null && dbUser.getPasskey() != null) {
                    boolean verified = false;
                    while (!verified) {
                        String enteredPasskey = JOptionPane.showInputDialog(this,
                                "Enter your Admin Passkey to continue:",
                                "Admin Verification", JOptionPane.QUESTION_MESSAGE);
                        if (enteredPasskey == null) {
                            // User cancelled — clear session and go to login
                            com.tournament.util.SessionManager.clearSession();
                            showPanel("Login");
                            break;
                        }
                        if (enteredPasskey.trim().equals(dbUser.getPasskey())) {
                            initDashboard(savedUser);
                            verified = true;
                        } else {
                            JOptionPane.showMessageDialog(this,
                                    "Invalid admin passkey! Please try again.",
                                    "Authentication Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    com.tournament.util.SessionManager.clearSession();
                    showPanel("Login");
                }
            } else {
                initDashboard(savedUser);
            }
        } else {
            showPanel("Login");
        }
    }

    public MainFrame(com.tournament.model.User skipLoginUser) {
        initBaseUI();
        initDashboard(skipLoginUser);
    }

    private void initBaseUI() {
        setTitle("GameSphere — Gaming Tournament Dashboard");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        try {
            setIconImage(new ImageIcon("icon.jpg").getImage());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Main layout: sidebar WEST, right area CENTER
        setLayout(new BorderLayout(0, 0));

        // Build sidebar (hidden until login)
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BorderLayout());
        sidebarPanel.setPreferredSize(new Dimension(210, getHeight()));
        sidebarPanel.setBackground(UITheme.bgSidebar);
        sidebarPanel.setVisible(false);
        add(sidebarPanel, BorderLayout.WEST);

        // Right area: TopBar NORTH + content CENTER
        mainArea = new JPanel(new BorderLayout(0, 0));
        add(mainArea, BorderLayout.CENTER);

        // Top bar
        topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.titleBarBg);
        topBar.setPreferredSize(new Dimension(0, 50));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.bdColor));
        topBar.setVisible(false);

        JLabel topTitle = new JLabel("  Gaming Tournament Dashboard", SwingConstants.LEFT);
        topTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topTitle.setForeground(UITheme.textLight);
        topBar.add(topTitle, BorderLayout.CENTER);

        mainArea.add(topBar, BorderLayout.NORTH);

        // Card layout content area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.bgDark);
        mainArea.add(contentPanel, BorderLayout.CENTER);

        // Init login/register
        contentPanel.add(new LoginPanel(this), "Login");
        contentPanel.add(new RegisterPanel(this), "Register");
    }

    public void showPanel(String panelName) {
        if (panelName.equals("Login") || panelName.equals("Register")) {
            sidebarPanel.setVisible(false);
            topBar.setVisible(false);
        } else {
            sidebarPanel.setVisible(true);
            topBar.setVisible(true);
        }
        cardLayout.show(contentPanel, panelName);
    }

    /** Re-creates the named panel with fresh data and navigates to it. */
    public void refreshPanel(String panelName) {
        if ("Profile".equals(panelName) && currentUser != null) {
            // Remove old profile panel and create fresh one
            for (java.awt.Component c : contentPanel.getComponents()) {
                if (c instanceof ProfilePanel) {
                    contentPanel.remove(c);
                    break;
                }
            }
            contentPanel.add(new ProfilePanel(this, currentUser), "Profile");
            contentPanel.revalidate();
            contentPanel.repaint();
        }
        showPanel(panelName);
    }

    public void redirectToPlayerLeaderboard(String playerName, String game) {
        showPanel("Leaderboard");
        if (leaderboardPanel != null) {
            leaderboardPanel.highlightPlayer(playerName, game);
        }
    }

    public void showTournamentPanel(com.tournament.model.User user) {
        contentPanel.add(new TournamentPanel(this, user), "Tournaments");
        showPanel("Tournaments");
    }

    public void showFixturePanel(com.tournament.model.User user) {
        contentPanel.add(new FixturePanel(this, user), "Fixture");
        showPanel("Fixture");
    }

    public void initDashboard(String role) {
        initDashboard(new com.tournament.model.User(-1, "admin", "pass", role));
    }

    public void initDashboard(com.tournament.model.User user) {
        this.currentUser = user;
        String role = user.getRole();
        activeNavBtn = null;

        // ===== BUILD SIDEBAR =====
        sidebarPanel.removeAll();
        sidebarPanel.setBackground(UITheme.bgSidebar);

        // Top section: Logo with painted icon
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.X_AXIS));
        logoPanel.setBackground(UITheme.bgSidebar);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 25, 20));

        // Painted circle icon for logo
        Image logoImg = new ImageIcon("icon.jpg").getImage();
        JPanel logoIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(logoImg, 0, 0, getWidth(), getHeight(), this);
                g2.dispose();
            }
        };
        logoIcon.setOpaque(false);
        logoIcon.setPreferredSize(new Dimension(30, 30));
        logoIcon.setMaximumSize(new Dimension(30, 30));
        logoPanel.add(logoIcon);
        logoPanel.add(Box.createRigidArea(new Dimension(10, 0)));

        JLabel logoText = new JLabel("GameSphere");
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoText.setForeground(UITheme.textLight);
        logoPanel.add(logoText);

        // Nav items panel
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(UITheme.bgSidebar);
        navPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JButton tournamentsBtn = createNavButton("#2563eb", "Tournaments", e -> showTournamentPanel(user));
        JButton fixturesBtn = createNavButton("#d97706", "Fixtures", e -> showFixturePanel(user));
        navPanel.add(tournamentsBtn);
        navPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        navPanel.add(fixturesBtn);
        navPanel.add(Box.createRigidArea(new Dimension(0, 4)));

        if ("ADMIN".equals(role)) {
            contentPanel.add(new ManagePanel(this), "Manage");
            JButton manageBtn = createNavButton("#16a34a", "Manage participants", e -> showPanel("Manage"));
            navPanel.add(manageBtn);
            navPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        JButton leaderboardBtn = createNavButton("#7c3aed", "Leaderboard", e -> showPanel("Leaderboard"));
        navPanel.add(leaderboardBtn);
        navPanel.add(Box.createRigidArea(new Dimension(0, 4)));

        if (!"ADMIN".equals(role)) {
            contentPanel.add(new ProfilePanel(this, user), "Profile");
            JButton profileBtn = createNavButton("#0891b2", "Profile", e -> showPanel("Profile"));
            navPanel.add(profileBtn);
            navPanel.add(Box.createRigidArea(new Dimension(0, 4)));

            // Ban banner
            com.tournament.dao.PlayerDAO banCheckDao = new com.tournament.dao.PlayerDAO();
            java.util.List<com.tournament.model.Player> banCheckPlayers = banCheckDao.getPlayersByUserId(user.getId());
            boolean hasActiveBan = banCheckPlayers.stream().anyMatch(com.tournament.model.Player::isBanned);
            if (hasActiveBan) {
                navPanel.add(Box.createRigidArea(new Dimension(0, 10)));
                JPanel banBanner = new JPanel();
                banBanner.setLayout(new BoxLayout(banBanner, BoxLayout.Y_AXIS));
                banBanner.setBackground(new Color(60, 15, 15));
                banBanner.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 50, 50), 1),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                banBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
                banBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
                banBanner.setMinimumSize(new Dimension(0, 55));
                banBanner.setPreferredSize(new Dimension(Short.MAX_VALUE, 55));

                JLabel banLabel = new JLabel("[!] ACTIVE BAN", SwingConstants.CENTER);
                banLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
                banLabel.setForeground(new Color(255, 100, 100));
                banLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                banBanner.add(banLabel);

                JLabel banSub = new JLabel("View Profile for details", SwingConstants.CENTER);
                banSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                banSub.setForeground(new Color(255, 160, 160));
                banSub.setAlignmentX(Component.CENTER_ALIGNMENT);
                banBanner.add(banSub);

                navPanel.add(banBanner);
            }
        }

        // Bottom section: Settings
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(UITheme.bgSidebar);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 20, 12));

        JButton settingsBtn = createNavButton("#64748b", "Settings", e -> showPanel("Settings"));
        // Force settings button to fill width properly within bottom panel
        settingsBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        bottomPanel.add(settingsBtn);

        // Assemble sidebar
        sidebarPanel.add(logoPanel, BorderLayout.NORTH);

        JPanel centerNav = new JPanel(new BorderLayout());
        centerNav.setBackground(UITheme.bgSidebar);
        centerNav.add(navPanel, BorderLayout.NORTH);
        sidebarPanel.add(centerNav, BorderLayout.CENTER);
        sidebarPanel.add(bottomPanel, BorderLayout.SOUTH);

        // ===== UPDATE TOP BAR =====
        topBar.removeAll();
        topBar.setBackground(UITheme.titleBarBg);

        JLabel topTitle = new JLabel("  Gaming Tournament Dashboard", SwingConstants.LEFT);
        topTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topTitle.setForeground(UITheme.textLight);
        topBar.add(topTitle, BorderLayout.CENTER);

        JLabel avatarLabel = new JLabel("👤 " + (user.getUserId()) + "  ", SwingConstants.RIGHT);
        avatarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        avatarLabel.setForeground(UITheme.textMuted);
        topBar.add(avatarLabel, BorderLayout.EAST);

        // ===== INIT CONTENT PANELS =====
        contentPanel.add(new TournamentPanel(this, user), "Tournaments");
        contentPanel.add(new FixturePanel(this, user), "Fixture");
        leaderboardPanel = new LeaderboardPanel(this, role);
        contentPanel.add(leaderboardPanel, "Leaderboard");
        contentPanel.add(new SettingsPanel(this), "Settings");

        sidebarPanel.revalidate();
        sidebarPanel.repaint();
        topBar.revalidate();
        topBar.repaint();

        showTournamentPanel(user);

        // Set first nav button as active
        if (tournamentsBtn != null) {
            setActiveNav(tournamentsBtn);
        }

        // Ban popup for users
        if (!"ADMIN".equals(role) && !banNoticeShown) {
            banNoticeShown = true;
            com.tournament.dao.PlayerDAO pDao = new com.tournament.dao.PlayerDAO();
            java.util.List<com.tournament.model.Player> userPlayers = pDao.getPlayersByUserId(user.getId());
            StringBuilder banMsg = new StringBuilder();
            for (com.tournament.model.Player p : userPlayers) {
                if (p.isBanned()) {
                    String banType = (p.getBanReason() != null && p.getBanReason().startsWith("Team ban:"))
                            ? "TEAM BAN"
                            : "PLAYER BAN";
                    String reason = p.getBanReason() != null ? p.getBanReason() : "No reason provided";
                    if (reason.startsWith("Team ban: "))
                        reason = reason.substring("Team ban: ".length());
                    banMsg.append("• ").append(p.getGame())
                            .append("  |  ").append(banType)
                            .append("  |  Reason: ").append(reason).append("\n");
                }
            }
            if (banMsg.length() > 0) {
                JOptionPane.showMessageDialog(this,
                        "[!] YOU HAVE ACTIVE BANS\n\n" + banMsg.toString()
                                + "\nYou cannot participate in tournaments for the banned games.",
                        "Ban Notice", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private JButton createNavButton(String dotHex, String text, java.awt.event.ActionListener action) {
        JButton btn = new JButton("<html><font color='" + dotHex + "'>\u25CF</font>  " + text + "</html>");
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(UITheme.textMuted);
        btn.setBackground(UITheme.bgSidebar);
        // These three together force full-width stretch in BoxLayout Y_AXIS
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setMinimumSize(new Dimension(0, 48));
        btn.setPreferredSize(new Dimension(Short.MAX_VALUE, 48));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(new Color(25, 40, 55));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn != activeNavBtn) {
                    btn.setBackground(UITheme.bgSidebar);
                }
            }
        });

        btn.addActionListener(e -> {
            setActiveNav(btn);
            action.actionPerformed(e);
        });

        return btn;
    }

    private void setActiveNav(JButton btn) {
        // Reset old active
        if (activeNavBtn != null) {
            activeNavBtn.setBackground(UITheme.bgSidebar);
            activeNavBtn.setForeground(UITheme.textMuted);
        }
        // Set new active
        activeNavBtn = btn;
        btn.setBackground(new Color(30, 45, 65));
        btn.setForeground(Color.WHITE);
    }
}
