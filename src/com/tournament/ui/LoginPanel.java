package com.tournament.ui;

import com.tournament.dao.AdminDAO;
import com.tournament.dao.UserDAO;
import com.tournament.model.User;
import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private MainFrame mainFrame;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("Welcome Back!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(new JLabel("Username:"), gbc);
        JTextField usernameField = new JTextField(15);
        gbc.gridx = 1;
        add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Password:"), gbc);
        JPasswordField passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        add(passwordField, gbc);

        JPanel rolePanel = new JPanel(new FlowLayout());
        JRadioButton adminRadio = new JRadioButton("Admin");
        JRadioButton userRadio = new JRadioButton("User", true);
        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(adminRadio);
        roleGroup.add(userRadio);
        rolePanel.add(adminRadio);
        rolePanel.add(userRadio);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(rolePanel, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridy = 4;
        add(buttonPanel, gbc);

        registerButton.addActionListener(e -> mainFrame.showPanel("Register"));

        loginButton.addActionListener(e -> {
            String user = usernameField.getText();
            String pass = new String(passwordField.getPassword());
            boolean authenticated = false;
            String role = adminRadio.isSelected() ? "ADMIN" : "USER";
            User loggedInUser = null;

            if (role.equals("ADMIN")) {
                AdminDAO dao = new AdminDAO();
                UserDAO uDao = new UserDAO();
                if (dao.authenticate(user, pass)) {
                    authenticated = true;
                    // Mock admin user with ID -1
                    loggedInUser = new com.tournament.model.User(-1, user, pass, "ADMIN");
                } else {
                    loggedInUser = uDao.authenticateUser(user, pass, "ADMIN");
                    if (loggedInUser != null)
                        authenticated = true;
                }
            } else {
                UserDAO dao = new UserDAO();
                loggedInUser = dao.authenticateUser(user, pass, "USER");
                if (loggedInUser != null)
                    authenticated = true;
            }

            if (authenticated) {
                // To maintain backward compatibility while supporting User ID passing
                // Add a new method in mainFrame or update the existing one.
                mainFrame.initDashboard(loggedInUser);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
