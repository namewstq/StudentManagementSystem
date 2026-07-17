package com.example.filter;

import com.example.bean.AuditLog;
import com.example.bean.User;
import com.example.dao.AuditLogDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 审计日志过滤器 - 自动记录所有请求
 */
@WebFilter(urlPatterns = "/api/*")
public class AuditLogFilter implements Filter {
    
    private AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 继续执行请求
            chain.doFilter(request, response);
            
            // 记录审计日志（异步执行，不影响主流程）
            logAudit(httpRequest, httpResponse, startTime);
            
        } catch (Exception e) {
            // 即使发生异常也要记录日志
            logAudit(httpRequest, httpResponse, startTime);
            throw e;
        }
    }

    /**
     * 记录审计日志
     */
    private void logAudit(HttpServletRequest request, HttpServletResponse response, long startTime) {
        try {
            AuditLog log = new AuditLog();
            
            // 获取用户信息
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("user") != null) {
                User user = (User) session.getAttribute("user");
                log.setUserId(user.getId());
                log.setUsername(user.getUsername());
            }
            
            // 记录请求信息
            log.setOperation(getOperationName(request.getMethod(), request.getRequestURI()));
            log.setModule(getModuleName(request.getRequestURI()));
            log.setMethod(request.getMethod());
            log.setUrl(request.getRequestURI());
            log.setIpAddress(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            
            // 记录请求参数（限制长度）
            String queryString = request.getQueryString();
            if (queryString != null && queryString.length() > 500) {
                queryString = queryString.substring(0, 500);
            }
            log.setRequestParams(queryString);
            
            // 记录响应信息
            log.setResponseStatus(response.getStatus());
            log.setExecutionTime((int) (System.currentTimeMillis() - startTime));
            
            // 异步插入数据库（不阻塞主流程）
            new Thread(() -> {
                try {
                    auditLogDAO.insert(log);
                } catch (Exception e) {
                    // 忽略日志记录失败
                    System.err.println("[AuditLog] 记录失败: " + e.getMessage());
                }
            }).start();
            
        } catch (Exception e) {
            // 忽略日志记录失败
            System.err.println("[AuditLog] 记录异常: " + e.getMessage());
        }
    }

    /**
     * 获取操作名称
     */
    private String getOperationName(String method, String url) {
        if (url.contains("/devices")) {
            switch (method) {
                case "GET": return "查询设备";
                case "POST": return "添加设备";
                case "PUT": return "更新设备";
                case "DELETE": return "删除设备";
            }
        } else if (url.contains("/user")) {
            switch (method) {
                case "GET": return "查询用户";
                case "POST": return "添加用户";
                case "PUT": return "更新用户";
                case "DELETE": return "删除用户";
            }
        } else if (url.contains("/repair")) {
            switch (method) {
                case "GET": return "查询报修";
                case "POST": return "提交报修";
                case "PUT": return "更新报修";
            }
        } else if (url.contains("/login")) {
            return "用户登录";
        } else if (url.contains("/logout")) {
            return "用户登出";
        }
        
        return method + "请求";
    }

    /**
     * 获取模块名称
     */
    private String getModuleName(String url) {
        if (url.contains("/devices")) return "设备管理";
        if (url.contains("/user")) return "用户管理";
        if (url.contains("/repair")) return "报修管理";
        if (url.contains("/bill")) return "账单管理";
        if (url.contains("/credit")) return "信用管理";
        if (url.contains("/announcement")) return "公告管理";
        if (url.contains("/violation")) return "违章管理";
        if (url.contains("/access")) return "门禁管理";
        if (url.contains("/visitor")) return "访客管理";
        if (url.contains("/login")) return "认证模块";
        if (url.contains("/dashboard")) return "仪表盘";
        return "其他模块";
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void destroy() {}
}
