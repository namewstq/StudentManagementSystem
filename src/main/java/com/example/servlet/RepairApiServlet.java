package com.example.servlet;

import com.example.bean.RepairOrder;
import com.example.dao.RepairOrderDAO;
import com.example.util.ApiResponse;
import com.example.websocket.NotificationWebSocket;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修API
 */
@WebServlet("/api/repair/*")
public class RepairApiServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private final RepairOrderDAO repairOrderDAO = new RepairOrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // GET /api/repair/my - 获取我的报修列表
        if ("/my".equals(pathInfo)) {
            getMyRepairs(request, response);
        }
        // GET /api/repair/all - 获取所有工单（维修人员/管理员）
        else if ("/all".equals(pathInfo)) {
            getAllRepairs(request, response);
        }
        else {
            ApiResponse.badRequest(response, "无效的请求路径");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // POST /api/repair/submit - 提交报修
        if ("/submit".equals(pathInfo)) {
            submitRepair(request, response);
        }
        else {
            ApiResponse.badRequest(response, "无效的请求路径");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // PUT /api/repair/{id}/status - 更新工单状态
        if (pathInfo != null && pathInfo.matches("/\\d+/status")) {
            updateStatus(request, response, pathInfo);
        }
        else {
            ApiResponse.badRequest(response, "无效的请求路径");
        }
    }
    
    /**
     * 获取我的报修列表
     */
    private void getMyRepairs(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            Integer studentId = (Integer) request.getAttribute("userId");
            List<RepairOrder> repairs = repairOrderDAO.findByStudentId(studentId);
            ApiResponse.success(response, repairs);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有工单
     */
    private void getAllRepairs(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            String role = (String) request.getAttribute("role");
            
            if ("REPAIR".equals(role)) {
                // 维修人员查看自己的工单
                Integer repairmanId = (Integer) request.getAttribute("userId");
                List<RepairOrder> repairs = repairOrderDAO.findByRepairmanId(repairmanId);
                ApiResponse.success(response, repairs);
            } else if ("ADMIN".equals(role)) {
                // 管理员查看所有工单
                List<RepairOrder> repairs = repairOrderDAO.findAll();
                ApiResponse.success(response, repairs);
            } else {
                ApiResponse.forbidden(response, "无权访问");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 提交报修
     */
    private void submitRepair(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            
            JsonObject json = gson.fromJson(sb.toString(), JsonObject.class);
            
            Integer studentId = (Integer) request.getAttribute("userId");
            String username = (String) request.getAttribute("username");
            
            RepairOrder order = new RepairOrder();
            order.setStudentId(studentId);
            order.setStudentName(username);
            order.setDormitoryNo(json.get("dormitoryNo").getAsString());
            order.setContactPhone(json.get("contactPhone").getAsString());
            order.setCategory(json.get("category").getAsString());
            order.setDescription(json.get("description").getAsString());
            order.setStatus("PENDING");
            
            if (json.has("images")) {
                order.setImages(json.get("images").getAsString());
            }
            
            int id = repairOrderDAO.save(order);
            order.setId(id);
            
            ApiResponse.success(response, "报修提交成功", order);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "提交失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新工单状态
     */
    private void updateStatus(HttpServletRequest request, HttpServletResponse response, String pathInfo) 
            throws IOException {
        try {
            // 提取ID
            String[] parts = pathInfo.split("/");
            int id = Integer.parseInt(parts[1]);
            
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            
            JsonObject json = gson.fromJson(sb.toString(), JsonObject.class);
            String status = json.get("status").getAsString();
            
            String role = (String) request.getAttribute("role");
            Integer userId = (Integer) request.getAttribute("userId");
            
            RepairOrder order = repairOrderDAO.findById(id);
            if (order == null) {
                ApiResponse.notFound(response, "工单不存在");
                return;
            }
            
            // 权限检查
            if ("REPAIR".equals(role)) {
                // 维修人员只能更新自己接单的工单
                Integer assignedRepairmanId = order.getAssignedRepairmanId();
                if (assignedRepairmanId == null || !userId.equals(assignedRepairmanId)) {
                    ApiResponse.forbidden(response, "无权操作此工单");
                    return;
                }
            }
            
            boolean success = repairOrderDAO.updateStatus(id, status);
            if (success) {
                // 发送 WebSocket 通知
                sendNotification(order, status, userId);
                
                ApiResponse.success(response, "状态更新成功", null);
            } else {
                ApiResponse.serverError(response, "状态更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送工单状态变更通知
     */
    private void sendNotification(RepairOrder order, String newStatus, Integer operatorId) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "REPAIR_STATUS_CHANGE");
            notification.put("orderId", order.getId());
            notification.put("orderNo", "#" + order.getId());
            notification.put("studentName", order.getStudentName());
            notification.put("dormitoryNo", order.getDormitoryNo());
            notification.put("category", order.getCategory());
            notification.put("oldStatus", order.getStatus());
            notification.put("newStatus", newStatus);
            notification.put("statusName", getStatusName(newStatus));
            notification.put("operatorId", operatorId);
            notification.put("timestamp", new Date().getTime());
            
            // 通知报修学生
            NotificationWebSocket.sendToUser(order.getStudentId(), notification);
            System.out.println("[WebSocket] 已向学生 " + order.getStudentId() + " 推送工单 #" + order.getId() + " 状态变更通知");
            
            // 如果是新指派工单，通知维修人员
            if ("ASSIGNED".equals(newStatus) && order.getAssignedRepairmanId() != null) {
                NotificationWebSocket.sendToUser(order.getAssignedRepairmanId(), notification);
                System.out.println("[WebSocket] 已向维修人员 " + order.getAssignedRepairmanId() + " 推送新工单通知");
            }
            
            // 广播给所有管理员
            notification.put("broadcast", true);
            NotificationWebSocket.broadcast(notification);
            
        } catch (Exception e) {
            System.err.println("[WebSocket] 发送通知失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 获取状态中文名称
     */
    private String getStatusName(String status) {
        switch (status) {
            case "PENDING": return "待处理";
            case "ASSIGNED": return "已指派";
            case "IN_PROGRESS": return "处理中";
            case "COMPLETED": return "已完成";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }
}
