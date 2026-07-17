package com.example.servlet;

import com.example.bean.RepairOrder;
import com.example.bean.User;
import com.example.dao.RepairOrderDAO;
import com.example.util.ApiHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/mobile/repair/*")
public class MobileRepairServlet extends HttpServlet {
    private RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            ApiHelper.sendJsonResponse(response, false, "请先登录", null);
            return;
        }
        
        User user = (User) session.getAttribute("user");
        String pathInfo = request.getPathInfo();
        
        if ("/list".equals(pathInfo)) {
            getMyOrders(request, response, user);
        } else if ("/detail".equals(pathInfo)) {
            getOrderDetail(request, response);
        } else {
            ApiHelper.sendJsonResponse(response, false, "未知的API路径", null);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            ApiHelper.sendJsonResponse(response, false, "请先登录", null);
            return;
        }
        
        User user = (User) session.getAttribute("user");
        String pathInfo = request.getPathInfo();
        
        if ("/create".equals(pathInfo)) {
            createOrder(request, response, user);
        } else if ("/cancel".equals(pathInfo)) {
            cancelOrder(request, response, user);
        } else {
            ApiHelper.sendJsonResponse(response, false, "未知的API路径", null);
        }
    }
    
    private void getMyOrders(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String status = request.getParameter("status");
        List<RepairOrder> orders = repairOrderDAO.getOrdersByStudentId(user.getId(), status);
        
        StringBuilder data = new StringBuilder();
        data.append("[");
        
        for (int i = 0; i < orders.size(); i++) {
            RepairOrder order = orders.get(i);
            data.append("{");
            data.append("\"id\":").append(order.getId()).append(",");
            data.append("\"category\":\"").append(order.getCategory()).append("\",");
            data.append("\"categoryName\":\"").append(order.getCategoryName()).append("\",");
            data.append("\"description\":\"").append(order.getDescription()).append("\",");
            data.append("\"status\":\"").append(order.getStatus()).append("\",");
            data.append("\"statusName\":\"").append(order.getStatusName()).append("\",");
            data.append("\"dormitoryNo\":\"").append(order.getDormitoryNo()).append("\",");
            data.append("\"createTime\":\"").append(order.getCreateTime()).append("\"");
            data.append("}");
            
            if (i < orders.size() - 1) {
                data.append(",");
            }
        }
        
        data.append("]");
        
        ApiHelper.sendJsonResponse(response, true, "获取成功", data.toString());
    }
    
    private void getOrderDetail(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            ApiHelper.sendJsonResponse(response, false, "缺少报修单ID", null);
            return;
        }
        
        int orderId = Integer.parseInt(idStr);
        RepairOrder order = repairOrderDAO.getOrderById(orderId);
        
        if (order == null) {
            ApiHelper.sendJsonResponse(response, false, "报修单不存在", null);
            return;
        }
        
        StringBuilder data = new StringBuilder();
        data.append("{");
        data.append("\"id\":").append(order.getId()).append(",");
        data.append("\"category\":\"").append(order.getCategory()).append("\",");
        data.append("\"categoryName\":\"").append(order.getCategoryName()).append("\",");
        data.append("\"description\":\"").append(order.getDescription()).append("\",");
        data.append("\"status\":\"").append(order.getStatus()).append("\",");
        data.append("\"statusName\":\"").append(order.getStatusName()).append("\",");
        data.append("\"dormitoryNo\":\"").append(order.getDormitoryNo()).append("\",");
        data.append("\"studentName\":\"").append(order.getStudentName()).append("\",");
        data.append("\"contactPhone\":\"").append(order.getContactPhone()).append("\",");
        data.append("\"createTime\":\"").append(order.getCreateTime()).append("\",");
        data.append("\"updateTime\":\"").append(order.getUpdateTime()).append("\"");
        
        if (order.getAssignedRepairmanName() != null) {
            data.append(",\"repairmanName\":\"").append(order.getAssignedRepairmanName()).append("\"");
        }
        
        data.append("}");
        
        ApiHelper.sendJsonResponse(response, true, "获取成功", data.toString());
    }
    
    private void createOrder(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String category = request.getParameter("category");
        String description = request.getParameter("description");
        
        if (category == null || description == null) {
            ApiHelper.sendJsonResponse(response, false, "报修类别和描述不能为空", null);
            return;
        }
        
        RepairOrder order = new RepairOrder();
        order.setStudentId(user.getId());
        order.setStudentName(user.getName());
        order.setDormitoryNo(user.getDormitoryNo());
        order.setContactPhone(user.getPhone());
        order.setCategory(category);
        order.setDescription(description);
        order.setStatus("PENDING");
        
        int orderId = repairOrderDAO.createRepairOrder(order);
        
        if (orderId > 0) {
            StringBuilder data = new StringBuilder();
            data.append("{\"orderId\":").append(orderId).append("}");
            ApiHelper.sendJsonResponse(response, true, "报修提交成功", data.toString());
        } else {
            ApiHelper.sendJsonResponse(response, false, "报修提交失败", null);
        }
    }
    
    private void cancelOrder(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String idStr = request.getParameter("id");
        String reason = request.getParameter("reason");
        
        if (idStr == null) {
            ApiHelper.sendJsonResponse(response, false, "缺少报修单ID", null);
            return;
        }
        
        int orderId = Integer.parseInt(idStr);
        RepairOrder order = repairOrderDAO.getOrderById(orderId);
        
        if (order == null || order.getStudentId() != user.getId()) {
            ApiHelper.sendJsonResponse(response, false, "无权操作此报修单", null);
            return;
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            ApiHelper.sendJsonResponse(response, false, "只有待处理状态可以取消", null);
            return;
        }
        
        repairOrderDAO.cancelOrder(orderId, reason != null ? reason : "用户取消");
        ApiHelper.sendJsonResponse(response, true, "取消成功", null);
    }
}
