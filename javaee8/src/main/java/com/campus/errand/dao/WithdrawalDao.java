package com.campus.errand.dao;

import com.campus.errand.entity.Withdrawal;
import com.campus.errand.util.Jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class WithdrawalDao {

    private Withdrawal map(ResultSet rs) throws SQLException {
        Withdrawal w = new Withdrawal();
        w.setId(rs.getLong("id"));
        w.setUserId(rs.getLong("user_id"));
        w.setAmount(rs.getBigDecimal("amount"));
        w.setFee(rs.getBigDecimal("fee"));
        w.setStatus(rs.getString("status"));
        w.setRemark(rs.getString("remark"));
        w.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        if (rs.getTimestamp("handle_time") != null) {
            w.setHandleTime(rs.getTimestamp("handle_time").toLocalDateTime());
        }
        try {
            w.setUsername(rs.getString("username"));
        } catch (SQLException ignored) {
        }
        return w;
    }

    public long insert(Connection conn, long userId, BigDecimal amount, BigDecimal fee) throws SQLException {
        return Jdbc.insert(conn,
                "INSERT INTO withdrawal (user_id, amount, fee, status) VALUES (?, ?, ?, 'PENDING')",
                userId, amount, fee);
    }

    public List<Withdrawal> byUser(Connection conn, long userId) throws SQLException {
        return Jdbc.query(conn, "SELECT * FROM withdrawal WHERE user_id = ? ORDER BY id DESC",
                this::map, userId);
    }

    public List<Withdrawal> listAll(Connection conn, int limit) throws SQLException {
        return Jdbc.query(conn,
                "SELECT w.*, u.nickname AS username FROM withdrawal w "
                        + "JOIN user u ON u.id = w.user_id ORDER BY w.id DESC LIMIT ?",
                this::map, limit);
    }

    public Withdrawal findById(Connection conn, long id) throws SQLException {
        return Jdbc.one(conn, "SELECT * FROM withdrawal WHERE id = ?", this::map, id);
    }

    public int handle(Connection conn, long id, String status, String remark) throws SQLException {
        return Jdbc.update(conn,
                "UPDATE withdrawal SET status = ?, remark = ?, handle_time = NOW() "
                        + "WHERE id = ? AND status = 'PENDING'", status, remark, id);
    }
}
