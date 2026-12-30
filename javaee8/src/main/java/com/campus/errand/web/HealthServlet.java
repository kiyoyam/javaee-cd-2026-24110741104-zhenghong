package com.campus.errand.web;

import com.campus.errand.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;

/**
 * 应用存活 + 数据库连通性双检查。
 * 返回结构与 Spring Boot Actuator Health 端点风格保持一致：
 * {"status":"UP","components":{"db":{"status":"UP","details":{...}}}}。
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        boolean dbUp = false;
        try (Connection conn = DBUtil.getConnection()) {
            dbUp = conn.isValid(2);
        } catch (Exception e) {
            log("健康检查：数据库不可用", e);
        }
        String status = dbUp ? "UP" : "DOWN";
        resp.setStatus(dbUp ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        String body = "{\"status\":\"" + status + "\","
                + "\"components\":{"
                + "\"db\":{\"status\":\"" + status + "\","
                + "\"details\":{\"database\":\"MySQL\",\"validation\":\"Connection.isValid(2)\"}}"
                + "}}";
        resp.getWriter().write(body);
    }
}
