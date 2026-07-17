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

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 检查用户是否登录
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // 从数据库重新获取最新用户信息
        User latestUser = userDAO.getUserById(user.getId());
        if (latestUser != null) {
            request.setAttribute("user", latestUser);
            // 更新session中的用户信息
            session.setAttribute("user", latestUser);
        }
        
        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 先设置请求编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
            
        // 检查用户是否登录
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            out.print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
            
        User currentUser = (User) session.getAttribute("user");
            
        // 获取表单数据
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        
        System.out.println("[ProfileServlet] 收到更新请求");
        System.out.println("[ProfileServlet] name: " + name);
        System.out.println("[ProfileServlet] phone: " + phone);
            
        // 验证参数
        if (name == null || name.trim().isEmpty()) {
            System.out.println("[ProfileServlet] 姓名为空");
            out.print("{\"success\":false,\"message\":\"姓名不能为空\"}");
            return;
        }
        
        if (phone == null || phone.trim().isEmpty()) {
            System.out.println("[ProfileServlet] 手机号为空");
            out.print("{\"success\":false,\"message\":\"手机号不能为空\"}");
            return;
        }
            
        // 更新用户信息
        User user = new User();
        user.setId(currentUser.getId());
        user.setName(name.trim());
        user.setPhone(phone.trim());
        user.setAvatar(currentUser.getAvatar());
        user.setIdCard(currentUser.getIdCard());
        user.setDormitoryNo(currentUser.getDormitoryNo());
        user.setDepartment(currentUser.getDepartment());
        
        System.out.println("[ProfileServlet] 准备更新用户: ID=" + user.getId() + ", name=" + user.getName() + ", phone=" + user.getPhone());
            
        try {
            userDAO.updateUser(user);
                
            // 更新session中的用户信息
            User updatedUser = userDAO.getUserById(currentUser.getId());
            session.setAttribute("user", updatedUser);
                
            System.out.println("[ProfileServlet] 用户信息更新成功");
            out.print("{\"success\":true,\"message\":\"个人信息更新成功\"}");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("[ProfileServlet] 更新失败: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"更新失败:" + e.getMessage() + "\"}");
        }
    }
}
