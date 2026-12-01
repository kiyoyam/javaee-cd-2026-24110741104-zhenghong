package com.campus.errand.dao;

import com.campus.errand.entity.Evaluation;
import com.campus.errand.util.Jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EvaluationDao {

    private Evaluation map(ResultSet rs) throws SQLException {
        Evaluation e = new Evaluation();
        e.setId(rs.getLong("id"));
        e.setTaskId(rs.getLong("task_id"));
        e.setEvaluatorId(rs.getLong("evaluator_id"));
        e.setEvaluateeId(rs.getLong("evaluatee_id"));
        e.setRating(rs.getInt("rating"));
        e.setSpeedRating((Integer) rs.getObject("speed_rating"));
        e.setServiceRating((Integer) rs.getObject("service_rating"));
        e.setQualityRating((Integer) rs.getObject("quality_rating"));
        e.setContent(rs.getString("content"));
        e.setTags(rs.getString("tags"));
        e.setAnonymous(rs.getInt("anonymous"));
        e.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        try {
            e.setTaskTitle(rs.getString("task_title"));
            e.setEvaluatorName(rs.getString("evaluator_name"));
            e.setEvaluateeName(rs.getString("evaluatee_name"));
        } catch (SQLException ignored) {
        }
        return e;
    }

    private static final String SELECT =
            "SELECT e.*, t.title AS task_title, u.nickname AS evaluator_name, "
          + "v.nickname AS evaluatee_name FROM evaluation e "
          + "JOIN task t ON t.id = e.task_id "
          + "JOIN user u ON u.id = e.evaluator_id "
          + "JOIN user v ON v.id = e.evaluatee_id ";

    public long insert(Connection conn, Evaluation e) throws SQLException {
        return Jdbc.insert(conn,
                "INSERT INTO evaluation (task_id, evaluator_id, evaluatee_id, rating, speed_rating, "
                        + "service_rating, quality_rating, content, tags, anonymous) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                e.getTaskId(), e.getEvaluatorId(), e.getEvaluateeId(), e.getRating(),
                e.getSpeedRating(), e.getServiceRating(), e.getQualityRating(),
                e.getContent(), e.getTags(), e.getAnonymous());
    }

    public boolean exists(Connection conn, long taskId, long evaluatorId) throws SQLException {
        return Jdbc.count(conn,
                "SELECT COUNT(*) FROM evaluation WHERE task_id = ? AND evaluator_id = ?",
                taskId, evaluatorId) > 0;
    }

    public List<Evaluation> byTask(Connection conn, long taskId) throws SQLException {
        return Jdbc.query(conn, SELECT + "WHERE e.task_id = ? ORDER BY e.id DESC", this::map, taskId);
    }

    public List<Evaluation> byEvaluatee(Connection conn, long userId, int limit) throws SQLException {
        return Jdbc.query(conn, SELECT + "WHERE e.evaluatee_id = ? ORDER BY e.id DESC LIMIT ?",
                this::map, userId, limit);
    }

    public List<Evaluation> byEvaluator(Connection conn, long userId, int limit) throws SQLException {
        return Jdbc.query(conn, SELECT + "WHERE e.evaluator_id = ? ORDER BY e.id DESC LIMIT ?",
                this::map, userId, limit);
    }

    public List<Evaluation> pending(Connection conn, long userId, int limit) throws SQLException {
        return Jdbc.query(conn,
                "SELECT t.id AS task_id, t.title AS task_title, t.reward, t.complete_time "
                        + "FROM task t WHERE t.status = 'COMPLETED' "
                        + "AND (t.publisher_id = ? OR t.runner_id = ?) "
                        + "AND NOT EXISTS (SELECT 1 FROM evaluation e WHERE e.task_id = t.id AND e.evaluator_id = ?) "
                        + "ORDER BY t.id DESC LIMIT ?",
                rs -> {
                    Evaluation e = new Evaluation();
                    e.setTaskId(rs.getLong("task_id"));
                    e.setTaskTitle(rs.getString("task_title"));
                    return e;
                }, userId, userId, userId, limit);
    }
}
