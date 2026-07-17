package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        performLogout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        performLogout(request, response);
    }

    /**
     * 执行登出操作
     */
    private void performLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 获取当前session（如果存在）
        HttpSession session = request.getSession(false);

        // 如果session存在，则使其失效
        if (session != null) {
            session.invalidate();
            System.out.println("Session invalidated");
        }
        
        // 清除自动登录的Cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("user".equals(cookie.getName())) {
                    cookie.setMaxAge(0);  // 立即过期
                    cookie.setPath("/");
                    response.addCookie(cookie);
                    break;
                }
            }
        }
        
        // 检查是否是Ajax请求或者beacon请求
        String xhr = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xhr)) {
            // 对于Ajax请求，返回简单的响应
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("text/plain;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.print("success");
            out.flush();
            System.out.println("Ajax request handled");
            return;
        }
        
        // 普通请求重定向到登录页面
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }
}