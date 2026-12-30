package com.campus.errand.web;

import com.campus.errand.entity.User;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * 当前用户信息控制器：处理 /auth/info。
 * 数据来自登录 Session 中的 loginUser，返回与主系统 /auth/info 一致的 Result 包装。
 */
public class UserInfoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Object loginUser = session == null ? null : session.getAttribute("loginUser");
        resp.setContentType("application/json;charset=UTF-8");
        if (!(loginUser instanceof User)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"code\":401,\"message\":\"未登录或登录已过期\",\"data\":null}");
            return;
        }
        User user = (User) loginUser;
        String json = "{\"code\":200,\"message\":\"操作成功\",\"data\":{"
                + "\"id\":" + user.getId()
                + ",\"username\":\"" + escape(user.getUsername()) + "\""
                + ",\"nickname\":\"" + escape(user.getNickname()) + "\""
                + ",\"role\":\"" + escape(user.getRole()) + "\""
                + ",\"balance\":" + decimal(user.getBalance())
                + ",\"frozenBalance\":" + decimal(user.getFrozenBalance())
                + ",\"rating\":" + decimal(user.getRating())
                + ",\"ratingCount\":" + user.getRatingCount()
                + "}}";
        resp.getWriter().write(json);
    }

    private static String decimal(BigDecimal value) {
        return value == null ? "0" : value.toPlainString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
