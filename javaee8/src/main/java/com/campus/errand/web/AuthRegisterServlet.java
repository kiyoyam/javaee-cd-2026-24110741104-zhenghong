package com.campus.errand.web;

import com.campus.errand.entity.User;
import com.campus.errand.service.AuthService;
import com.campus.errand.service.BusinessException;
import com.campus.errand.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 注册控制器：处理 /auth/register 的展示与提交。
 * 路由在 WEB-INF/web.xml 中显式配置。
 */
public class AuthRegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            User user = authService.register(WebUtil.str(req, "username"),
                    WebUtil.str(req, "password"),
                    WebUtil.str(req, "nickname"), WebUtil.str(req, "phone"));
            req.getSession().setAttribute("loginUser", user);
            resp.sendRedirect(req.getContextPath() + "/task/list");
        } catch (BusinessException | java.sql.SQLException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        }
    }
}
