package com.campus.errand.dao;

import com.campus.errand.entity.Task;
import com.campus.errand.util.Jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TaskDao {

    private Task map(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getLong("id"));
        t.setPublisherId(rs.getLong("publisher_id"));
        long runnerId = rs.getLong("runner_id");
        t.setRunnerId(rs.wasNull() ? null : runnerId);
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setCategory(rs.getString("category"));
        t.setReward(rs.getBigDecimal("reward"));
        t.setPickupAddress(rs.getString("pickup_address"));
        t.setDeliveryAddress(rs.getString("delivery_address"));
        Timestamp deadline = rs.getTimestamp("deadline");
        t.setDeadline(deadline == null ? null : deadline.toLocalDateTime());
        t.setStatus(rs.getString("status"));
        t.setCancelReason(rs.getString("cancel_reason"));
        Timestamp create = rs.getTimestamp("create_time");
        t.setCreateTime(create == null ? null : create.toLocalDateTime());
        Timestamp complete = rs.getTimestamp("complete_time");
        t.setCompleteTime(complete == null ? null : complete.toLocalDateTime());
        try {
            t.setPublisherName(rs.getString("publisher_name"));
            t.setRunnerName(rs.getString("runner_name"));
        } catch (SQLException ignored) {
            // 查询未关联用户时忽略
        }
        return t;
    }

    private static final String SELECT =
            "SELECT t.*, pu.nickname AS publisher_name, ru.nickname AS runner_name "
          + "FROM task t JOIN user pu ON pu.id = t.publisher_id "
          + "LEFT JOIN user ru ON ru.id = t.runner_id ";

    public long insert(Connection conn, Task t) throws SQLException {
        return Jdbc.insert(conn,
                "INSERT INTO task (publisher_id, title, description, category, reward, "
                        + "pickup_address, delivery_address, deadline, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')",
                t.getPublisherId(), t.getTitle(), t.getDescription(), t.getCategory(),
                t.getReward(), t.getPickupAddress(), t.getDeliveryAddress(),
                t.getDeadline() == null ? null : Timestamp.valueOf(t.getDeadline()));
    }

    public Task findById(Connection conn, long id) throws SQLException {
        return Jdbc.one(conn, SELECT + "WHERE t.id = ?", this::map, id);
    }

    public List<Task> query(Connection conn, String keyword, String category, String status,
                            String sort, int limit, int offset) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1 ");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (t.title LIKE ? OR t.description LIKE ?) ");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        if (category != null && !category.isEmpty()) {
            sql.append("AND t.category = ? ");
            args.add(category);
        }
        if (status != null && !status.isEmpty()) {
            sql.append("AND t.status = ? ");
            args.add(status);
        }
        // “即将截止”默认只排尚未接单的开放任务；显式状态筛选时尊重筛选条件
        if ("deadline".equals(sort) && (status == null || status.isEmpty())) {
            sql.append("AND t.status = 'PENDING' ");
        }
        if ("reward".equals(sort)) {
            sql.append("ORDER BY t.reward DESC, t.id DESC ");
        } else if ("deadline".equals(sort)) {
            sql.append("ORDER BY t.deadline ASC, t.id DESC ");
        } else {
            sql.append("ORDER BY t.id DESC ");
        }
        sql.append("LIMIT ? OFFSET ?");
        args.add(limit);
        args.add(offset);
        return Jdbc.query(conn, sql.toString(), this::map, args.toArray());
    }

    public long count(Connection conn, String keyword, String category, String status, String sort)
            throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM task t WHERE 1 = 1 ");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (t.title LIKE ? OR t.description LIKE ?) ");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        if (category != null && !category.isEmpty()) {
            sql.append("AND t.category = ? ");
            args.add(category);
        }
        if (status != null && !status.isEmpty()) {
            sql.append("AND t.status = ? ");
            args.add(status);
        }
        if ("deadline".equals(sort) && (status == null || status.isEmpty())) {
            sql.append("AND t.status = 'PENDING' ");
        }
        return Jdbc.count(conn, sql.toString(), args.toArray());
    }

    public List<Task> byPublisher(Connection conn, long userId) throws SQLException {
        return Jdbc.query(conn, SELECT + "WHERE t.publisher_id = ? ORDER BY t.id DESC", this::map, userId);
    }

    public List<Task> byRunner(Connection conn, long userId, String status) throws SQLException {
        String sql = SELECT + "WHERE t.runner_id = ? "
                + ("ACTIVE".equals(status) ? "AND t.status IN ('ACCEPTED','IN_PROGRESS','FINISHED') "
                : "COMPLETED".equals(status) ? "AND t.status = 'COMPLETED' "
                : "CANCELLED".equals(status) ? "AND t.status = 'CANCELLED' " : "")
                + "ORDER BY t.id DESC";
        return Jdbc.query(conn, sql, this::map, userId);
    }

    /** 条件更新：只有当前状态等于 from 才能改成 to，返回受影响行数。 */
    public int changeStatus(Connection conn, long taskId, String from, String to, Long runnerId)
            throws SQLException {
        if (runnerId == null) {
            return Jdbc.update(conn, "UPDATE task SET status = ? WHERE id = ? AND status = ?",
                    to, taskId, from);
        }
        return Jdbc.update(conn,
                "UPDATE task SET status = ?, runner_id = ? WHERE id = ? AND status = ? AND runner_id IS NULL",
                to, runnerId, taskId, from);
    }

    public int changeStatusOfRunner(Connection conn, long taskId, long runnerId, String from, String to)
            throws SQLException {
        return Jdbc.update(conn,
                "UPDATE task SET status = ? WHERE id = ? AND runner_id = ? AND status = ?",
                to, taskId, runnerId, from);
    }

    public int complete(Connection conn, long taskId) throws SQLException {
        return Jdbc.update(conn,
                "UPDATE task SET status = 'COMPLETED', complete_time = NOW() WHERE id = ? AND status = 'FINISHED'",
                taskId);
    }

    public int cancel(Connection conn, long taskId, String reason) throws SQLException {
        return Jdbc.update(conn,
                "UPDATE task SET status = 'CANCELLED', cancel_reason = ? WHERE id = ? "
                        + "AND status IN ('PENDING','ACCEPTED','IN_PROGRESS')", reason, taskId);
    }

    public List<Task> listByStatus(Connection conn, String status, int limit) throws SQLException {
        return Jdbc.query(conn, SELECT + "WHERE t.status = ? ORDER BY t.id DESC LIMIT ?",
                this::map, status, limit);
    }

    public long countTodayAccepted(Connection conn, long runnerId) throws SQLException {
        return Jdbc.count(conn,
                "SELECT COUNT(*) FROM errand_order WHERE runner_id = ? AND DATE(create_time) = CURDATE()",
                runnerId);
    }

    public long countAll(Connection conn) throws SQLException {
        return Jdbc.count(conn, "SELECT COUNT(*) FROM task");
    }

    public long countByStatus(Connection conn, String status) throws SQLException {
        return Jdbc.count(conn, "SELECT COUNT(*) FROM task WHERE status = ?", status);
    }

    public List<Task> listAll(Connection conn, int limit) throws SQLException {
        return Jdbc.query(conn, SELECT + "ORDER BY t.id DESC LIMIT ?", this::map, limit);
    }
}
