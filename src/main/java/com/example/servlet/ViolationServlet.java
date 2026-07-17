package com.example.servlet;

import com.example.bean.ViolationLog;
import com.example.bean.User;
import com.example.dao.ViolationLogDAO;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 违章管理Servlet
 */
@WebServlet("/api/violations/*")
public class ViolationServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final ViolationLogDAO violationLogDAO = new ViolationLogDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        // 验证登录
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }

        User user = (User) session.getAttribute("user");
        
        // 只有管理员可以访问违章监控
        if (!"ADMIN".equals(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足：只有管理员可以查看违章记录");
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/violations - 获取所有违章记录
                String status = req.getParameter("status");
                List<ViolationLog> violations;

                if (status != null && !status.isEmpty()) {
                    violations = violationLogDAO.findByStatus(status);
                } else {
                    violations = violationLogDAO.findAll();
                }

                gson.toJson(Map.of("success", true, "data", violations), resp.getWriter());
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            gson.toJson(Map.of("success", false, "message", "服务器错误: " + e.getMessage()), resp.getWriter());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equals(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/\\d+/handle")) {
                // PUT /api/violations/{id}/handle - 确认违章
                int id = Integer.parseInt(pathInfo.split("/")[1]);
                Map<String, Object> params = gson.fromJson(req.getReader(), Map.class);

                int handlerId = ((Number) params.get("handlerId")).intValue();
                String handlerName = (String) params.get("handlerName");

                boolean success = violationLogDAO.handleViolation(id, handlerId, handlerName);
                gson.toJson(Map.of("success", success, "message", success ? "确认成功" : "确认失败"), resp.getWriter());

            } else if (pathInfo != null && pathInfo.matches("/\\d+/false-alarm")) {
                // PUT /api/violations/{id}/false-alarm - 标记误报
                int id = Integer.parseInt(pathInfo.split("/")[1]);
                boolean success = violationLogDAO.markAsFalseAlarm(id);
                gson.toJson(Map.of("success", success, "message", success ? "标记成功" : "标记失败"), resp.getWriter());

            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            gson.toJson(Map.of("success", false, "message", "服务器错误: " + e.getMessage()), resp.getWriter());
        }
    }
}
