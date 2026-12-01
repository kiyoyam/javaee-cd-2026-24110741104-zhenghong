package com.campus.errand.listener;

import com.campus.errand.dao.TaskDao;
import com.campus.errand.dao.UserDao;
import com.campus.errand.entity.Task;
import com.campus.errand.util.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;

/** 首次启动写入演示账号与示例任务，已有数据时不重复写入。 */
public class InitDataListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection conn = DBUtil.getConnection()) {
            UserDao userDao = new UserDao();
            if (!userDao.listAll(conn).isEmpty()) {
                return;
            }
            String hash = BCrypt.hashpw("123456", BCrypt.gensalt());
            long admin = userDao.insert(conn, "admin", hash, "管理员", "13800000000");
            long stu = userDao.insert(conn, "stu001", hash, "郑红", "13800000001");
            long runner = userDao.insert(conn, "runner001", hash, "跑腿小张", "13800000002");
            userDao.addBalance(conn, stu, new BigDecimal("100.00"));
            userDao.addBalance(conn, runner, new BigDecimal("100.00"));
            userDao.setRole(conn, admin, "ADMIN");
            userDao.setRole(conn, runner, "RUNNER");

            TaskDao taskDao = new TaskDao();
            Task t1 = demoTask(stu, "帮取中通快递（2 件）", "PICKUP", "6.00",
                    "菜鸟驿站", "3 号宿舍楼 412", "轻件，两件一起取");
            Task t2 = demoTask(stu, "带一份黄焖鸡米饭", "BUY", "5.00",
                    "二食堂", "图书馆 5 楼", "不要香菜");
            Task t3 = demoTask(admin, "送文件到行政楼", "DELIVERY", "12.00",
                    "实验楼 101", "行政楼 302", "需要签收");
            taskDao.insert(conn, t1);
            taskDao.insert(conn, t2);
            taskDao.insert(conn, t3);
        } catch (Exception e) {
            sce.getServletContext().log("初始化演示数据失败: " + e.getMessage(), e);
        }
    }

    private Task demoTask(long publisherId, String title, String category, String reward,
                          String pickup, String delivery, String desc) {
        Task t = new Task();
        t.setPublisherId(publisherId);
        t.setTitle(title);
        t.setCategory(category);
        t.setReward(new BigDecimal(reward));
        t.setPickupAddress(pickup);
        t.setDeliveryAddress(delivery);
        t.setDescription(desc);
        t.setDeadline(LocalDateTime.now().plusDays(1));
        return t;
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}
