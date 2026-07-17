package com.example.servlet;

import com.example.bean.User;
import com.example.dao.*;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        try {
            Map<String, Object> dashboardData = new HashMap<>();
            String role = (String) session.getAttribute("role");
            
            // 获取统计数据
            RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
            ViolationLogDAO violationLogDAO = new ViolationLogDAO();
            DeviceDAO deviceDAO = new DeviceDAO();
            BillDAO billDAO = new BillDAO();
            UserDAO userDAO = new UserDAO();
            AnnouncementDAO announcementDAO = new AnnouncementDAO();
            
            // 维修工单统计
            long totalOrders = repairOrderDAO.getAllOrders().size();
            long pendingOrders = repairOrderDAO.getPendingOrders().size();
            long completedOrders = repairOrderDAO.getOrdersByStatus("COMPLETED").size();
            
            dashboardData.put("totalOrders", totalOrders);
            dashboardData.put("pendingOrders", pendingOrders);
            dashboardData.put("completedOrders", completedOrders);
            
            // 违章统计
            int pendingViolations = violationLogDAO.countPendingViolations();
            dashboardData.put("pendingViolations", pendingViolations);
            
            // 设备统计
            int onlineDevices = deviceDAO.countOnlineDevices();
            int offlineDevices = deviceDAO.countOfflineDevices();
            int totalDevices = onlineDevices + offlineDevices;
            dashboardData.put("onlineDevices", onlineDevices);
            dashboardData.put("offlineDevices", offlineDevices);
            dashboardData.put("totalDevices", totalDevices);
            
            // 账单统计
            int pendingBills = billDAO.countPendingBills();
            dashboardData.put("pendingBills", pendingBills);
            
            // 用户统计
            List<User> allUsers = userDAO.getAllUsers();
            int totalUsers = allUsers.size();
            int studentCount = 0;
            int repairmanCount = 0;
            int adminCount = 0;
            
            for (User user : allUsers) {
                if ("STUDENT".equals(user.getRole())) {
                    studentCount++;
                } else if ("REPAIR".equals(user.getRole())) {
                    repairmanCount++;
                } else if ("ADMIN".equals(user.getRole())) {
                    adminCount++;
                }
            }
            
            // 使用 DAO 方法获取活跃和禁用用户数
            int activeUsers = userDAO.countActiveUsers();
            int disabledUsers = userDAO.countDisabledUsers();
            
            // 按时间统计新增用户
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
            java.time.LocalDateTime weekStart = now.minusDays(7);
            java.time.LocalDateTime monthStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
            
            int newUsersToday = userDAO.countNewUsersSince(todayStart);
            int newUsersThisWeek = userDAO.countNewUsersSince(weekStart);
            int newUsersThisMonth = userDAO.countNewUsersSince(monthStart);
            
            dashboardData.put("totalUsers", totalUsers);
            dashboardData.put("studentCount", studentCount);
            dashboardData.put("repairmanCount", repairmanCount);
            dashboardData.put("adminCount", adminCount);
            dashboardData.put("activeUsers", activeUsers);
            dashboardData.put("disabledUsers", disabledUsers);
            dashboardData.put("newUsersToday", newUsersToday);
            dashboardData.put("newUsersThisWeek", newUsersThisWeek);
            dashboardData.put("newUsersThisMonth", newUsersThisMonth);
            
            // 公告统计
            int totalAnnouncements = announcementDAO.findAll().size();
            int publishedAnnouncements = announcementDAO.findAllPublished().size();
            dashboardData.put("totalAnnouncements", totalAnnouncements);
            dashboardData.put("publishedAnnouncements", publishedAnnouncements);
            
            // 入住率计算（有宿舍号的学生数 / 学生总数）
            int studentsWithDorm = 0;
            for (User user : allUsers) {
                if ("STUDENT".equals(user.getRole()) && user.getDormitoryNo() != null && !user.getDormitoryNo().isEmpty()) {
                    studentsWithDorm++;
                }
            }
            double occupancyRate = studentCount > 0 ? (double) studentsWithDorm / studentCount * 100 : 0;
            dashboardData.put("occupancyRate", Math.round(occupancyRate * 100.0) / 100.0);
            
            // 根据角色返回不同数据
            if ("STUDENT".equals(role)) {
                // 学生端数据
                Map<String, Object> studentData = new HashMap<>();
                studentData.put("myOrders", pendingOrders);
                studentData.put("myBills", pendingBills);
                dashboardData.put("studentData", studentData);
            } else if ("REPAIR".equals(role)) {
                // 维修人员端数据
                Map<String, Object> repairData = new HashMap<>();
                repairData.put("assignedOrders", pendingOrders);
                dashboardData.put("repairData", repairData);
            } else if ("ADMIN".equals(role)) {
                // 管理员端数据 - 添加角色分布数据用于图表
                Map<String, Object> roleDistribution = new HashMap<>();
                roleDistribution.put("students", studentCount);
                roleDistribution.put("repairmen", repairmanCount);
                roleDistribution.put("admins", adminCount);
                dashboardData.put("roleDistribution", roleDistribution);
            }
            
            gson.toJson(Map.of("success", true, "data", dashboardData), resp.getWriter());
            
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            gson.toJson(Map.of("success", false, "message", "数据库错误: " + e.getMessage()), resp.getWriter());
        }
    }
}
