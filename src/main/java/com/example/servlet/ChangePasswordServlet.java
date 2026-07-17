package com.example.servlet;

import com.example.bean.User;
import com.example.dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/changePassword")
public class ChangePasswordServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 检查用户是否登录
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        
        request.getRequestDispatcher("changePassword.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 设置请求编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        // 检查用户是否登录
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            out.print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");
        
        System.out.println("[ChangePasswordServlet] 收到密码修改请求");
        System.out.println("[ChangePasswordServlet] oldPassword: " + oldPassword);
        System.out.println("[ChangePasswordServlet] newPassword: " + newPassword);
        
        // 验证参数
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            out.print("{\"success\":false,\"message\":\"请输入原密码\"}");
            return;
        }
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            out.print("{\"success\":false,\"message\":\"请输入新密码\"}");
            return;
        }
        
        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            out.print("{\"success\":false,\"message\":\"请确认新密码\"}");
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            out.print("{\"success\":false,\"message\":\"两次输入的新密码不一致\"}");
            return;
        }
        
        if (newPassword.length() < 6) {
            out.print("{\"success\":false,\"message\":\"新密码长度不能少于6位\"}");
            return;
        }
        
        // 验证旧密码
        UserDAO userDAO = new UserDAO();
        if (!userDAO.verifyPassword(user.getId(), oldPassword)) {
            out.print("{\"success\":false,\"message\":\"原密码错误\"}");
            return;
        }
        
        // 更新密码
        try {
            userDAO.updatePassword(user.getId(), newPassword);
            System.out.println("[ChangePasswordServlet] 密码修改成功");
            out.print("{\"success\":true,\"message\":\"密码修改成功\"}");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("[ChangePasswordServlet] 密码修改失败: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"密码修改失败:" + e.getMessage() + "\"}");
        }
    }
}
