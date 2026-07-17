package com.example.servlet;

import com.example.bean.Announcement;
import com.example.bean.User;
import com.example.dao.AnnouncementDAO;
import com.example.util.ApiResponse;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公告API
 */
@WebServlet("/api/announcements/*")
public class AnnouncementApiServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private final AnnouncementDAO announcementDAO = new AnnouncementDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        String pathInfo = request.getPathInfo();
        
        // GET /api/announcements - 获取公告列表
        if (pathInfo == null || "/".equals(pathInfo)) {
            getAnnouncements(request, response);
        }
        // GET /api/announcements/{id} - 获取公告详情
        else if (pathInfo.matches("/\\d+")) {
            int id = Integer.parseInt(pathInfo.substring(1));
            getAnnouncementDetail(request, response, id);
        }
        else {
            ApiResponse.badRequest(response, "无效的请求路径");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 检查管理员权限
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            ApiResponse.unauthorized(response, "请先登录");
            return;
        }
        
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equals(currentUser.getRole())) {
            ApiResponse.forbidden(response, "只有管理员可以发布公告");
            return;
        }
        
        try {
            // 解析请求体
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> requestData = gson.fromJson(sb.toString(), Map.class);
            
            String title = (String) requestData.get("title");
            String content = (String) requestData.get("content");
            
            // 参数验证
            if (title == null || title.trim().isEmpty()) {
                ApiResponse.badRequest(response, "标题不能为空");
                return;
            }
            if (content == null || content.trim().isEmpty()) {
                ApiResponse.badRequest(response, "内容不能为空");
                return;
            }
            
            // 创建公告
            Announcement announcement = new Announcement();
            announcement.setTitle(title);
            announcement.setContent(content);
            announcement.setPublisher(currentUser.getName());
            announcement.setRangeType(1); // 1-全校
            announcement.setStatus(1); // 1-已发布
            announcement.setPublishTime(new java.util.Date()); // 设置发布时间为当前时间
            
            int id = announcementDAO.insert(announcement);
            
            if (id > 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("id", id);
                ApiResponse.success(response, "发布成功", result);
            } else {
                ApiResponse.serverError(response, "发布失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "系统错误: " + e.getMessage());
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 检查管理员权限
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            ApiResponse.unauthorized(response, "请先登录");
            return;
        }
        
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equals(currentUser.getRole())) {
            ApiResponse.forbidden(response, "只有管理员可以修改公告");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || !pathInfo.matches("/\\d+")) {
            ApiResponse.badRequest(response, "无效的请求路径");
            return;
        }
        
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            
            // 解析请求体
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> requestData = gson.fromJson(sb.toString(), Map.class);
            
            // 查询公告是否存在
            Announcement announcement = announcementDAO.findById(id);
            if (announcement == null) {
                ApiResponse.notFound(response, "公告不存在");
                return;
            }
            
            // 更新字段
            if (requestData.containsKey("title")) {
                announcement.setTitle((String) requestData.get("title"));
            }
            if (requestData.containsKey("content")) {
                announcement.setContent((String) requestData.get("content"));
            }
            if (requestData.containsKey("status")) {
                announcement.setStatus(((Number) requestData.get("status")).intValue());
            }
            
            boolean success = announcementDAO.update(announcement);
            
            if (success) {
                ApiResponse.success(response, "更新成功");
            } else {
                ApiResponse.serverError(response, "更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "系统错误: " + e.getMessage());
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 检查管理员权限
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            ApiResponse.unauthorized(response, "请先登录");
            return;
        }
        
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equals(currentUser.getRole())) {
            ApiResponse.forbidden(response, "只有管理员可以删除公告");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || !pathInfo.matches("/\\d+")) {
            ApiResponse.badRequest(response, "无效的请求路径");
            return;
        }
        
        try {
            int id = Integer.parseInt(pathInfo.substring(1));
            
            boolean success = announcementDAO.delete(id);
            
            if (success) {
                ApiResponse.success(response, "删除成功");
            } else {
                ApiResponse.serverError(response, "删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "系统错误: " + e.getMessage());
        }
    }
    
    /**
     * 获取公告列表
     */
    private void getAnnouncements(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            String status = request.getParameter("status");
            List<Announcement> announcements;
            
            if (status != null && !status.isEmpty()) {
                // 管理员可以查看所有状态的公
                announcements = announcementDAO.findAll();
            } else {
                // 默认只返回已发布的公告
                announcements = announcementDAO.findAllPublished();
            }
            
            ApiResponse.success(response, announcements);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取公告详情并标记已读
     */
    private void getAnnouncementDetail(HttpServletRequest request, HttpServletResponse response, int id) 
            throws IOException {
        try {
            Announcement announcement = announcementDAO.findById(id);
            if (announcement == null) {
                ApiResponse.notFound(response, "公告不存在");
                return;
            }
            
            // 如果是学生，标记为已读
            String role = (String) request.getAttribute("role");
            if ("STUDENT".equals(role)) {
                Integer studentId = (Integer) request.getAttribute("userId");
                announcementDAO.markAsRead(id, studentId);
            }
            
            ApiResponse.success(response, announcement);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
}
