package com.example.servlet;

import com.example.bean.User;
import com.example.dao.UserDAO;
import com.example.util.ApiHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/auth/*")
public class MobileAuthServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String pathInfo = request.getPathInfo();
        
        if ("/login".equals(pathInfo)) {
            mobileLogin(request, response);
        } else {
            ApiHelper.sendJsonResponse(response, false, "未知的API路径", null);
        }
    }
    
    private void mobileLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        if (username == null || password == null) {
            ApiHelper.sendJsonResponse(response, false, "用户名和密码不能为空", null);
            return;
        }
        
        User user = userDAO.login(username, password);
        
        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            
            String sessionId = session.getId();
            
            StringBuilder data = new StringBuilder();
            data.append("{");
            data.append("\"userId\":").append(user.getId()).append(",");
            data.append("\"username\":\"").append(user.getUsername()).append("\",");
            data.append("\"name\":\"").append(user.getName()).append("\",");
            data.append("\"role\":\"").append(user.getRole()).append("\",");
            data.append("\"phone\":\"").append(user.getPhone() != null ? user.getPhone() : "").append("\",");
            data.append("\"dormitoryNo\":\"").append(user.getDormitoryNo() != null ? user.getDormitoryNo() : "").append("\",");
            data.append("\"department\":\"").append(user.getDepartment() != null ? user.getDepartment() : "").append("\"");
            data.append("}");
            
            ApiHelper.sendJsonResponse(response, true, "登录成功", data.toString());
        } else {
            ApiHelper.sendJsonResponse(response, false, "用户名或密码错误", null);
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        
        if ("/check".equals(pathInfo)) {
            checkLogin(request, response);
        } else if ("/logout".equals(pathInfo)) {
            logout(request, response);
        } else {
            ApiHelper.sendJsonResponse(response, false, "未知的API路径", null);
        }
    }
    
    private void checkLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            StringBuilder data = new StringBuilder();
            data.append("{");
            data.append("\"userId\":").append(user.getId()).append(",");
            data.append("\"role\":\"").append(user.getRole()).append("\"");
            data.append("}");
            ApiHelper.sendJsonResponse(response, true, "已登录", data.toString());
        } else {
            ApiHelper.sendJsonResponse(response, false, "未登录", null);
        }
    }
    
    private void logout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        ApiHelper.sendJsonResponse(response, true, "退出成功", null);
    }
}
