package com.campustext.web;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/** 会话拦截：未登录访问受保护路径时直接跳到登录页，并把原地址带回去。 */
@WebFilter(urlPatterns = {"/*"})
public class LoginFilter implements Filter {

    private static final List<String> OPEN = Arrays.asList("/login", "/health", "/static");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.isEmpty() || path.equals("/")) {
            path = "/books";
        }
        boolean open = OPEN.stream().anyMatch(path::startsWith);
        HttpSession session = req.getSession(false);
        boolean logged = session != null && session.getAttribute("user") != null;
        if (!open && !logged) {
            req.getSession(true).setAttribute("redirectAfterLogin", path);
            resp.sendRedirect(req.getContextPath() + "/login?needLogin=1");
            return;
        }
        chain.doFilter(request, response);
    }
}
