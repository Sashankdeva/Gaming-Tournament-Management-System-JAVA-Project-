package com.tournament;

import com.tournament.ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Safe DB migrations for old databases
        try (java.sql.Connection conn = com.tournament.util.DatabaseConnection.getConnection();
                java.sql.Statement stmt = conn.createStatement()) {
            // Convert status ENUM to VARCHAR if needed
            try {
                stmt.execute("ALTER TABLE tournaments MODIFY COLUMN status VARCHAR(20) NOT NULL DEFAULT 'Upcoming'");
            } catch (Exception ignored) {
            }
            // Ensure matches has score columns
            try {
                stmt.execute("ALTER TABLE matches ADD COLUMN participant1_score INT DEFAULT 0");
            } catch (Exception ignored) {
            }
            try {
                stmt.execute("ALTER TABLE matches ADD COLUMN participant2_score INT DEFAULT 0");
            } catch (Exception ignored) {
            }
        } catch (Exception e) {
            System.err.println("Migration check: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            com.tournament.util.UITheme.initLookAndFeel();
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
