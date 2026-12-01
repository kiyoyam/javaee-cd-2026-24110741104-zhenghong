package com.campus.errand.web;

import com.campus.errand.entity.Evaluation;
import com.campus.errand.entity.Task;
import com.campus.errand.entity.User;
import com.campus.errand.service.EvaluationService;
import com.campus.errand.service.TaskService;
import com.campus.errand.service.WalletService;
import com.campus.errand.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/my/*")
public class MyServlet extends HttpServlet {

    private final TaskService taskService = new TaskService();
    private final WalletService walletService = new WalletService();
    private final EvaluationService evaluationService = new EvaluationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/workbench" : req.getPathInfo();
        User user = TaskServlet.currentUser(req);
        try {
            if ("/published".equals(path)) {
                req.setAttribute("tasks", taskService.myPublished(user.getId()));
                req.getRequestDispatcher("/WEB-INF/views/my-published.jsp").forward(req, resp);
                return;
            }
            if ("/accepted".equals(path)) {
                String status = WebUtil.str(req, "status");
                req.setAttribute("tasks", taskService.myAccepted(user.getId(), status));
                req.setAttribute("status", status);
                req.getRequestDispatcher("/WEB-INF/views/my-accepted.jsp").forward(req, resp);
                return;
            }
            List<Task> accepted = taskService.myAccepted(user.getId(), "ACTIVE");
            List<Task> done = taskService.myAccepted(user.getId(), "COMPLETED");
            BigDecimal income = walletService.income(user.getId());
            User fresh = walletService.user(user.getId());
            req.getSession().setAttribute("loginUser", fresh);
            List<Evaluation> pending = evaluationService.pending(user.getId());
            req.setAttribute("activeTasks", accepted);
            req.setAttribute("doneCount", done.size());
            try (java.sql.Connection conn = com.campus.errand.util.DBUtil.getConnection()) {
                req.setAttribute("todayCount",
                        new com.campus.errand.dao.TaskDao().countTodayAccepted(conn, user.getId()));
            }
            req.setAttribute("income", income);
            req.setAttribute("pendingEvaluations", pending);
            req.getRequestDispatcher("/WEB-INF/views/workbench.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
