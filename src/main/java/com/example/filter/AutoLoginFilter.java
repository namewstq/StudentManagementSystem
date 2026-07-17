package com.example.filter;

import com.example.bean.User;
import com.example.dao.UserDAO;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.io.IOException;

public class AutoLoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        
        // 检查请求路径，避免为静态资源创建会话
        String uri = req.getRequestURI();
        if (uri.endsWith(".ico") || uri.endsWith(".css") || uri.endsWith(".js")) {
            chain.doFilter(request, response);
            return;
        }
        
        HttpSession session = req.getSession(false); // 不自动创建会话

        // 如果已经登录，直接放行
        if (session != null && session.getAttribute("user") != null) {
            chain.doFilter(request, response);
            return;
        }

        // 检查 Cookie 自动登录
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("user".equals(cookie.getName())) {
                    String value = cookie.getValue();
                    String[] parts = value.split(":", 2); // 最多分两段，避免密码含冒号出错
                    if (parts.length == 2) {
                        String username = parts[0];
                        String password = parts[1];
                        UserDAO dao = new UserDAO();
                        User user = dao.login(username, password);
                        if (user != null) {
                            // 只有在需要时才创建会话
                            if (session == null) {
                                session = req.getSession();
                            }
                            session.setAttribute("user", user);
                            // 可选：刷新 Cookie 有效期
                            cookie.setMaxAge(3 * 24 * 60 * 60);
                            cookie.setPath("/");
                            resp.addCookie(cookie);
                        }
                        break;
                    }
                }
            }
        }

        chain.doFilter(request, response);
    }
}