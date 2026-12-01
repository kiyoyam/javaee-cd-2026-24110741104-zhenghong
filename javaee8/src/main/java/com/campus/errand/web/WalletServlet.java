package com.campus.errand.web;

import com.campus.errand.entity.User;
import com.campus.errand.service.BusinessException;
import com.campus.errand.service.WalletService;
import com.campus.errand.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/wallet/*")
public class WalletServlet extends HttpServlet {

    private final WalletService walletService = new WalletService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = TaskServlet.currentUser(req);
        try {
            User fresh = walletService.user(user.getId());
            req.getSession().setAttribute("loginUser", fresh);
            req.setAttribute("walletUser", fresh);
            req.setAttribute("settlements", walletService.settlements(user.getId()));
            req.setAttribute("withdrawals", walletService.withdrawals(user.getId()));
            req.setAttribute("income", walletService.income(user.getId()));
            req.getRequestDispatcher("/WEB-INF/views/wallet.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = TaskServlet.currentUser(req);
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            if ("/withdraw".equals(path)) {
                walletService.withdraw(user.getId(), WebUtil.decimal(req, "amount"));
                resp.sendRedirect(req.getContextPath() + "/wallet?msg=withdraw");
                return;
            }
            resp.sendError(404);
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/wallet?error=" + e.getMessage());
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
