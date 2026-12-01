package com.campus.errand.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** 登录检查：白名单放行，其余未登录一律跳登录页并带上回跳地址。 */
public class AuthFilter implements Filter {

    private static final Set<String> WHITE_LIST = new HashSet<>(Arrays.asList(
            "/auth/login", "/auth/register", "/health", "/static"));

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (path.isEmpty() || "/".equals(path)) {
            response.sendRedirect(request.getContextPath() + "/task/list");
            return;
        }
        for (String prefix : WHITE_LIST) {
            if (path.startsWith(prefix)) {
                chain.doFilter(req, resp);
                return;
            }
        }
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loginUser") != null) {
            chain.doFilter(req, resp);
            return;
        }
        response.sendRedirect(request.getContextPath()
                + "/auth/login?redirect=" + URLEncoder.encode(path, "UTF-8"));
    }

    @Override
    public void destroy() {
    }
}
