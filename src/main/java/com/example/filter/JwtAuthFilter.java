package com.example.filter;

import com.example.util.JwtUtil;
import com.google.gson.Gson;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT认证过滤器
 */
@WebFilter(urlPatterns = "/api/*")
public class JwtAuthFilter implements Filter {
    
    private static final Gson gson = new Gson();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 设置CORS头
        httpResponse.setHeader("Access-Control-Allow-Origin", "*");
        httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        httpResponse.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        
        // 处理OPTIONS请求
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        
        String uri = httpRequest.getRequestURI();
        
        // 登录和刷新token接口不需要认证
        if (uri.contains("/api/login") || uri.contains("/api/refresh")) {
            chain.doFilter(request, response);
            return;
        }
        
        // 优先检查 Session 认证（JSP页面使用）
        HttpSession session = httpRequest.getSession(false);
        System.out.println("[JwtAuthFilter] 请求URI: " + uri + ", Session: " + (session != null ? session.getId() : "null"));
        
        if (session != null) {
            Object userObj = session.getAttribute("user");
            System.out.println("[JwtAuthFilter] Session中存在user对象: " + (userObj != null));
            
            if (userObj != null) {
                // Session 认证成功
                com.example.bean.User user = (com.example.bean.User) userObj;
                httpRequest.setAttribute("userId", user.getId());
                httpRequest.setAttribute("username", user.getUsername());
                httpRequest.setAttribute("role", user.getRole());
                
                System.out.println("[JwtAuthFilter] ✅ Session认证成功 - 用户: " + user.getUsername() + ", 角色: " + user.getRole());
                
                chain.doFilter(request, response);
                return;
            }
        }
        
        // 如果没有 Session 或 Session 中没有 user，则检查 JWT Token（移动端/API调用使用）
        System.out.println("[JwtAuthFilter] Session认证失败，尝试JWT Token认证");
        
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("[JwtAuthFilter] ❌ 认证失败 - 未提供Authorization头");
            sendError(httpResponse, 401, "未提供认证令牌");
            return;
        }
        
        String token = authHeader.substring(7);
        
        // 验证Token
        if (JwtUtil.isTokenExpired(token)) {
            sendError(httpResponse, 401, "认证令牌已过期");
            return;
        }
        
        Integer userId = JwtUtil.getUserIdFromToken(token);
        String username = JwtUtil.getUsernameFromToken(token);
        String role = JwtUtil.getRoleFromToken(token);
        
        if (userId == null || username == null || role == null) {
            sendError(httpResponse, 401, "无效的认证令牌");
            return;
        }
        
        // 将用户信息存入request属性
        httpRequest.setAttribute("userId", userId);
        httpRequest.setAttribute("username", username);
        httpRequest.setAttribute("role", role);
        
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
    
    /**
     * 发送错误响应
     */
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", status);
        result.put("message", message);
        result.put("data", null);
        
        response.getWriter().write(gson.toJson(result));
    }
}
