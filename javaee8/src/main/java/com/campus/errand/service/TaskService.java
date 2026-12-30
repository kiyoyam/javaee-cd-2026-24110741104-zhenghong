package com.campus.errand.service;

import com.campus.errand.dao.OrderDao;
import com.campus.errand.dao.SettlementDao;
import com.campus.errand.dao.TaskDao;
import com.campus.errand.dao.UserDao;
import com.campus.errand.entity.Task;
import com.campus.errand.entity.User;
import com.campus.errand.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TaskService {

    private final TaskDao taskDao = new TaskDao();
    private final UserDao userDao = new UserDao();
    private final OrderDao orderDao = new OrderDao();
    private final SettlementDao settlementDao = new SettlementDao();

    public List<Task> list(String keyword, String category, String status, String sort,
                           int page, int size) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return taskDao.query(conn, keyword, category, status, sort, size, (page - 1) * size);
        }
    }

    public long count(String keyword, String category, String status, String sort) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return taskDao.count(conn, keyword, category, status, sort);
        }
    }

    public Task detail(long taskId, long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            Task task = taskDao.findById(conn, taskId);
            if (task == null) {
                throw new BusinessException("任务不存在");
            }
            if (task.getPublisherId() == userId) {
                task.setMyRole("PUBLISHER");
            } else if (task.getRunnerId() != null && task.getRunnerId() == userId) {
                task.setMyRole("RUNNER");
            } else {
                task.setMyRole("NONE");
            }
            return task;
        }
    }

    /** 发布任务：校验报酬与余额，扣余额转冻结，插入 PENDING 任务。 */
    public long publish(Task form, long userId) throws SQLException {
        if (form.getTitle() == null || form.getTitle().trim().isEmpty()) {
            throw new BusinessException("请填写任务标题");
        }
        if (form.getReward() == null || form.getReward().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("报酬必须大于 0");
        }
        if (form.getPickupAddress() == null || form.getPickupAddress().isEmpty()
                || form.getDeliveryAddress() == null || form.getDeliveryAddress().isEmpty()) {
            throw new BusinessException("取件与送达地址不能为空");
        }
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            User user = userDao.findById(conn, userId);
            if (user.getBalance().compareTo(form.getReward()) < 0) {
                throw new BusinessException("余额不足，请先充值");
            }
            userDao.addBalance(conn, userId, form.getReward().negate());
            userDao.addFrozen(conn, userId, form.getReward());
            form.setPublisherId(userId);
            long taskId = taskDao.insert(conn, form);
            conn.commit();
            return taskId;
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

    /** 接单：条件更新防止并发重复接单。 */
    public void accept(long taskId, long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            Task task = taskDao.findById(conn, taskId);
            if (task == null) {
                throw new BusinessException("任务不存在");
            }
            if (task.getPublisherId() == userId) {
                throw new BusinessException("不能接自己发布的任务");
            }
            int rows = taskDao.changeStatus(conn, taskId, "PENDING", "ACCEPTED", userId);
            if (rows == 0) {
                throw new BusinessException("手慢了，任务已被其他人接单");
            }
            orderDao.insert(conn, taskId, task.getPublisherId(), userId, task.getReward());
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

    public void start(long taskId, long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            int rows = taskDao.changeStatusOfRunner(conn, taskId, userId, "ACCEPTED", "IN_PROGRESS");
            if (rows == 0) {
                throw new BusinessException("仅接单人可在已接单状态下开始配送");
            }
            orderDao.updateStatus(conn, taskId, "IN_PROGRESS");
        }
    }

    public void finish(long taskId, long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            int rows = taskDao.changeStatusOfRunner(conn, taskId, userId, "IN_PROGRESS", "FINISHED");
            if (rows == 0) {
                throw new BusinessException("仅接单人可在配送中标记送达");
            }
            orderDao.updateStatus(conn, taskId, "FINISHED");
        }
    }

    /** 发布者确认完成：冻结金额结算给跑腿员并写结算记录。 */
    public void confirm(long taskId, long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            Task task = taskDao.findById(conn, taskId);
            if (task == null || task.getPublisherId() != userId) {
                throw new BusinessException("只有发布者可以确认完成");
            }
            int rows = taskDao.complete(conn, taskId);
            if (rows == 0) {
                throw new BusinessException("任务当前状态不可确认完成");
            }
            userDao.addFrozen(conn, userId, task.getReward().negate());
            userDao.addBalance(conn, task.getRunnerId(), task.getReward());
            orderDao.complete(conn, taskId);
            Long orderId = orderDao.findByTask(conn, taskId) == null
                    ? null : orderDao.findByTask(conn, taskId).getId();
            settlementDao.insert(conn, taskId, orderId == null ? 0L : orderId,
                    userId, task.getRunnerId(), task.getReward(), "TASK", "任务完成结算");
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

    /** 取消任务：发布者或接单人可取消，冻结金额退回发布者余额。 */
    public void cancel(long taskId, long userId, String reason) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            Task task = taskDao.findById(conn, taskId);
            if (task == null) {
                throw new BusinessException("任务不存在");
            }
            boolean publisher = task.getPublisherId() == userId;
            boolean runner = task.getRunnerId() != null && task.getRunnerId() == userId;
            if (!publisher && !runner) {
                throw new BusinessException("无权取消该任务");
            }
            int rows = taskDao.cancel(conn, taskId, reason);
            if (rows == 0) {
                throw new BusinessException("任务当前状态不可取消");
            }
            userDao.addFrozen(conn, task.getPublisherId(), task.getReward().negate());
            userDao.addBalance(conn, task.getPublisherId(), task.getReward());
            orderDao.updateStatus(conn, taskId, "CANCELLED");
            settlementDao.insert(conn, taskId, 0L, task.getPublisherId(), null,
                    task.getReward(), "REFUND", "任务取消退款");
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

    public List<Task> myPublished(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return taskDao.byPublisher(conn, userId);
        }
    }

    public List<Task> myAccepted(long userId, String status) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return taskDao.byRunner(conn, userId, status);
        }
    }
}
