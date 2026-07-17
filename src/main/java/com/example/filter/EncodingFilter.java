package com.example.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class EncodingFilter implements Filter {
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 检查请求路径，避免为静态资源创建会话
        String uri = httpRequest.getRequestURI();
        if (!uri.endsWith(".ico") && !uri.endsWith(".css") && !uri.endsWith(".js")) {
            // 只对非静态资源请求创建会话
            HttpSession session = httpRequest.getSession(false); // 先尝试获取现有会话
            if (session == null) {
                // 不要自动创建会话，让应用按需创建
                // 只有实际需要使用会话的功能才会创建它
            }
        }

        chain.doFilter(request, response);
    }
    
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化方法
    }
    
    public void destroy() {
        // 销毁方法
    }
}