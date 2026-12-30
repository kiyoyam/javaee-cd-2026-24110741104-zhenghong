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
import java.net.URLEncoder;
import java.util.List;

@WebServlet("/eval/*")
public class EvalServlet extends HttpServlet {

    private final EvaluationService evaluationService = new EvaluationService();
    private final TaskService taskService = new TaskService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/center" : req.getPathInfo();
        User user = TaskServlet.currentUser(req);
        try {
            if ("/form".equals(path)) {
                long taskId = WebUtil.lng(req, "taskId", 0);
                Task task = taskService.detail(taskId, user.getId());
                req.setAttribute("task", task);
                req.getRequestDispatcher("/WEB-INF/views/eval-form.jsp").forward(req, resp);
                return;
            }
            String activeTag = WebUtil.str(req, "tag").trim();
            List<Evaluation> allReceived = evaluationService.received(user.getId());
            List<Evaluation> received = evaluationService.filterByTag(allReceived, activeTag);
            req.setAttribute("pending", evaluationService.pending(user.getId()));
            req.setAttribute("allReceived", allReceived);
            req.setAttribute("received", received);
            req.setAttribute("sent", evaluationService.sent(user.getId()));
            req.setAttribute("average", evaluationService.average(allReceived));
            req.setAttribute("tagStats", evaluationService.tagStats(allReceived));
            req.setAttribute("activeTag", activeTag);
            req.getRequestDispatcher("/WEB-INF/views/eval-center.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = TaskServlet.currentUser(req);
        try {
            Evaluation form = new Evaluation();
            form.setTaskId(WebUtil.lng(req, "taskId", 0));
            form.setRating(WebUtil.intVal(req, "rating", 5));
            form.setSpeedRating(WebUtil.intVal(req, "speedRating", 0));
            form.setServiceRating(WebUtil.intVal(req, "serviceRating", 0));
            form.setQualityRating(WebUtil.intVal(req, "qualityRating", 0));
            form.setContent(WebUtil.str(req, "content"));
            form.setTags(WebUtil.str(req, "tags"));
            form.setAnonymous(WebUtil.intVal(req, "anonymous", 0));
            evaluationService.submit(form, user.getId());
            resp.sendRedirect(req.getContextPath() + "/eval/center?msg=ok");
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/eval/center?error="
                    + URLEncoder.encode(e.getMessage(), "UTF-8"));
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
