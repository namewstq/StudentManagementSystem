package com.example.servlet;

import com.example.bean.AccessLog;
import com.example.bean.User;
import com.example.dao.AccessLogDAO;
import com.example.util.ApiHelper;
import com.example.util.QRCodeUtil;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/access/*")
public class MobileAccessServlet extends HttpServlet {
    
    private AccessLogDAO accessLogDAO = new AccessLogDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            ApiHelper.sendJsonResponse(response, false, "请先登录", null);
            return;
        }
        
        User user = (User) session.getAttribute("user");
        String pathInfo = request.getPathInfo();
        
        try {
            if ("/qrcode".equals(pathInfo)) {
                generateQRCode(request, response, user);
            } else if ("/logs".equals(pathInfo)) {
                getAccessLogs(request, response, user);
            } else if ("/verify".equals(pathInfo)) {
                verifyQRCode(request, response);
            } else {
                ApiHelper.sendJsonResponse(response, false, "未知的API路径", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            ApiHelper.sendJsonResponse(response, false, "系统错误: " + e.getMessage(), null);
        }
    }
    
    /**
     * 生成开门二维码
     */
    private void generateQRCode(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        long timestamp = System.currentTimeMillis() / 1000;
        String qrCode = QRCodeUtil.generateQRCode(
            user.getId(), 
            user.getUsername(), 
            user.getDormitoryNo(), 
            timestamp
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("qrCode", qrCode);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("dormitoryNo", user.getDormitoryNo());
        result.put("timestamp", timestamp);
        result.put("expireSeconds", 300);
        
        String dataJson = gson.toJson(result);
        ApiHelper.sendJsonResponse(response, true, "二维码生成成功", dataJson);
    }
    
    /**
     * 获取开门记录
     */
    private void getAccessLogs(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        
        String userIdParam = request.getParameter("userId");
        int userId = (userIdParam != null) ? Integer.parseInt(userIdParam) : user.getId();
        
        // 权限检查：只能查看自己的记录（管理员除外）
        if (userId != user.getId() && !"ADMIN".equals(user.getRole())) {
            ApiHelper.sendJsonResponse(response, false, "无权查看此记录", null);
            return;
        }
        
        try {
            int page = 1;
            int pageSize = 20;
            
            String pageParam = request.getParameter("page");
            String pageSizeParam = request.getParameter("pageSize");
            
            if (pageParam != null) page = Integer.parseInt(pageParam);
            if (pageSizeParam != null) pageSize = Integer.parseInt(pageSizeParam);
            
            List<AccessLog> logs = accessLogDAO.getLogsByUserIdWithPage(userId, page, pageSize);
            int total = accessLogDAO.getLogCountByUserId(userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", logs);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            
            String dataJson = gson.toJson(result);
            ApiHelper.sendJsonResponse(response, true, "查询成功", dataJson);
        } catch (Exception e) {
            e.printStackTrace();
            ApiHelper.sendJsonResponse(response, false, "查询失败: " + e.getMessage(), null);
        }
    }
    
    /**
     * 验证二维码开门
     */
    private void verifyQRCode(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        String qrCode = request.getParameter("qrCode");
        
        if (qrCode == null || qrCode.isEmpty()) {
            ApiHelper.sendJsonResponse(response, false, "二维码不能为空", null);
            return;
        }
        
        try {
            // 解析二维码
            String[] parsedData = QRCodeUtil.parseQRCode(qrCode);
            if (parsedData == null || parsedData.length < 4) {
                ApiHelper.sendJsonResponse(response, false, "二维码格式错误", null);
                return;
            }
            
            int userId = Integer.parseInt(parsedData[0]);
            String username = parsedData[1];
            String dormitoryNo = parsedData[2];
            long timestamp = Long.parseLong(parsedData[3]);
            
            // 验证二维码是否过期（5分钟）
            if (!QRCodeUtil.isQRCodeValid(timestamp, 300)) {
                // 记录失败的开门日志
                AccessLog log = new AccessLog();
                log.setUserId(userId);
                log.setUsername(username);
                log.setDormitoryNo(dormitoryNo);
                log.setAccessType("QR_CODE");
                log.setAccessTime(new Date());
                log.setAccessResult("FAILED");
                log.setIpAddress(getClientIp(request));
                
                accessLogDAO.addAccessLog(log);
                
                ApiHelper.sendJsonResponse(response, false, "二维码已过期，请重新生成", null);
                return;
            }
            
            // 开门成功，记录日志
            AccessLog log = new AccessLog();
            log.setUserId(userId);
            log.setUsername(username);
            log.setDormitoryNo(dormitoryNo);
            log.setAccessType("QR_CODE");
            log.setAccessTime(new Date());
            log.setAccessResult("SUCCESS");
            log.setIpAddress(getClientIp(request));
            log.setDeviceInfo(request.getHeader("User-Agent"));
            
            accessLogDAO.addAccessLog(log);
            
            Map<String, Object> result = new HashMap<>();
            result.put("username", username);
            result.put("dormitoryNo", dormitoryNo);
            result.put("accessTime", new Date().toString());
            
            String dataJson = gson.toJson(result);
            ApiHelper.sendJsonResponse(response, true, "开门成功", dataJson);
            
        } catch (NumberFormatException e) {
            ApiHelper.sendJsonResponse(response, false, "二维码数据格式错误", null);
        } catch (Exception e) {
            e.printStackTrace();
            ApiHelper.sendJsonResponse(response, false, "系统错误: " + e.getMessage(), null);
        }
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
}
