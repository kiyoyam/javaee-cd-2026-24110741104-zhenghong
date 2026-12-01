package com.campus.errand.web;

import com.campus.errand.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;

/** 应用存活 + 数据库连通性双检查。 */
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
        resp.setStatus(dbUp ? 200 : 503);
        String status = dbUp ? "UP" : "DOWN";
        resp.getWriter().write("{\"status\":\"" + status + "\",\"db\":\"" + status + "\"}");
    }
}
