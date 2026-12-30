package com.campus.errand.service;

import com.campus.errand.dao.EvaluationDao;
import com.campus.errand.dao.TaskDao;
import com.campus.errand.dao.UserDao;
import com.campus.errand.entity.Evaluation;
import com.campus.errand.entity.Task;
import com.campus.errand.entity.User;
import com.campus.errand.util.DBUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EvaluationService {

    private final EvaluationDao evaluationDao = new EvaluationDao();
    private final TaskDao taskDao = new TaskDao();
    private final UserDao userDao = new UserDao();

    public void submit(Evaluation form, long evaluatorId) throws SQLException {
        if (form.getRating() < 1 || form.getRating() > 5) {
            throw new BusinessException("评分必须在 1—5 星之间");
        }
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            Task task = taskDao.findById(conn, form.getTaskId());
            if (task == null || !"COMPLETED".equals(task.getStatus())) {
                throw new BusinessException("任务完成后才能评价");
            }
            boolean publisher = task.getPublisherId() == evaluatorId;
            boolean runner = task.getRunnerId() != null && task.getRunnerId() == evaluatorId;
            if (!publisher && !runner) {
                throw new BusinessException("只有任务双方可以评价");
            }
            if (evaluationDao.exists(conn, task.getId(), evaluatorId)) {
                throw new BusinessException("你已经评价过该任务");
            }
            form.setEvaluatorId(evaluatorId);
            form.setEvaluateeId(publisher ? task.getRunnerId() : task.getPublisherId());
            evaluationDao.insert(conn, form);

            User evaluatee = userDao.findById(conn, form.getEvaluateeId());
            int count = evaluatee.getRatingCount() + 1;
            BigDecimal total = evaluatee.getRating()
                    .multiply(BigDecimal.valueOf(evaluatee.getRatingCount()))
                    .add(BigDecimal.valueOf(form.getRating()));
            BigDecimal avg = total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
            userDao.updateRating(conn, evaluatee.getId(), avg, count);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Evaluation> received(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return evaluationDao.byEvaluatee(conn, userId, 50);
        }
    }

    public List<Evaluation> sent(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return evaluationDao.byEvaluator(conn, userId, 50);
        }
    }

    /** 按快捷标签精确筛选评价（支持英文/中文逗号分隔的旧数据）。 */
    public List<Evaluation> filterByTag(List<Evaluation> list, String tag) {
        if (list == null) {
            return Collections.emptyList();
        }
        if (tag == null || tag.trim().isEmpty()) {
            return list;
        }
        String target = tag.trim();
        List<Evaluation> result = new ArrayList<>();
        for (Evaluation e : list) {
            if (hasTag(e.getTags(), target)) {
                result.add(e);
            }
        }
        return result;
    }

    private boolean hasTag(String tags, String target) {
        if (tags == null || tags.trim().isEmpty()) {
            return false;
        }
        for (String tag : tags.split("[,，]")) {
            if (target.equals(tag.trim())) {
                return true;
            }
        }
        return false;
    }

    public List<Evaluation> pending(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return evaluationDao.pending(conn, userId, 50);
        }
    }

    public List<Evaluation> byTask(long taskId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return evaluationDao.byTask(conn, taskId);
        }
    }

    /** 统计收到的评价标签出现次数，用于标签云。 */
    public java.util.Map<String, Integer> tagStats(List<Evaluation> received) {
        java.util.Map<String, Integer> stats = new java.util.LinkedHashMap<>();
        for (Evaluation e : received) {
            String tags = e.getTags();
            if (tags == null || tags.trim().isEmpty()) {
                continue;
            }
            for (String tag : tags.split("[,，]")) {
                String key = tag.trim();
                if (!key.isEmpty()) {
                    stats.merge(key, 1, Integer::sum);
                }
            }
        }
        return stats;
    }

    public BigDecimal average(List<Evaluation> list) {
        if (list == null || list.isEmpty()) {
            return BigDecimal.ZERO;
        }
        int sum = 0;
        for (Evaluation e : list) {
            sum += e.getRating();
        }
        return BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(list.size()), 1, RoundingMode.HALF_UP);
    }
}
