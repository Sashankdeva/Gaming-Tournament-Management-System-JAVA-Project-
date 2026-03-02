package com.tournament.util;

import com.tournament.model.User;
import java.io.*;
import java.util.Properties;

/**
 * Persists user session to a local file so the app can auto-login on restart.
 */
public class SessionManager {
    private static final String SESSION_FILE = "session.properties";

    /**
     * Save the logged-in user's session.
     */
    public static void saveSession(User user) {
        Properties props = new Properties();
        props.setProperty("id", String.valueOf(user.getId()));
        props.setProperty("username", user.getUsername());
        props.setProperty("role", user.getRole());
        try (FileOutputStream fos = new FileOutputStream(SESSION_FILE)) {
            props.store(fos, "User Session");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Load a saved session, or return null if none exists.
     */
    public static User loadSession() {
        File file = new File(SESSION_FILE);
        if (!file.exists())
            return null;

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
            int id = Integer.parseInt(props.getProperty("id", "-1"));
            String username = props.getProperty("username");
            String role = props.getProperty("role");
            if (id > 0 && username != null && role != null) {
                return new User(id, username, "", role);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Clear the saved session (on logout).
     */
    public static void clearSession() {
        File file = new File(SESSION_FILE);
        if (file.exists()) {
            file.delete();
        }
    }
}
