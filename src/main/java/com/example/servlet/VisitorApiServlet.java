package com.example.servlet;

import com.example.bean.User;
import com.example.bean.VisitorAppointment;
import com.example.dao.VisitorAppointmentDAO;
import com.example.util.ApiResponse;
import com.google.gson.Gson;
import org.mindrot.jbcrypt.BCrypt;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 访客预约API接口
 */
@WebServlet("/api/visitor/*")
public class VisitorApiServlet extends HttpServlet {
    
    private static final String AES_KEY = "SmartDormAES2024!"; // AES加密密钥（16字节）
    private static final String QR_SIGNATURE_SECRET = "VisitorQRSecret2026"; // 二维码签名密钥
    
    private final VisitorAppointmentDAO visitorDAO = new VisitorAppointmentDAO();
    private final Gson gson = new Gson();
    private final SimpleDateFormat sdfOutput = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 解析日期字符串，支持多种格式
     */
    private Date parseDateTime(String dateStr) throws Exception {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException("日期不能为空");
        }
        
        // 尝试格式1: yyyy-MM-dd HH:mm:ss (前端JavaScript formatDateTime的输出)
        try {
            SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf1.setLenient(false);
            return sdf1.parse(dateStr);
        } catch (Exception e) {
            // 忽略
        }
        
        // 尝试格式2: yyyy-MM-ddTHH:mm (HTML datetime-local 输入)
        try {
            SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
            sdf2.setLenient(false);
            return sdf2.parse(dateStr);
        } catch (Exception e) {
            // 忽略
        }
        
        // 尝试格式3: yyyy-MM-ddTHH:mm:ss (ISO 8601 带秒)
        try {
            SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            sdf3.setLenient(false);
            return sdf3.parse(dateStr);
        } catch (Exception e) {
            // 忽略
        }
        
        // 所有格式都失败，抛出异常
        throw new IllegalArgumentException("无法解析日期格式: " + dateStr + 
            "。支持的格式: yyyy-MM-dd HH:mm:ss, yyyy-MM-ddTHH:mm, yyyy-MM-ddTHH:mm:ss");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        if ("/apply".equals(pathInfo)) {
            applyVisitor(request, response);
        } else {
            sendError(response, 404, "接口不存在");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        if ("/my".equals(pathInfo)) {
            getMyAppointments(request, response);
        } else if ("/detail".equals(pathInfo)) {
            getAppointmentDetail(request, response);
        } else {
            sendError(response, 404, "接口不存在");
        }
    }

    /**
     * 提交访客预约申请
     */
    private void applyVisitor(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        // 检查用户登录
        User currentUser = (User) request.getSession().getAttribute("user");
        System.out.println("[VisitorApiServlet] applyVisitor - 当前用户: " + (currentUser != null ? currentUser.getName() : "null"));
        
        if (currentUser == null || !"STUDENT".equals(currentUser.getRole())) {
            System.out.println("[VisitorApiServlet] applyVisitor - 权限验证失败");
            sendError(response, 401, "请先登录");
            return;
        }

        try {
            // 解析请求参数
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            String requestBody = sb.toString();
            System.out.println("[VisitorApiServlet] applyVisitor - 请求体: " + requestBody);
            
            Map<String, Object> params = gson.fromJson(requestBody, Map.class);
            
            String visitorName = (String) params.get("visitorName");
            String visitorIdCard = (String) params.get("visitorIdCard");
            String visitorPhone = (String) params.get("visitorPhone");
            String visitStartTimeStr = (String) params.get("visitStartTime");
            String visitEndTimeStr = (String) params.get("visitEndTime");
            
            System.out.println("[VisitorApiServlet] applyVisitor - 访客姓名: " + visitorName);
            System.out.println("[VisitorApiServlet] applyVisitor - 身份证号: " + visitorIdCard);
            System.out.println("[VisitorApiServlet] applyVisitor - 电话: " + visitorPhone);
            System.out.println("[VisitorApiServlet] applyVisitor - 开始时间: " + visitStartTimeStr);
            System.out.println("[VisitorApiServlet] applyVisitor - 结束时间: " + visitEndTimeStr);
            
            // 参数验证
            if (visitorName == null || visitorName.trim().isEmpty()) {
                sendError(response, 400, "访客姓名不能为空");
                return;
            }
            if (visitorIdCard == null || visitorIdCard.trim().isEmpty()) {
                sendError(response, 400, "访客身份证号不能为空");
                return;
            }
            if (visitStartTimeStr == null || visitEndTimeStr == null) {
                sendError(response, 400, "到访时间不能为空");
                return;
            }
            
            System.out.println("[VisitorApiServlet] applyVisitor - 开始解析日期...");
            Date visitStartTime = parseDateTime(visitStartTimeStr);
            Date visitEndTime = parseDateTime(visitEndTimeStr);
            System.out.println("[VisitorApiServlet] applyVisitor - 日期解析成功: " + visitStartTime + " 至 " + visitEndTime);
            
            // 验证时间范围（不超过24小时）
            long diffHours = (visitEndTime.getTime() - visitStartTime.getTime()) / (1000 * 60 * 60);
            System.out.println("[VisitorApiServlet] applyVisitor - 时间差: " + diffHours + " 小时");
            if (diffHours > 24) {
                sendError(response, 400, "预约时长不能超过24小时");
                return;
            }
            if (visitStartTime.before(new Date())) {
                sendError(response, 400, "到访时间不能早于当前时间");
                return;
            }
            
            // 检查当前有效预约数量（最多3个）
            System.out.println("[VisitorApiServlet] applyVisitor - 检查有效预约数量...");
            int activeCount = visitorDAO.countActiveAppointments(currentUser.getId());
            System.out.println("[VisitorApiServlet] applyVisitor - 当前有效预约数: " + activeCount);
            if (activeCount >= 3) {
                sendError(response, 400, "您最多只能同时有3个有效预约");
                return;
            }
            
            // AES加密身份证号
            System.out.println("[VisitorApiServlet] applyVisitor - 加密身份证号...");
            String encryptedIdCard = encryptIdCard(visitorIdCard);
            
            // 生成二维码Token（带签名）
            System.out.println("[VisitorApiServlet] applyVisitor - 生成二维码Token...");
            String qrcodeToken = generateQrcodeToken(currentUser.getId(), visitorName, visitStartTime);
            
            // 创建预约记录
            System.out.println("[VisitorApiServlet] applyVisitor - 创建预约记录...");
            VisitorAppointment appointment = new VisitorAppointment();
            appointment.setStudentId(currentUser.getId());
            appointment.setStudentName(currentUser.getName());
            appointment.setDormitoryNo(currentUser.getDormitoryNo());
            appointment.setVisitorName(visitorName);
            appointment.setVisitorIdCard(encryptedIdCard);
            appointment.setVisitorPhone(visitorPhone);
            appointment.setVisitStartTime(visitStartTime);
            appointment.setVisitEndTime(visitEndTime);
            appointment.setQrcodeToken(qrcodeToken);
            appointment.setStatus("PENDING");
            
            System.out.println("[VisitorApiServlet] applyVisitor - 调用DAO创建...");
            int id = visitorDAO.create(appointment);
            System.out.println("[VisitorApiServlet] applyVisitor - DAO返回ID: " + id);
            
            if (id > 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("id", id);
                result.put("qrcodeToken", qrcodeToken);
                System.out.println("[VisitorApiServlet] applyVisitor - 预约成功");
                sendSuccess(response, result, "预约申请提交成功");
            } else {
                System.out.println("[VisitorApiServlet] applyVisitor - 预约失败: DAO返回0");
                sendError(response, 500, "预约申请失败");
            }
            
        } catch (Exception e) {
            System.err.println("[VisitorApiServlet] applyVisitor - 异常: ");
            e.printStackTrace();
            sendError(response, 500, "系统错误: " + e.getMessage());
        }
    }

