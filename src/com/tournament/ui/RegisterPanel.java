package com.tournament.ui;

import com.tournament.dao.UserDAO;
import com.tournament.model.User;
import com.tournament.util.UITheme;
import javax.swing.*;
import java.awt.*;

public class RegisterPanel extends JPanel {
    private static final String ADMIN_BASE_KEY = "8940";
    private MainFrame mainFrame;

    public RegisterPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.bgDark);

        JPanel centerContainer = new JPanel(new GridBagLayout());
        centerContainer.setBackground(UITheme.bgDark);

        // Card with rounded look
        JPanel cardOuter = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Glossy gradient for main register card
                Color lighterBg = new Color(
                        Math.min(255, UITheme.bgPanel.getRed() + 20),
                        Math.min(255, UITheme.bgPanel.getGreen() + 20),
                        Math.min(255, UITheme.bgPanel.getBlue() + 20));
                GradientPaint cardGradient = new GradientPaint(0, 0, lighterBg, 0, getHeight(), UITheme.bgDark);
                g2.setPaint(cardGradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // Outer highlight border
                g2.setColor(new Color(255, 255, 255, 15));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        cardOuter.setOpaque(false);
        cardOuter.setLayout(new BorderLayout());
        cardOuter.setBorder(BorderFactory.createEmptyBorder(35, 50, 35, 50));
        cardOuter.setPreferredSize(new Dimension(440, 600));

        // GridBag for precise alignment
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        int row = 0;

        // Title
        JLabel titleLabel = new JLabel("Create Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(UITheme.textLight);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(titleLabel, gbc);

        // Subtitle
        JLabel subLabel = new JLabel("Sign up to join the tournaments", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(subLabel, gbc);

        // Error label
        JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(UITheme.errorColor);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(errorLabel, gbc);

        // Username label
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(userLabel, gbc);

        // Username field
        JTextField usernameField = UITheme.createTextField("Choose a username");
        usernameField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 3, 0);
        card.add(usernameField, gbc);

        // Username hint
        JLabel userHint = new JLabel("Min 3 characters, letters, numbers & underscore only");
        userHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        userHint.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(userHint, gbc);

        // Password label
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passLabel.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(passLabel, gbc);

        // Password field
        JPasswordField passwordField = UITheme.createPasswordField("Choose a password");
        passwordField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 3, 0);
        card.add(passwordField, gbc);

        // Password hint
        JLabel passHint = new JLabel("Min 6 characters, must contain a letter and a number");
        passHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        passHint.setForeground(UITheme.textMuted);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(passHint, gbc);

        // Admin-only fields panel (appears before role selector)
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

        // Admin-only fields panel
        JPanel adminFieldsPanel = new JPanel(new GridBagLayout());
        adminFieldsPanel.setOpaque(false);
        GridBagConstraints agbc = new GridBagConstraints();
        agbc.gridx = 0;
        agbc.fill = GridBagConstraints.HORIZONTAL;
        agbc.weightx = 1.0;
        int arow = 0;

        JLabel bkLabel = new JLabel("Base Key");
        bkLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bkLabel.setForeground(UITheme.textMuted);
        agbc.gridy = arow++;
        agbc.insets = new Insets(0, 0, 4, 0);
        adminFieldsPanel.add(bkLabel, agbc);

        JPasswordField baseKeyField = UITheme.createPasswordField("Enter base key");
        baseKeyField.setPreferredSize(new Dimension(0, 42));
        agbc.gridy = arow++;
        agbc.insets = new Insets(0, 0, 8, 0);
        adminFieldsPanel.add(baseKeyField, agbc);

        JLabel pkLabel = new JLabel("Set Passkey (max 4 alphanumeric)");
        pkLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pkLabel.setForeground(UITheme.textMuted);
        agbc.gridy = arow++;
        agbc.insets = new Insets(0, 0, 4, 0);
        adminFieldsPanel.add(pkLabel, agbc);

        JTextField passkeyField = UITheme.createTextField("e.g. AB12");
        passkeyField.setPreferredSize(new Dimension(0, 42));
        agbc.gridy = arow++;
        agbc.insets = new Insets(0, 0, 0, 0);
        adminFieldsPanel.add(passkeyField, agbc);

        adminFieldsPanel.setVisible(false);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(adminFieldsPanel, gbc);

        adminRadio.addActionListener(e -> adminFieldsPanel.setVisible(true));
        userRadio.addActionListener(e -> adminFieldsPanel.setVisible(false));

        // Role selector (below admin fields)
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        rolePanel.setOpaque(false);
        rolePanel.add(adminRadio);
        rolePanel.add(userRadio);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(rolePanel, gbc);

        // Register button
        JButton registerButton = UITheme.createPrimaryButton("Register");
        registerButton.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(registerButton, gbc);

        // Back button
        JButton backButton = UITheme.createButton("Already have an account? Login", UITheme.bgPanel,
                new Color(40, 55, 70));
        backButton.setForeground(UITheme.primaryColor);
        backButton.setPreferredSize(new Dimension(0, 38));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(backButton, gbc);

        cardOuter.add(card, BorderLayout.CENTER);
        centerContainer.add(cardOuter);
        add(centerContainer, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> card.requestFocusInWindow());

        backButton.addActionListener(e -> mainFrame.showPanel("Login"));

        registerButton.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());
            String role = adminRadio.isSelected() ? "ADMIN" : "USER";

            if (user.isEmpty()) {
                errorLabel.setText("Username is required");
                return;
            }
            if (user.length() < 3) {
                errorLabel.setText("Username must be at least 3 characters");
                return;
            }
            if (!user.matches("[a-zA-Z0-9_]+")) {
                errorLabel.setText("Username: letters, numbers, underscore only");
                return;
            }
            if (pass.isEmpty()) {
                errorLabel.setText("Password is required");
                return;
            }
            if (pass.length() < 6) {
                errorLabel.setText("Password must be at least 6 characters");
                return;
            }
            if (!pass.matches(".*[a-zA-Z].*") || !pass.matches(".*[0-9].*")) {
                errorLabel.setText("Password must have both letters and numbers");
                return;
            }
            errorLabel.setText(" ");

            String passkey = null;
            UserDAO dao = new UserDAO();

            if ("ADMIN".equals(role)) {
                String baseKey = new String(baseKeyField.getPassword()).trim();
                if (!ADMIN_BASE_KEY.equals(baseKey)) {
                    errorLabel.setText("Invalid base key!");
                    return;
                }
                passkey = passkeyField.getText().trim();
                if (passkey.isEmpty() || passkey.length() > 4) {
                    errorLabel.setText("Passkey must be 1-4 alphanumeric chars");
                    return;
                }
                if (!passkey.matches("[a-zA-Z0-9]+")) {
                    errorLabel.setText("Passkey: letters and numbers only");
                    return;
                }
                if (dao.isPasskeyTaken(passkey)) {
                    errorLabel.setText("Passkey already taken, choose another");
                    return;
                }
            }

            if (dao.getUserByUsername(user) != null) {
                errorLabel.setText("Username '" + user + "' is already taken");
                return;
            }

            User newUser = new User(0, user, pass, role);
            newUser.setPasskey(passkey);
            dao.registerUser(newUser);

            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            usernameField.setText("");
            passwordField.setText("");
            baseKeyField.setText("");
            passkeyField.setText("");
            mainFrame.showPanel("Login");
        });
    }
}
