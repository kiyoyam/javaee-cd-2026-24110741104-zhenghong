package com.campus.errand.dao;

import com.campus.errand.entity.User;
import com.campus.errand.util.Jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class UserDao {

    private static final String COLS =
            "id, username, nickname, role, balance, frozen_balance, rating, rating_count, status";

    private User map(java.sql.ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setNickname(rs.getString("nickname"));
        u.setRole(rs.getString("role"));
        u.setBalance(rs.getBigDecimal("balance"));
        u.setFrozenBalance(rs.getBigDecimal("frozen_balance"));
        u.setRating(rs.getBigDecimal("rating"));
        u.setRatingCount(rs.getInt("rating_count"));
        u.setStatus(rs.getInt("status"));
        return u;
    }

    public User findByUsername(Connection conn, String username) throws SQLException {
        return Jdbc.one(conn, "SELECT " + COLS + ", password FROM user WHERE username = ?",
                rs -> {
                    User u = map(rs);
                    u.setPasswordHash(rs.getString("password"));
                    return u;
                }, username);
    }

    public User findById(Connection conn, long id) throws SQLException {
        return Jdbc.one(conn, "SELECT " + COLS + " FROM user WHERE id = ?", this::map, id);
    }

    public List<User> listAll(Connection conn) throws SQLException {
        return Jdbc.query(conn, "SELECT " + COLS + " FROM user ORDER BY id", this::map);
    }

    public long insert(Connection conn, String username, String hash, String nickname, String phone)
            throws SQLException {
        return Jdbc.insert(conn,
                "INSERT INTO user (username, password, nickname, phone, role, balance) "
                        + "VALUES (?, ?, ?, ?, 'STUDENT', 100.00)",
                username, hash, nickname, phone);
    }

    public int addBalance(Connection conn, long id, BigDecimal delta) throws SQLException {
        return Jdbc.update(conn, "UPDATE user SET balance = balance + ? WHERE id = ?", delta, id);
    }

    public int addFrozen(Connection conn, long id, BigDecimal delta) throws SQLException {
        return Jdbc.update(conn, "UPDATE user SET frozen_balance = frozen_balance + ? WHERE id = ?",
                delta, id);
    }

    public int updateRating(Connection conn, long id, BigDecimal rating, int count) throws SQLException {
        return Jdbc.update(conn, "UPDATE user SET rating = ?, rating_count = ? WHERE id = ?",
                rating, count, id);
    }

    public int setRole(Connection conn, long id, String role) throws SQLException {
        return Jdbc.update(conn, "UPDATE user SET role = ? WHERE id = ?", role, id);
    }

    public int setStatus(Connection conn, long id, int status) throws SQLException {
        return Jdbc.update(conn, "UPDATE user SET status = ? WHERE id = ?", status, id);
    }
}
