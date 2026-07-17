package com.example.servlet;

import com.example.bean.User;
import com.example.dao.UserDAO;
import com.example.util.ApiResponse;
import com.example.util.JwtUtil;
import com.example.util.RedisUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录API
 */
@WebServlet("/api/login")
public class LoginApiServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCK_DURATION = 600; // 10分钟

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // 读取请求体
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            
            JsonObject json = gson.fromJson(sb.toString(), JsonObject.class);
            String username = json.get("username").getAsString();
            String password = json.get("password").getAsString();
            
            // 检查IP是否被锁定
            String clientIp = request.getRemoteAddr();
            String lockKey = "login_lock:" + clientIp;
            if (RedisUtil.exists(lockKey)) {
                ApiResponse.error(response, 429, "登录失败次数过多，请稍后再试");
                return;
            }
            
            // 查询用户
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserByUsername(username);
            
            if (user == null || user.getStatus() == 0) {
                incrementLoginAttempts(clientIp);
                ApiResponse.error(response, 401, "用户名或密码错误");
                return;
            }
            
            // 验证密码（支持BCrypt和明文）
            boolean passwordValid = false;
            if (user.getPassword().startsWith("$2a$")) {
                // BCrypt加密密码
                passwordValid = BCrypt.checkpw(password, user.getPassword());
            } else {
                // 明文密码（兼容旧数据）
                passwordValid = password.equals(user.getPassword());
            }
            
            if (!passwordValid) {
                incrementLoginAttempts(clientIp);
                ApiResponse.error(response, 401, "用户名或密码错误");
                return;
            }
            
            // 清除登录失败计数
            RedisUtil.del("login_attempts:" + clientIp);
            
            // 创建Session并保存用户信息（兼容JSP页面）
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setMaxInactiveInterval(7200); // 2小时
            
            // 生成Token
            String accessToken = JwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
            String refreshToken = JwtUtil.generateRefreshToken(user.getId(), user.getUsername());
            
            // 将Refresh Token存入Redis（7天过期）
            RedisUtil.setex("refresh_token:" + user.getId(), 604800, refreshToken);
            
            // 构建响应数据
            Map<String, Object> data = new HashMap<>();
            data.put("accessToken", accessToken);
            data.put("refreshToken", refreshToken);
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("name", user.getName());
            userInfo.put("role", user.getRole());
            userInfo.put("dormitoryNo", user.getDormitoryNo());
            userInfo.put("department", user.getDepartment());
            data.put("user", userInfo);
            
            ApiResponse.success(response, "登录成功", data);
            
        } catch (Exception e) {
            e.printStackTrace();
            // 返回JSON格式的错误信息
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(500);
            Map<String, Object> error = new HashMap<>();
            error.put("code", 500);
            error.put("message", "服务器错误: " + e.getMessage());
            error.put("data", null);
            response.getWriter().write(gson.toJson(error));
        }
    }
    
    /**
     * 增加登录失败次数
     */
    private void incrementLoginAttempts(String ip) {
        String attemptsKey = "login_attempts:" + ip;
        long attempts = RedisUtil.incr(attemptsKey);
        
        if (attempts == 1) {
            // 第一次失败，设置过期时间
            RedisUtil.setex(attemptsKey, LOCK_DURATION, String.valueOf(attempts));
        }
        
        if (attempts >= MAX_LOGIN_ATTEMPTS) {
            // 锁定IP
            RedisUtil.setex("login_lock:" + ip, LOCK_DURATION, "1");
            RedisUtil.del(attemptsKey);
        }
    }
}
