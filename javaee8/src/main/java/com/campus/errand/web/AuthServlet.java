package com.campus.errand.web;

import com.campus.errand.entity.User;
import com.campus.errand.service.AuthService;
import com.campus.errand.service.BusinessException;
import com.campus.errand.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/auth/*")
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/login" : req.getPathInfo();
        switch (path) {
            case "/logout":
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                resp.sendRedirect(req.getContextPath() + "/auth/login");
                return;
            case "/register":
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
                return;
            default:
                if (req.getSession().getAttribute("loginUser") != null) {
                    resp.sendRedirect(req.getContextPath() + "/task/list");
                    return;
                }
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/login" : req.getPathInfo();
        try {
            if ("/login".equals(path)) {
                User user = authService.login(WebUtil.str(req, "username"), WebUtil.str(req, "password"));
                req.getSession().setAttribute("loginUser", user);
                String redirect = WebUtil.str(req, "redirect");
                resp.sendRedirect(req.getContextPath()
                        + (redirect.isEmpty() ? "/task/list" : redirect));
                return;
            }
            if ("/register".equals(path)) {
                User user = authService.register(WebUtil.str(req, "username"),
                        WebUtil.str(req, "password"),
                        WebUtil.str(req, "nickname"), WebUtil.str(req, "phone"));
                req.getSession().setAttribute("loginUser", user);
                resp.sendRedirect(req.getContextPath() + "/task/list");
                return;
            }
            if ("/recharge".equals(path)) {
                User user = (User) req.getSession().getAttribute("loginUser");
                BigDecimal amount = WebUtil.decimal(req, "amount");
                authService.recharge(user.getId(), amount);
                resp.sendRedirect(req.getContextPath() + "/wallet?msg=recharge");
                return;
            }
            resp.sendError(404);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            String view = "/login".equals(path) ? "/WEB-INF/views/login.jsp"
                    : "/WEB-INF/views/register.jsp";
            req.getRequestDispatcher(view).forward(req, resp);
        } catch (java.sql.SQLException e) {
            req.setAttribute("error", e.getMessage());
            String view = "/login".equals(path) ? "/WEB-INF/views/login.jsp"
                    : "/WEB-INF/views/register.jsp";
            req.getRequestDispatcher(view).forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
