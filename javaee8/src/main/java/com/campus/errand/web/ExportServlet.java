package com.campus.errand.web;

import com.campus.errand.entity.Task;
import com.campus.errand.service.TaskService;
import com.campus.errand.util.WebUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/** 按任务广场当前筛选/排序条件导出 CSV（最多 500 条），便于课程演示与统计分析。 */
@WebServlet("/export/tasks.csv")
public class ExportServlet extends HttpServlet {

    private final TaskService taskService = new TaskService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=tasks.csv");
        try {
            String keyword = WebUtil.str(req, "keyword");
            String category = WebUtil.str(req, "category");
            String status = WebUtil.str(req, "status");
            String sort = WebUtil.str(req, "sort");
            List<Task> tasks = taskService.list(keyword, category, status, sort, 1, 500);
            PrintWriter out = resp.getWriter();
            out.write('\ufeff');
            out.println("ID,标题,分类,报酬,取件地址,送达地址,状态,发布者,截止时间");
            for (Task t : tasks) {
                out.println(String.join(",",
                        String.valueOf(t.getId()),
                        csv(t.getTitle()),
                        csv(t.getCategory()),
                        t.getReward() == null ? "" : t.getReward().toPlainString(),
                        csv(t.getPickupAddress()),
                        csv(t.getDeliveryAddress()),
                        csv(t.getStatusText()),
                        csv(t.getPublisherName()),
                        csv(t.getDeadlineText())));
            }
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
