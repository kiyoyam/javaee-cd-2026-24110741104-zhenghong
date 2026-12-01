package com.campus.errand.service;

import com.campus.errand.dao.SettlementDao;
import com.campus.errand.dao.TaskDao;
import com.campus.errand.dao.UserDao;
import com.campus.errand.dao.WithdrawalDao;
import com.campus.errand.entity.Settlement;
import com.campus.errand.entity.Task;
import com.campus.errand.entity.User;
import com.campus.errand.entity.Withdrawal;
import com.campus.errand.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AdminService {

    private final UserDao userDao = new UserDao();
    private final TaskDao taskDao = new TaskDao();
    private final SettlementDao settlementDao = new SettlementDao();
    private final WithdrawalDao withdrawalDao = new WithdrawalDao();

    public List<User> users() throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return userDao.listAll(conn);
        }
    }

    public List<Task> tasks() throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return taskDao.listAll(conn, 100);
        }
    }

    public List<Task> tasks(String status) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return status == null || status.isEmpty()
                    ? taskDao.listAll(conn, 100)
                    : taskDao.listByStatus(conn, status, 100);
        }
    }

    public List<Settlement> settlements() throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return settlementDao.listAll(conn, 100);
        }
    }

    public List<Withdrawal> withdrawals() throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return withdrawalDao.listAll(conn, 100);
        }
    }

    public void handleWithdrawal(long id, boolean approve, String remark) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            Withdrawal w = withdrawalDao.findById(conn, id);
            if (w == null || !"PENDING".equals(w.getStatus())) {
                throw new BusinessException("提现申请不存在或已处理");
            }
            withdrawalDao.handle(conn, id, approve ? "APPROVED" : "REJECTED", remark);
            if (!approve) {
                userDao.addBalance(conn, w.getUserId(), w.getAmount());
            }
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

    public void setUserStatus(long userId, int status) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            userDao.setStatus(conn, userId, status);
        }
    }
}
