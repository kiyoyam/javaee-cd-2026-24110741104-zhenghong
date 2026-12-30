package com.campus.errand.dao;

import com.campus.errand.entity.Settlement;
import com.campus.errand.util.Jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SettlementDao {

    private Settlement map(ResultSet rs) throws SQLException {
        Settlement s = new Settlement();
        s.setId(rs.getLong("id"));
        s.setTaskId(rs.getLong("task_id"));
        s.setPublisherId(rs.getLong("publisher_id"));
        long runnerId = rs.getLong("runner_id");
        s.setRunnerId(rs.wasNull() ? null : runnerId);
        s.setAmount(rs.getBigDecimal("amount"));
        s.setType(rs.getString("type"));
        s.setRemark(rs.getString("remark"));
        s.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        try {
            s.setTaskTitle(rs.getString("task_title"));
        } catch (SQLException ignored) {
        }
        return s;
    }

    public long insert(Connection conn, long taskId, long orderId, long publisherId, Long runnerId,
                       BigDecimal amount, String type, String remark) throws SQLException {
        return Jdbc.insert(conn,
                "INSERT INTO settlement (task_id, order_id, publisher_id, runner_id, amount, type, remark) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                taskId, orderId, publisherId, runnerId, amount, type, remark);
    }

    public List<Settlement> byUser(Connection conn, long userId, int limit) throws SQLException {
        return Jdbc.query(conn,
                "SELECT s.*, t.title AS task_title FROM settlement s "
                        + "LEFT JOIN task t ON t.id = s.task_id "
                        + "WHERE s.publisher_id = ? OR s.runner_id = ? ORDER BY s.id DESC LIMIT ?",
                this::map, userId, userId, limit);
    }

    public BigDecimal income(Connection conn, long runnerId) throws SQLException {
        BigDecimal value = Jdbc.one(conn,
                "SELECT IFNULL(SUM(amount),0) FROM settlement WHERE runner_id = ? AND type = 'TASK'",
                rs -> rs.getBigDecimal(1), runnerId);
        return value == null ? BigDecimal.ZERO : value;
    }

    public List<Settlement> listAll(Connection conn, int limit) throws SQLException {
        return Jdbc.query(conn,
                "SELECT s.*, t.title AS task_title FROM settlement s "
                        + "LEFT JOIN task t ON t.id = s.task_id ORDER BY s.id DESC LIMIT ?",
                this::map, limit);
    }
}
