package com.campus.errand.web;

import com.campus.errand.entity.User;
import com.campus.errand.service.AuthService;
import com.campus.errand.service.BusinessException;
import com.campus.errand.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与退出控制器：处理 /auth/login 与 /auth/logout。
 * 路由在 WEB-INF/web.xml 中显式配置，与注册、用户信息、充值分别存放。
 */
public class AuthLoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/auth/logout".equals(req.getServletPath())) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("loginUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/task/list");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            User user = authService.login(WebUtil.str(req, "username"), WebUtil.str(req, "password"));
            req.getSession().setAttribute("loginUser", user);
            String redirect = WebUtil.str(req, "redirect");
            resp.sendRedirect(req.getContextPath()
                    + (redirect.isEmpty() ? "/task/list" : redirect));
        } catch (BusinessException | java.sql.SQLException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }
}
