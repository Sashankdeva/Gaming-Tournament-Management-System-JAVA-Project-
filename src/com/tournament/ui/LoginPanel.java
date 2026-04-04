package com.tournament.ui;

import com.tournament.dao.AdminDAO;
import com.tournament.dao.UserDAO;
import com.tournament.model.User;
import com.tournament.util.UITheme;
import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private MainFrame mainFrame;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.bgDark);

        JPanel centerContainer = new JPanel(new GridBagLayout());
        centerContainer.setBackground(UITheme.bgDark);

        // Card panel with rounded look
        JPanel cardOuter = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Flat solid card background
                g2.setColor(UITheme.bgPanel);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // Subtle border
                g2.setColor(UITheme.bdColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        cardOuter.setOpaque(false);
        cardOuter.setLayout(new BorderLayout());
        cardOuter.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        cardOuter.setPreferredSize(new Dimension(420, 520));

        // Inner content with GridBag for precise alignment
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);

        int row = 0;

        // Logo (centered)
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        logoRow.setOpaque(false);
        Image logoImg = new ImageIcon("icon.jpg").getImage();
        JPanel logoCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(logoImg, 0, 0, getWidth(), getHeight(), this);
                g2.dispose();
            }
        };
        logoCircle.setOpaque(false);
        logoCircle.setPreferredSize(new Dimension(32, 32));
        logoRow.add(logoCircle);
        JLabel logoLabel = new JLabel("GameSphere");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoLabel.setForeground(UITheme.textLight);
        logoRow.add(logoLabel);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(logoRow, gbc);

        // Title
        JLabel titleLabel = new JLabel("Welcome Back", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(UITheme.textLight);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(titleLabel, gbc);

        // Subtitle
        JLabel subLabel = new JLabel("Login to manage your tournaments", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(subLabel, gbc);

        // Error label
        JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(UITheme.errorColor);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(errorLabel, gbc);

        // User ID label
        JLabel userLabel = new JLabel("User ID");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(userLabel, gbc);

        // Username field
        JTextField usernameField = UITheme.createTextField("Enter your User ID");
        usernameField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(usernameField, gbc);

        // Password label
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passLabel.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(passLabel, gbc);

        // Password field
        JPasswordField passwordField = UITheme.createPasswordField("Enter your password");
        passwordField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(passwordField, gbc);

        // Role selection
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        rolePanel.setOpaque(false);
        JRadioButton adminRadio = new JRadioButton("Admin");
        adminRadio.setForeground(UITheme.textLight);
        adminRadio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        adminRadio.setOpaque(false);
        JRadioButton userRadio = new JRadioButton("User", true);
        userRadio.setForeground(UITheme.textLight);
        userRadio.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userRadio.setOpaque(false);
        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(adminRadio);
        roleGroup.add(userRadio);
        rolePanel.add(adminRadio);
        rolePanel.add(userRadio);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(rolePanel, gbc);

        // Login button
        JButton loginButton = UITheme.createPrimaryButton("Login");
        loginButton.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(loginButton, gbc);

        // Register link
        JButton registerButton = UITheme.createButton("Create an account", UITheme.bgPanel, new Color(40, 55, 70));
        registerButton.setForeground(UITheme.primaryColor);
        registerButton.setPreferredSize(new Dimension(0, 38));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(registerButton, gbc);

        cardOuter.add(card, BorderLayout.CENTER);
        centerContainer.add(cardOuter);
        add(centerContainer, BorderLayout.CENTER);

        // Focus card so username placeholder shows
        SwingUtilities.invokeLater(() -> card.requestFocusInWindow());

        registerButton.addActionListener(e -> mainFrame.showPanel("Register"));

        loginButton.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());

            if (user.isEmpty()) {
                errorLabel.setText("User ID is required");
                return;
            }
            if (user.length() < 3) {
                errorLabel.setText("User ID must be at least 3 characters");
                return;
            }
            if (pass.isEmpty()) {
                errorLabel.setText("Password is required");
                return;
            }
            if (pass.length() < 4) {
                errorLabel.setText("Password must be at least 4 characters");
                return;
            }
            errorLabel.setText(" ");

            boolean authenticated = false;
            String role = adminRadio.isSelected() ? "ADMIN" : "USER";
            User loggedInUser = null;

            if (role.equals("ADMIN")) {
                AdminDAO dao = new AdminDAO();
                UserDAO uDao = new UserDAO();
                if (dao.authenticate(user, pass)) {
                    // Legacy admin row authenticated — look up full user record (with passkey)
                    // from the users table so the passkey prompt works correctly.
                    loggedInUser = uDao.getUserByUserId(user);
                    if (loggedInUser == null) {
                        // Fallback: admin table exists but no matching users row.
                        // Create a minimal User so the dashboard can open.
                        loggedInUser = new User(-1, user, pass, "ADMIN");
                    }
                    authenticated = true;
                } else {
                    loggedInUser = uDao.authenticateUser(user, pass, "ADMIN");
                    if (loggedInUser != null)
                        authenticated = true;
                }
                if (authenticated && loggedInUser != null) {
                    String storedPasskey = loggedInUser.getPasskey();
                    if (storedPasskey != null) {
                        // Passkey set — require it
                        String enteredPasskey = JOptionPane.showInputDialog(this,
                                "Enter your Admin Passkey (4 chars):",
                                "Admin Verification", JOptionPane.QUESTION_MESSAGE);
                        if (enteredPasskey == null)
                            return;
                        if (storedPasskey.equals(enteredPasskey.trim())) {
                            com.tournament.util.SessionManager.saveSession(loggedInUser);
                            mainFrame.initDashboard(loggedInUser);
                        } else {
                            errorLabel.setText("Invalid admin passkey!");
                        }
                    } else {
                        // No passkey configured (pure legacy admin) — log in directly
                        com.tournament.util.SessionManager.saveSession(loggedInUser);
                        mainFrame.initDashboard(loggedInUser);
                    }
                } else {
                    errorLabel.setText("Invalid User ID or password");
                }
            } else {
                UserDAO dao = new UserDAO();
                loggedInUser = dao.authenticateUser(user, pass, "USER");
                if (loggedInUser != null) {
                    com.tournament.util.SessionManager.saveSession(loggedInUser);
                    mainFrame.initDashboard(loggedInUser);
                } else {
                    errorLabel.setText("Invalid User ID or password");
                }
            }
        });
    }
}
