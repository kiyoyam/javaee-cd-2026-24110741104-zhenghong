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
import java.net.URLEncoder;

/**
 * 账户充值控制器：处理钱包页提交的 POST /auth/recharge。
 * 从登录与注册控制器中拆出，保持充值路径不变。
 */
public class AuthRechargeServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = TaskServlet.currentUser(req);
        try {
            authService.recharge(user.getId(), WebUtil.decimal(req, "amount"));
            resp.sendRedirect(req.getContextPath() + "/wallet?msg=recharge");
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/wallet?error="
                    + URLEncoder.encode(e.getMessage(), "UTF-8"));
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
