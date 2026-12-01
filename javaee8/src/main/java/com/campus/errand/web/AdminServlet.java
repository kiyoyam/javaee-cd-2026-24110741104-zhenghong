package com.campus.errand.web;

import com.campus.errand.entity.User;
import com.campus.errand.service.AdminService;
import com.campus.errand.service.BusinessException;
import com.campus.errand.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();

    private boolean isAdmin(HttpServletRequest req) {
        User user = TaskServlet.currentUser(req);
        return user != null && user.isAdmin();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/task/list?error="
                    + URLEncoder.encode("仅管理员可访问后台", "UTF-8"));
            return;
        }
        try {
            req.setAttribute("users", adminService.users());
            String taskStatus = WebUtil.str(req, "taskStatus");
            req.setAttribute("taskStatus", taskStatus);
            req.setAttribute("tasks", adminService.tasks(taskStatus));
            req.setAttribute("settlements", adminService.settlements());
            req.setAttribute("withdrawals", adminService.withdrawals());
            req.getRequestDispatcher("/WEB-INF/views/admin.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendError(403);
            return;
        }
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            if ("/withdrawal/approve".equals(path) || "/withdrawal/reject".equals(path)) {
                boolean approve = path.endsWith("approve");
                adminService.handleWithdrawal(WebUtil.lng(req, "id", 0), approve,
                        WebUtil.str(req, "remark"));
                resp.sendRedirect(req.getContextPath() + "/admin?msg=withdrawal");
                return;
            }
            if ("/user/status".equals(path)) {
                adminService.setUserStatus(WebUtil.lng(req, "id", 0),
                        WebUtil.intVal(req, "status", 1));
                resp.sendRedirect(req.getContextPath() + "/admin?msg=user");
                return;
            }
            resp.sendError(404);
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/admin?error="
                    + URLEncoder.encode(e.getMessage(), "UTF-8"));
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
