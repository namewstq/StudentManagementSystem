package com.example.servlet;

import com.example.bean.User;
import com.example.dao.UserDAO;
import com.example.util.ApiResponse;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/users")
public class UserApiServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 检查登录状态
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            ApiResponse.unauthorized(response, "请先登录");
            return;
        }
        
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equals(currentUser.getRole())) {
            ApiResponse.forbidden(response, "权限不足");
            return;
        }
        
        // 获取角色筛选参数
        String role = request.getParameter("role");
        List<User> users;
        
        if (role != null && !role.isEmpty()) {
            users = userDAO.getUsersByRole(role);
        } else {
            users = userDAO.getAllUsers();
        }
        
        ApiResponse.success(response, users);
    }
}
