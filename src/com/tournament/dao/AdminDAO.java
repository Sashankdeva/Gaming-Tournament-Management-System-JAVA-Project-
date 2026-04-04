package com.tournament.dao;

import com.tournament.util.SecurityUtils;

public class AdminDAO extends BaseDAO {
    public boolean authenticate(String userId, String password) {
        return queryInt("SELECT COUNT(*) FROM admin WHERE user_id = ? AND password = ?",
                s -> {
                    s.setString(1, userId);
                    s.setString(2, SecurityUtils.hashPassword(password));
                }) > 0;
    }
}
