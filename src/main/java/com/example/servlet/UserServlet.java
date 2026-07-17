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
import java.util.List;

@WebServlet("/user")
public class UserServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if (action == null) {
            action = "list";
        }
        
        switch (action) {
            case "list":
                listUsers(request, response);
                break;
            case "delete":
                deleteUser(request, response);
                break;
            case "edit":
                editUser(request, response);
                break;
            default:
                response.sendRedirect("user?action=list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if (action == null) {
            response.sendRedirect("user?action=list");
            return;
        }
        
        switch (action) {
            case "add":
                addUser(request, response);
                break;
            case "update":
                updateUser(request, response);
                break;
            default:
                response.sendRedirect("user?action=list");
        }
    }

    /**
     * 用户列表(管理员)
     */
    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
            return;
        }
        
        String role = request.getParameter("role");
        List<User> users;
        
        if (role != null && !role.isEmpty()) {
            users = userDAO.getUsersByRole(role);
        } else {
            users = userDAO.getAllUsers();
        }
        
        request.setAttribute("users", users);
        request.setAttribute("selectedRole", role); // 传递选中的角色
        request.getRequestDispatcher("adminUserList.jsp").forward(request, response);
    }

    /**
     * 编辑用户页面
     */
    private void editUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User currentUser = (User) session.getAttribute("user");
        if (!"ADMIN".equals(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
            return;
        }
        
        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendRedirect("user?action=list");
            return;
        }
        
        int userId = Integer.parseInt(idStr);
        User user = userDAO.getUserById(userId);
        
        if (user == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "用户不存在");
            return;
        }
        
        request.setAttribute("user", user);
        request.getRequestDispatcher("editUser.jsp").forward(request, response);
    }

    /**
     * 删除用户
     */
    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        String idStr = request.getParameter("id");
        if (idStr != null) {
            int userId = Integer.parseInt(idStr);
            userDAO.deleteUser(userId);
        }
        
        response.sendRedirect("user?action=list");
    }

    /**
     * 添加用户
     */
    private void addUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String idCard = request.getParameter("idCard");
        String role = request.getParameter("role");
        String dormitoryNo = request.getParameter("dormitoryNo");
        String department = request.getParameter("department");
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setName(name);
        user.setPhone(phone);
        user.setIdCard(idCard);
        user.setRole(role);
        user.setDormitoryNo(dormitoryNo);
        user.setDepartment(department);
        user.setStatus(1);
        
        userDAO.addUser(user);
        response.sendRedirect("user?action=list");
    }

    /**
     * 更新用户
     */
    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendRedirect("user?action=list");
            return;
        }
        
        int userId = Integer.parseInt(idStr);
        User user = userDAO.getUserById(userId);
        
        if (user != null) {
            user.setName(request.getParameter("name"));
            user.setPhone(request.getParameter("phone"));
            user.setIdCard(request.getParameter("idCard"));
            user.setDormitoryNo(request.getParameter("dormitoryNo"));
            user.setDepartment(request.getParameter("department"));
            user.setStatus(Integer.parseInt(request.getParameter("status")));
            
            userDAO.updateUser(user);
        }
        
        response.sendRedirect("user?action=list");
    }
}
