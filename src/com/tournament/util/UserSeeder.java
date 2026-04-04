package com.tournament.util;

import com.tournament.dao.UserDAO;
import com.tournament.model.User;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Seeds the database with 30 random USER accounts.
 * Run this class directly to insert the accounts.
 * After running, the generated IDs and plain-text passwords are printed to
 * console.
 */
public class UserSeeder {

    // 30 accounts: {username, plainPassword}
    private static final String[][] ACCOUNTS = {
            { "AceStrike", "Xtq7#mPz" },
            { "BlazeCrafter", "K9w!dRn2" },
            { "CyberVortex", "pL3$jWs8" },
            { "DarkPulse", "nQ5@yHm4" },
            { "EchoWarden", "vR7&cBk1" },
            { "FrostPeak", "gT2#oMx9" },
            { "GlitchMaster", "fU6!pNy3" },
            { "HyperBlade", "sW8@kZv5" },
            { "IonDrifter", "hJ4#tGq7" },
            { "JoltRaider", "bN1$eXm6" },
            { "KineticRush", "mZ9!rDw2" },
            { "LunarSerpent", "cQ5@jPk8" },
            { "MirageKnight", "xV7&oLn4" },
            { "NebulaCraft", "yT3#fBq1" },
            { "OmegaForce", "dR8!mHx5" },
            { "PhantomCoil", "uS2@wZv9" },
            { "QuantumFang", "lK6#nGy3" },
            { "RiftWarden", "pJ4$cTm7" },
            { "SolarProwler", "gX1!kNq5" },
            { "ThermalFox", "bM9@jRw2" },
            { "UltraShard", "oZ7#vDs8" },
            { "VoidHarvest", "hQ3$yLp4" },
            { "WarpClash", "eT6!fKv1" },
            { "XenonDrift", "aR5@mBx9" },
            { "YellowSerpent", "wN2#qGy6" },
            { "ZenithPulse", "vD8!cJm3" },
            { "AlphaReaper", "iS4$bFq7" },
            { "BetaSpectre", "tL1@nXw5" },
            { "CrystalGlitch", "kO9#oZv2" },
            { "DeltaWraith", "qH6!wRp8" },
    };

    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();

        System.out.println("=== Inserting 30 Random User Accounts ===\n");
        System.out.printf("%-5s  %-20s  %-15s%n", "ID", "Username", "Password");
        System.out.println("-".repeat(45));

        for (String[] account : ACCOUNTS) {
            String username = account[0];
            String password = account[1];

            // Check if user ID already exists to avoid duplicates
            User existing = userDAO.getUserByUserId(username);
            if (existing != null) {
                System.out.printf("%-5s  %-20s  %-15s  (SKIPPED - already exists)%n",
                        existing.getId(), username, password);
                continue;
            }

            User user = new User();
            user.setUserId(username);
            user.setPassword(password); // UserDAO.registerUser hashes this via SecurityUtils
            user.setRole("USER");
            user.setPasskey(null);

            userDAO.registerUser(user);

            System.out.printf("%-5d  %-20s  %-15s%n", user.getId(), username, password);
        }

        System.out.println("\n=== Done! Verifying counts ===");
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'USER'")) {
            if (rs.next()) {
                System.out.println("Total USER accounts in DB: " + rs.getInt(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
