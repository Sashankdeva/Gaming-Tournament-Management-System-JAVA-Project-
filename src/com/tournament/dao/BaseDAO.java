package com.tournament.dao;

import com.tournament.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared base for all DAOs. Eliminates repetitive try-with-resources
 * boilerplate.
 */
public abstract class BaseDAO {

    @FunctionalInterface
    protected interface StatementSetter {
        void set(PreparedStatement s) throws SQLException;
    }

    @FunctionalInterface
    protected interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** Runs an INSERT/UPDATE/DELETE. Returns true on success. */
    protected boolean execute(String sql, StatementSetter setter) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement s = conn.prepareStatement(sql)) {
            setter.set(s);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Runs an INSERT with generated keys; applies generated id to callback. Returns
     * true on success.
     */
    protected boolean executeInsert(String sql, StatementSetter setter, java.util.function.IntConsumer idCallback) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement s = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setter.set(s);
            s.executeUpdate();
            try (ResultSet keys = s.getGeneratedKeys()) {
                if (keys.next() && idCallback != null)
                    idCallback.accept(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Runs a SELECT, maps each row, returns list. */
    protected <T> List<T> queryList(String sql, StatementSetter setter, RowMapper<T> mapper) {
        List<T> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement s = conn.prepareStatement(sql)) {
            if (setter != null)
                setter.set(s);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next())
                    list.add(mapper.map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Runs a SELECT, returns first row mapped or null. */
    protected <T> T queryOne(String sql, StatementSetter setter, RowMapper<T> mapper) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement s = conn.prepareStatement(sql)) {
            if (setter != null)
                setter.set(s);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return mapper.map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Runs a SELECT returning a single int scalar (e.g. COUNT). */
    protected int queryInt(String sql, StatementSetter setter) {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement s = conn.prepareStatement(sql)) {
            if (setter != null)
                setter.set(s);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Runs raw SQL in a given connection (for multi-step transactions). */
    protected void executeInConn(Connection conn, String sql, StatementSetter setter) throws SQLException {
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            setter.set(s);
            s.executeUpdate();
        }
    }
}
