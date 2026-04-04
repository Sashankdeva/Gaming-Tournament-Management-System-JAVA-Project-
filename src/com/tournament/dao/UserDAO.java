package com.tournament.dao;

import com.tournament.model.User;
import com.tournament.util.SecurityUtils;
import java.sql.*;

public class UserDAO extends BaseDAO {

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUserId(rs.getString("user_id"));
        u.setRole(rs.getString("role"));
        u.setPasskey(rs.getString("passkey"));
        return u;
    }

    public boolean authenticate(String userId, String password) {
        return queryInt("SELECT COUNT(*) FROM users WHERE user_id = ? AND password = ?",
                s -> {
                    s.setString(1, userId);
                    s.setString(2, SecurityUtils.hashPassword(password));
                }) > 0;
    }

    public boolean authenticateByRole(String userId, String password, String role) {
        return queryInt("SELECT COUNT(*) FROM users WHERE user_id = ? AND password = ? AND role = ?",
                s -> {
                    s.setString(1, userId);
                    s.setString(2, SecurityUtils.hashPassword(password));
                    s.setString(3, role);
                }) > 0;
    }

    public User authenticateUser(String userId, String password, String role) {
        return queryOne("SELECT * FROM users WHERE user_id = ? AND password = ? AND role = ?",
                s -> {
                    s.setString(1, userId);
                    s.setString(2, SecurityUtils.hashPassword(password));
                    s.setString(3, role);
                },
                this::mapUser);
    }

    public void registerUser(User user) {
        executeInsert("INSERT INTO users (user_id, password, role, passkey) VALUES (?, ?, ?, ?)",
                s -> {
                    s.setString(1, user.getUserId());
                    s.setString(2, SecurityUtils.hashPassword(user.getPassword()));
                    s.setString(3, user.getRole() != null ? user.getRole() : "USER");
                    s.setString(4, user.getPasskey());
                },
                user::setId);
    }

    public User getUserByUserId(String userId) {
        return queryOne("SELECT * FROM users WHERE user_id = ?", s -> s.setString(1, userId), this::mapUser);
    }

    public boolean isPasskeyTaken(String passkey) {
        return queryInt("SELECT COUNT(*) FROM users WHERE role = 'ADMIN' AND passkey = ?",
                s -> s.setString(1, passkey)) > 0;
    }
}
