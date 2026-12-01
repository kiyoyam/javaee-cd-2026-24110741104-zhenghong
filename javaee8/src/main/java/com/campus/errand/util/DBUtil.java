package com.campus.errand.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 唯一数据库入口：URL/账号/口令优先读环境变量，缺省值只用于本地开发。
 */
public final class DBUtil {

    private static final String PARAMS =
            "?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
          + "&useSSL=false&allowPublicKeyRetrieval=true";

    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/campus_errand";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL 驱动未找到: " + e.getMessage());
        }
    }

    private DBUtil() {
    }

    public static String url() {
        String value = env("DB_URL", DEFAULT_URL);
        return value.contains("?") ? value : value + PARAMS;
    }

    public static String user() {
        return env("DB_USER", "root");
    }

    /** 口令不提供缺省值，必须由环境变量注入，避免凭据进入仓库。 */
    public static String password() {
        return env("DB_PASSWORD", "");
    }

    public static Connection getConnection() throws SQLException {
        String password = password();
        if (password.isEmpty()) {
            throw new SQLException("数据库密码未配置：请设置环境变量 DB_PASSWORD（参考 DEPLOY.md 第 4 节）");
        }
        return DriverManager.getConnection(url(), user(), password);
    }

    private static String env(String key, String def) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            value = System.getProperty(key.toLowerCase().replace('_', '.'));
        }
        return (value == null || value.trim().isEmpty()) ? def : value.trim();
    }
}
