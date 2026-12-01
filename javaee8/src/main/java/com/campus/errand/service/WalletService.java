package com.campus.errand.service;

import com.campus.errand.dao.SettlementDao;
import com.campus.errand.dao.UserDao;
import com.campus.errand.dao.WithdrawalDao;
import com.campus.errand.entity.Settlement;
import com.campus.errand.entity.User;
import com.campus.errand.entity.Withdrawal;
import com.campus.errand.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class WalletService {

    private final UserDao userDao = new UserDao();
    private final SettlementDao settlementDao = new SettlementDao();
    private final WithdrawalDao withdrawalDao = new WithdrawalDao();

    public User user(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return userDao.findById(conn, userId);
        }
    }

    public List<Settlement> settlements(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return settlementDao.byUser(conn, userId, 50);
        }
    }

    public List<Withdrawal> withdrawals(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return withdrawalDao.byUser(conn, userId);
        }
    }

    public BigDecimal income(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return settlementDao.income(conn, userId);
        }
    }

    public void withdraw(long userId, BigDecimal amount) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("提现金额必须大于 0");
        }
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            User user = userDao.findById(conn, userId);
            if (user.getBalance().compareTo(amount) < 0) {
                throw new BusinessException("余额不足");
            }
            userDao.addBalance(conn, userId, amount.negate());
            withdrawalDao.insert(conn, userId, amount);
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
}
