package com.tournament.ui;

import javax.swing.*;
import java.awt.*;
import com.tournament.util.UITheme;
import com.tournament.util.SessionManager;

public class SettingsPanel extends JPanel {
    private MainFrame mainFrame;

    public SettingsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.bgDark);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.bgDark);
        JLabel titleLbl = new JLabel("Settings");
        titleLbl.setFont(UITheme.titleFont);
        titleLbl.setForeground(UITheme.textLight);
        headerPanel.add(titleLbl, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UITheme.bgPanel);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.bdColor, 1),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)));

        // Theme Toggle
        JLabel themeLbl = new JLabel("Appearance");
        themeLbl.setFont(UITheme.headerFont);
        themeLbl.setForeground(UITheme.textLight);
        themeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(themeLbl);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton themeToggleBtn = UITheme
                .createPrimaryButton(UITheme.isDarkMode ? "Switch to White Mode" : "Switch to Dark Mode");
        themeToggleBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        themeToggleBtn.addActionListener(e -> {
            UITheme.toggleTheme();
            mainFrame.dispose();
            MainFrame newFrame = new MainFrame(mainFrame.getCurrentUser());
            newFrame.setVisible(true);
        });
        contentPanel.add(themeToggleBtn);

        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Account / Session
        JLabel accountLbl = new JLabel("Account");
        accountLbl.setFont(UITheme.headerFont);
        accountLbl.setForeground(UITheme.textLight);
        accountLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(accountLbl);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton logoutBtn = UITheme.createButton("Logout", UITheme.errorColor, new Color(220, 38, 38));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            SessionManager.clearSession();
            mainFrame.dispose();
            MainFrame newFrame = new MainFrame();
            newFrame.setVisible(true);
        });
        contentPanel.add(logoutBtn);

        // Wrap to prevent stretching
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.setBackground(UITheme.bgDark);
        wrapper.add(contentPanel);

        add(wrapper, BorderLayout.CENTER);
    }
}
