package com.campus.errand.service;

import com.campus.errand.dao.UserDao;
import com.campus.errand.entity.User;
import com.campus.errand.util.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.SQLException;

public class AuthService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String password) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            User user = userDao.findByUsername(conn, username);
            if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
                throw new BusinessException("用户名或密码错误");
            }
            if (user.getStatus() != 1) {
                throw new BusinessException("账号已被禁用");
            }
            return user;
        }
    }

    public User register(String username, String password, String nickname, String phone)
            throws SQLException {
        if (username == null || username.trim().length() < 3) {
            throw new BusinessException("账号至少 3 个字符");
        }
        if (password == null || password.length() < 6) {
            throw new BusinessException("密码至少 6 位");
        }
        try (Connection conn = DBUtil.getConnection()) {
            if (userDao.findByUsername(conn, username) != null) {
                throw new BusinessException("账号已被注册");
            }
            String hash = BCrypt.hashpw(password, BCrypt.gensalt());
            long id = userDao.insert(conn, username.trim(), hash,
                    nickname == null || nickname.isEmpty() ? username : nickname, phone);
            User user = userDao.findById(conn, id);
            user.setPasswordHash(hash);
            return user;
        }
    }

    public void recharge(long userId, java.math.BigDecimal amount) throws SQLException {
        if (amount == null || amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于 0");
        }
        try (Connection conn = DBUtil.getConnection()) {
            userDao.addBalance(conn, userId, amount);
        }
    }
}
