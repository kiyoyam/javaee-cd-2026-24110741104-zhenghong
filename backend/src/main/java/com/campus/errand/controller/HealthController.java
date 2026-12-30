package com.campus.errand.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 主系统健康检查。
 *
 * 与 JavaEE8 模块的 /health 使用同一响应约定：
 * {"status":"UP","components":{"db":{"status":"UP","details":{...}}}}
 * 数据库不可用时返回 HTTP 503，且两处 status 均为 DOWN。
 */
@RestController
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        boolean dbUp = false;
        try (Connection connection = dataSource.getConnection()) {
            dbUp = connection.isValid(2);
        } catch (SQLException ignored) {
            // 健康端点不暴露数据库异常细节，只返回 DOWN
        }
        String status = dbUp ? "UP" : "DOWN";

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("database", "MySQL");
        details.put("validation", "Connection.isValid(2)");

        Map<String, Object> db = new LinkedHashMap<>();
        db.put("status", status);
        db.put("details", details);

        Map<String, Object> components = new LinkedHashMap<>();
        components.put("db", db);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("components", components);
        return ResponseEntity.status(dbUp ? 200 : 503).body(body);
    }
}
