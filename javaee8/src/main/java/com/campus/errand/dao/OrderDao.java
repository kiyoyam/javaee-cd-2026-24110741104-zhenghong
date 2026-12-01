package com.campus.errand.dao;

import com.campus.errand.entity.Order;
import com.campus.errand.util.Jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class OrderDao {

    private Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setTaskId(rs.getLong("task_id"));
        o.setPublisherId(rs.getLong("publisher_id"));
        o.setRunnerId(rs.getLong("runner_id"));
        o.setReward(rs.getBigDecimal("reward"));
        o.setStatus(rs.getString("status"));
        o.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        if (rs.getTimestamp("complete_time") != null) {
            o.setCompleteTime(rs.getTimestamp("complete_time").toLocalDateTime());
        }
        try {
            o.setTaskTitle(rs.getString("task_title"));
        } catch (SQLException ignored) {
        }
        return o;
    }

    public long insert(Connection conn, long taskId, long publisherId, long runnerId,
                       java.math.BigDecimal reward) throws SQLException {
        return Jdbc.insert(conn,
                "INSERT INTO errand_order (task_id, publisher_id, runner_id, reward, status) "
                        + "VALUES (?, ?, ?, ?, 'ACCEPTED')",
                taskId, publisherId, runnerId, reward);
    }

    public Order findByTask(Connection conn, long taskId) throws SQLException {
        return Jdbc.one(conn, "SELECT * FROM errand_order WHERE task_id = ?", this::map, taskId);
    }

    public int updateStatus(Connection conn, long taskId, String status) throws SQLException {
        return Jdbc.update(conn, "UPDATE errand_order SET status = ? WHERE task_id = ?", status, taskId);
    }

    public int complete(Connection conn, long taskId) throws SQLException {
        return Jdbc.update(conn,
                "UPDATE errand_order SET status = 'COMPLETED', complete_time = NOW() WHERE task_id = ?",
                taskId);
    }

    public List<Order> byRunner(Connection conn, long runnerId, int limit) throws SQLException {
        return Jdbc.query(conn,
                "SELECT o.*, t.title AS task_title FROM errand_order o "
                        + "JOIN task t ON t.id = o.task_id WHERE o.runner_id = ? "
                        + "ORDER BY o.id DESC LIMIT ?", this::map, runnerId, limit);
    }
}
