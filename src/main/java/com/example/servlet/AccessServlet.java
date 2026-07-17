package com.example.servlet;

import com.example.bean.AccessLog;
import com.example.bean.User;
import com.example.dao.AccessLogDAO;
import com.example.dao.UserDAO;
import com.example.util.QRCodeUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/access")
public class AccessServlet extends HttpServlet {
    private AccessLogDAO accessLogDAO = new AccessLogDAO();
    private UserDAO userDAO = new UserDAO();
    private static final int QR_CODE_EXPIRE_SECONDS = 300; // 二维码5分钟过期

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if (action == null) {
            action = "qrcode";
        }
        
        switch (action) {
            case "qrcode":
                generateQRCode(request, response);
                break;
            case "logs":
                viewLogs(request, response);
                break;
            default:
                response.sendRedirect("access?action=qrcode");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if (action == null) {
            response.sendRedirect("access?action=qrcode");
            return;
        }
        
        switch (action) {
            case "verify":
                verifyQRCode(request, response);
                break;
            default:
                response.sendRedirect("access?action=qrcode");
        }
    }

    /**
     * 生成开门二维码
     */
    private void generateQRCode(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // 只有学生可以使用门禁功能
        if (!"STUDENT".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
            return;
        }
        
        // 检查用户是否有宿舍号
        if (user.getDormitoryNo() == null || user.getDormitoryNo().isEmpty()) {
            request.setAttribute("error", "您还没有分配宿舍，无法使用门禁功能");
            request.getRequestDispatcher("accessQRCode.jsp").forward(request, response);
            return;
        }
        
        // 生成二维码
        long timestamp = System.currentTimeMillis() / 1000;
        String qrCode = QRCodeUtil.generateQRCode(
                user.getId(),
                user.getUsername(),
                user.getDormitoryNo(),
                timestamp
        );
        
        request.setAttribute("qrCode", qrCode);
        request.setAttribute("expireSeconds", QR_CODE_EXPIRE_SECONDS);
        request.setAttribute("dormitoryNo", user.getDormitoryNo());
        request.getRequestDispatcher("accessQRCode.jsp").forward(request, response);
    }

    /**
     * 验证二维码开门
     */
    private void verifyQRCode(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        String qrCode = request.getParameter("qrCode");
        String deviceId = request.getParameter("deviceId");
        
        if (qrCode == null || qrCode.isEmpty()) {
            out.print("{\"success\":false,\"message\":\"二维码不能为空\"}");
            return;
        }
        
        // 解析二维码
        String[] data = QRCodeUtil.parseQRCode(qrCode);
        if (data == null || data.length != 4) {
            out.print("{\"success\":false,\"message\":\"二维码格式错误\"}");
            return;
        }
        
        int userId = Integer.parseInt(data[0]);
        String username = data[1];
        String dormitoryNo = data[2];
        long timestamp = Long.parseLong(data[3]);
        
        // 验证二维码是否过期
        if (!QRCodeUtil.isQRCodeValid(timestamp, QR_CODE_EXPIRE_SECONDS)) {
            // 记录失败的日志
            logAccess(userId, username, dormitoryNo, "QR_CODE", "FAILED", 
                    request.getRemoteAddr(), deviceId);
            
            out.print("{\"success\":false,\"message\":\"二维码已过期，请重新生成\"}");
            return;
        }
        
        // 验证用户是否存在且状态正常
        User user = userDAO.getUserById(userId);
        if (user == null || user.getStatus() != 1) {
            logAccess(userId, username, dormitoryNo, "QR_CODE", "FAILED",
                    request.getRemoteAddr(), deviceId);
            
            out.print("{\"success\":false,\"message\":\"用户不存在或已被禁用\"}");
            return;
        }
        
        // 验证宿舍号是否匹配
        if (!dormitoryNo.equals(user.getDormitoryNo())) {
            logAccess(userId, username, dormitoryNo, "QR_CODE", "FAILED",
                    request.getRemoteAddr(), deviceId);
            
            out.print("{\"success\":false,\"message\":\"宿舍号不匹配\"}");
            return;
        }
        
        // 验证成功，记录日志
        logAccess(userId, username, dormitoryNo, "QR_CODE", "SUCCESS",
                request.getRemoteAddr(), deviceId);
        
        out.print("{\"success\":true,\"message\":\"验证成功，请开门\",\"userName\":\"" + 
                user.getName() + "\",\"dormitoryNo\":\"" + dormitoryNo + "\"}");
    }

    /**
     * 查看开门记录
     */
    private void viewLogs(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        System.out.println("[AccessServlet] viewLogs - 当前用户: " + user.getName() + ", ID: " + user.getId() + ", 学号: " + user.getUsername());
        
        List<AccessLog> logs;
        if ("ADMIN".equals(user.getRole())) {
            // 管理员查看所有日志
            System.out.println("[AccessServlet] viewLogs - 管理员模式");
            logs = accessLogDAO.getAllLogs();
        } else {
            // 普通用户查看自己的日志
            System.out.println("[AccessServlet] viewLogs - 学生模式，查询userId=" + user.getId());
            logs = accessLogDAO.getLogsByUserId(user.getId());
            System.out.println("[AccessServlet] viewLogs - 查询到 " + logs.size() + " 条记录");
        }
        
        request.setAttribute("logs", logs);
        request.getRequestDispatcher("accessLogs.jsp").forward(request, response);
    }

    /**
     * 记录门禁日志
     */
    private void logAccess(int userId, String username, String dormitoryNo,
                          String accessType, String result, String ipAddress, String deviceInfo) {
        AccessLog log = new AccessLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setDormitoryNo(dormitoryNo);
        log.setAccessType(accessType);
        log.setAccessResult(result);
        log.setIpAddress(ipAddress);
        log.setDeviceInfo(deviceInfo);
        
        accessLogDAO.addAccessLog(log);
    }
}
