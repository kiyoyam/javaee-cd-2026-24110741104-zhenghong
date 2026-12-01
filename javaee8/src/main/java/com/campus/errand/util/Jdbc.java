package com.campus.errand.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 统一 JDBC 模板：绑定参数、映射结果、关闭资源。 */
public final class Jdbc {

    private Jdbc() {
    }

    public static <T> List<T> query(Connection conn, String sql, RowMapper<T> mapper, Object... args)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapper.map(rs));
                }
                return list;
            }
        }
    }

    public static <T> T one(Connection conn, String sql, RowMapper<T> mapper, Object... args)
            throws SQLException {
        List<T> list = query(conn, sql, mapper, args);
        return list.isEmpty() ? null : list.get(0);
    }

    public static int update(Connection conn, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, args);
            return ps.executeUpdate();
        }
    }

    public static long insert(Connection conn, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, args);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0L;
            }
        }
    }

    public static long count(Connection conn, String sql, Object... args) throws SQLException {
        Long value = one(conn, sql, rs -> rs.getLong(1), args);
        return value == null ? 0L : value;
    }

    private static void bind(PreparedStatement ps, Object... args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg == null) {
                ps.setObject(i + 1, null);
            } else if (arg instanceof LocalDateTime) {
                ps.setTimestamp(i + 1, Timestamp.valueOf((LocalDateTime) arg));
            } else if (arg instanceof BigDecimal) {
                ps.setBigDecimal(i + 1, (BigDecimal) arg);
            } else {
                ps.setObject(i + 1, arg);
            }
        }
    }
}
