package com.example.servlet;

import com.example.bean.User;
import com.example.dao.UserDAO;
import com.example.util.JwtUtil;
import com.example.util.RedisUtil;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Token刷新API接口
 */
@WebServlet("/api/auth/refresh")
public class TokenRefreshServlet extends HttpServlet {
    
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // 从请求体中获取Refresh Token
            Map<String, String> requestBody = gson.fromJson(request.getReader(), Map.class);
            String refreshToken = requestBody.get("refreshToken");
            
            if (refreshToken == null || refreshToken.trim().isEmpty()) {
                sendError(response, 400, "缺少Refresh Token");
                return;
            }
            
            // 验证Refresh Token
            io.jsonwebtoken.Claims claims = JwtUtil.validateToken(refreshToken);
            
            if (claims == null) {
                sendError(response, 401, "Refresh Token无效或已过期");
                return;
            }
            
            // 检查Token类型是否为refresh
            String tokenType = claims.get("type", String.class);
            if (!"refresh".equals(tokenType)) {
                sendError(response, 400, "无效的Token类型");
                return;
            }
            
            // 从Token中获取用户信息
            Integer userId = claims.get("userId", Integer.class);
            String username = claims.getSubject();
            
            if (userId == null || username == null) {
                sendError(response, 401, "Token信息不完整");
                return;
            }
            
            // 检查Redis中是否有该用户的Refresh Token记录（用于实现登出功能）
            String redisKey = "refresh_token:" + userId;
            String storedToken = RedisUtil.get(redisKey);
            
            if (storedToken != null && !storedToken.equals(refreshToken)) {
                // Token已被替换（用户在另一处登录），拒绝刷新
                sendError(response, 401, "Token已被撤销，请重新登录");
                return;
            }
            
            // 查询用户信息（确保用户仍然存在且状态正常）
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserById(userId);
            
            if (user == null) {
                sendError(response, 401, "用户不存在");
                return;
            }
            
            if (user.getStatus() != 1) {
                sendError(response, 403, "账户已被禁用");
                return;
            }
            
            // 生成新的Access Token
            String newAccessToken = JwtUtil.generateAccessToken(
                user.getId(), 
                user.getUsername(), 
                user.getRole()
            );
            
            // 生成新的Refresh Token
            String newRefreshToken = JwtUtil.generateRefreshToken(
                user.getId(), 
                user.getUsername()
            );
            
            // 将新的Refresh Token存入Redis（7天过期）
            RedisUtil.setex(redisKey, 7 * 24 * 60 * 60, newRefreshToken);
            
            // 返回新的Token
            Map<String, Object> result = new HashMap<>();
            result.put("accessToken", newAccessToken);
            result.put("refreshToken", newRefreshToken);
            result.put("expiresIn", 7200); // Access Token过期时间（秒）
            
            sendSuccess(response, result, "Token刷新成功");
            
        } catch (Exception e) {
            e.printStackTrace();
            sendError(response, 500, "系统错误: " + e.getMessage());
        }
    }

    /**
     * 发送成功响应
     */
    private void sendSuccess(HttpServletResponse response, Object data, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        
        response.getWriter().write(gson.toJson(result));
    }

    /**
     * 发送错误响应
     */
    private void sendError(HttpServletResponse response, int code, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(code);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", code);
        result.put("message", message);
        result.put("data", null);
        
        response.getWriter().write(gson.toJson(result));
    }
}