    /**
     * 获取我的预约列表
     */
    private void getMyAppointments(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            sendError(response, 401, "请先登录");
            return;
        }

        try {
            List<VisitorAppointment> appointments = visitorDAO.findByStudentId(currentUser.getId());
            sendSuccess(response, appointments, "查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            sendError(response, 500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取预约详情
     */
    private void getAppointmentDetail(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        
        User currentUser = (User) request.getSession().getAttribute("user");
        if (currentUser == null) {
            sendError(response, 401, "请先登录");
            return;
        }

        try {
            String idStr = request.getParameter("id");
            if (idStr == null) {
                sendError(response, 400, "缺少预约ID");
                return;
            }
            
            int id = Integer.parseInt(idStr);
            VisitorAppointment appointment = visitorDAO.findById(id);
            
            if (appointment == null) {
                sendError(response, 404, "预约不存在");
                return;
            }
            
            // 权限检查：只能查看自己的预约
            if (appointment.getStudentId() != currentUser.getId() && !"ADMIN".equals(currentUser.getRole())) {
                sendError(response, 403, "无权查看此预约");
                return;
            }
            
            // 解密身份证号（仅显示部分）
            String decryptedIdCard = decryptIdCard(appointment.getVisitorIdCard());
            String maskedIdCard = maskIdCard(decryptedIdCard);
            
            Map<String, Object> result = new HashMap<>();
            result.put("id", appointment.getId());
            result.put("visitorName", appointment.getVisitorName());
            result.put("visitorIdCard", maskedIdCard);
            result.put("visitorPhone", appointment.getVisitorPhone());
            result.put("visitStartTime", sdfOutput.format(appointment.getVisitStartTime()));
            result.put("visitEndTime", sdfOutput.format(appointment.getVisitEndTime()));
            result.put("status", appointment.getStatus());
            result.put("statusName", appointment.getStatusName());
            result.put("qrcodeToken", appointment.getQrcodeToken());
            result.put("approvalRemark", appointment.getApprovalRemark());
            result.put("createTime", sdfOutput.format(appointment.getCreateTime()));
            
            sendSuccess(response, result, "查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            sendError(response, 500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * AES加密身份证号
     */
    private String encryptIdCard(String idCard) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(AES_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        byte[] encrypted = cipher.doFinal(idCard.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * AES解密身份证号
     */
    private String decryptIdCard(String encryptedIdCard) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(AES_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedIdCard));
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    /**
     * 生成二维码Token（带HMAC签名）
     */
    private String generateQrcodeToken(int studentId, String visitorName, Date visitTime) throws Exception {
        // 构造原始数据
        String rawData = studentId + "|" + visitorName + "|" + visitTime.getTime() + "|" + System.currentTimeMillis();
        
        // 生成HMAC-SHA256签名
        String signature = generateHMACSignature(rawData, QR_SIGNATURE_SECRET);
        
        // 组合Token
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString((rawData + "|" + signature).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成HMAC-SHA256签名
     */
    private String generateHMACSignature(String data, String secret) throws Exception {
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(keySpec);
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * 身份证号脱敏
     */
    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) {
            return "***";
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * 发送成功响应
     */
    private void sendSuccess(HttpServletResponse response, Object data, String message) throws IOException {
        ApiResponse.success(response, message, data);
    }

    /**
     * 发送错误响应
     */
    private void sendError(HttpServletResponse response, int code, String message) throws IOException {
        ApiResponse.error(response, code, message);
    }
}
