package com.campus.errand.web;

import com.campus.errand.entity.Evaluation;
import com.campus.errand.entity.Task;
import com.campus.errand.entity.User;
import com.campus.errand.service.BusinessException;
import com.campus.errand.service.EvaluationService;
import com.campus.errand.service.TaskService;
import com.campus.errand.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/task/*")
public class TaskServlet extends HttpServlet {

    private final TaskService taskService = new TaskService();
    private final EvaluationService evaluationService = new EvaluationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/list" : req.getPathInfo();
        try {
            if ("/detail".equals(path)) {
                long id = WebUtil.lng(req, "id", 0);
                User user = currentUser(req);
                Task task = taskService.detail(id, user.getId());
                List<Evaluation> evaluations = evaluationService.byTask(id);
                req.setAttribute("task", task);
                req.setAttribute("evaluations", evaluations);
                req.getRequestDispatcher("/WEB-INF/views/task-detail.jsp").forward(req, resp);
                return;
            }
            if ("/publish".equals(path)) {
                req.getRequestDispatcher("/WEB-INF/views/task-form.jsp").forward(req, resp);
                return;
            }
            String keyword = WebUtil.str(req, "keyword");
            String category = WebUtil.str(req, "category");
            String status = WebUtil.str(req, "status");
            String sort = WebUtil.str(req, "sort");
            int page = WebUtil.intVal(req, "page", 1);
            int size = 12;
            List<Task> tasks = taskService.list(keyword, category, status, sort, page, size);
            long total = taskService.count(keyword, category, status, sort);
            req.setAttribute("tasks", tasks);
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("pages", Math.max(1, (int) Math.ceil(total / (double) size)));
            req.getRequestDispatcher("/WEB-INF/views/task-list.jsp").forward(req, resp);
        } catch (BusinessException e) {
            throw new ServletException(e.getMessage());
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        User user = currentUser(req);
        long id = WebUtil.lng(req, "id", 0);
        try {
            switch (path) {
                case "/publish": {
                    Task form = new Task();
                    form.setTitle(WebUtil.str(req, "title"));
                    form.setDescription(WebUtil.str(req, "description"));
                    form.setCategory(WebUtil.str(req, "category").isEmpty()
                            ? "OTHER" : WebUtil.str(req, "category"));
                    form.setReward(WebUtil.decimal(req, "reward"));
                    form.setPickupAddress(WebUtil.str(req, "pickupAddress"));
                    form.setDeliveryAddress(WebUtil.str(req, "deliveryAddress"));
                    String deadline = WebUtil.str(req, "deadline");
                    if (!deadline.isEmpty()) {
                        form.setDeadline(LocalDateTime.parse(deadline,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
                    }
                    long taskId = taskService.publish(form, user.getId());
                    resp.sendRedirect(req.getContextPath() + "/task/detail?id=" + taskId);
                    return;
                }
                case "/accept":
                    taskService.accept(id, user.getId());
                    resp.sendRedirect(req.getContextPath() + "/my/accepted?msg=accept");
                    return;
                case "/start":
                    taskService.start(id, user.getId());
                    resp.sendRedirect(req.getContextPath() + "/task/detail?id=" + id + "&msg=start");
                    return;
                case "/finish":
                    taskService.finish(id, user.getId());
                    resp.sendRedirect(req.getContextPath() + "/task/detail?id=" + id + "&msg=finish");
                    return;
                case "/confirm":
                    taskService.confirm(id, user.getId());
                    resp.sendRedirect(req.getContextPath() + "/task/detail?id=" + id + "&msg=confirm");
                    return;
                case "/cancel":
                    taskService.cancel(id, user.getId(), WebUtil.str(req, "reason"));
                    resp.sendRedirect(req.getContextPath() + "/task/detail?id=" + id + "&msg=cancel");
                    return;
                default:
                    resp.sendError(404);
            }
        } catch (BusinessException e) {
            String back = id > 0 ? "/task/detail?id=" + id : "/task/list";
            resp.sendRedirect(req.getContextPath() + back
                    + (back.contains("?") ? "&" : "?") + "msg=" + URLEncoder.encode(e.getMessage(), "UTF-8"));
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    static User currentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("loginUser");
    }
}
