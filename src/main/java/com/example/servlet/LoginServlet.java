//package com.example.servlet;
//
//import com.example.bean.User;
//import com.example.dao.UserDAO;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.*;
//
//import java.io.*;
//
//@WebServlet("/login")
//public class LoginServlet extends HttpServlet {
//    private static final String COUNT_FILE = "logincount.txt";
//    private static final int COOKIE_MAX_AGE = 3 * 24 * 60 * 60; // 3天
//
//    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        Cookie[] cookies = request.getCookies();
//        if (cookies != null) {
//            for (Cookie cookie : cookies) {
//                if ("user".equals(cookie.getName())) {
//                    String[] parts = cookie.getValue().split(":");
//                    if (parts.length == 2) {
//                        UserDAO dao = new UserDAO();
//                        User user = dao.login(parts[0], parts[1]);
//                        if (user != null) {
//                            HttpSession session = request.getSession();
//                            session.setAttribute("user", user);
//                            incrementLoginCount(request);
//                            response.sendRedirect("student?action=list");
//                            return;
//                        }
//                    }
//                }
//            }
//        }
//        request.getRequestDispatcher("login.jsp").forward(request, response);
//    }
//
//    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        String username = request.getParameter("username");
//        String password = request.getParameter("password");
//        String remember = request.getParameter("remember");
//// 在 LoginServlet 的 doPost 方法中，登录成功后添加以下代码
//        String countFile = getServletContext().getRealPath("/") + "logincount.txt";
//        try {
//    // 读取当前计数
//    int loginCount = 0;
//    try (BufferedReader reader = new BufferedReader(new FileReader(countFile))) {
//        String line = reader.readLine();
//        if (line != null) loginCount = Integer.parseInt(line);
//    } catch (Exception e) {
//        // 如果读取失败，默认为0
//    }
//        // 增加计数
//    loginCount++;
//        // 写回文件
//    try (FileWriter writer = new FileWriter(countFile)) {
//        writer.write(String.valueOf(loginCount));
//    }
//} catch (Exception e) {
//    // 忽略写入错误
//}
//
//        UserDAO dao = new UserDAO();
//        User user = dao.login(username, password);
//        if (user != null) {
//            HttpSession session = request.getSession();
//            session.setAttribute("user", user);
//            incrementLoginCount(request);
//            if ("on".equals(remember)) {
//                Cookie cookie = new Cookie("user", username + ":" + password);
//                cookie.setMaxAge(COOKIE_MAX_AGE);
//                response.addCookie(cookie);
//            }
//            response.sendRedirect("student?action=list");
//        } else {
//            request.setAttribute("error", "用户名或密码错误");
//            request.getRequestDispatcher("login.jsp").forward(request, response);
//        }
//    }
//
//    private void incrementLoginCount(HttpServletRequest request) {
//        String filePath = request.getServletContext().getRealPath("/") + COUNT_FILE;
//        int count = getLoginCount(filePath) + 1;
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
//            writer.write(String.valueOf(count));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    private int getLoginCount(String filePath) {
//        File file = new File(filePath);
//        if (!file.exists()) {
//            try {
//                file.createNewFile();
//                BufferedWriter writer = new BufferedWriter(new FileWriter(file));
//                writer.write("0");
//                writer.close();
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//            return 0;
//        }
//        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
//            String line = reader.readLine();
//            if (line != null) {
//                return Integer.parseInt(line);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//}
package com.example.servlet;

import com.example.bean.User;
import com.example.dao.UserDAO;
import com.example.util.RedisUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final String COUNT_FILE = "logincount.txt";
    private static final int COOKIE_MAX_AGE = 3 * 24 * 60 * 60; // 3天
    private static final int MAX_LOGIN_ATTEMPTS = 5; // 最大登录尝试次数
    private static final int LOCK_DURATION = 600; // 锁定时长（秒）

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 检查是否已经登录
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            // 根据角色跳转到不同页面
            String redirectUrl = getRedirectUrlByRole(user.getRole());
            response.sendRedirect(redirectUrl);
            return;
        }

        // 检查自动登录
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("user".equals(cookie.getName())) {
                    String[] parts = cookie.getValue().split(":");
                    if (parts.length == 2) {
                        UserDAO dao = new UserDAO();
                        User user = dao.login(parts[0], parts[1]);
                        if (user != null) {
                            session = request.getSession();
                            session.setAttribute("user", user);
                            updateLoginCount(request);
                            String redirectUrl = getRedirectUrlByRole(user.getRole());
                            response.sendRedirect(redirectUrl);
                            return;
                        }
                    }
                }
            }
        }
        
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");

        // 获取客户端IP地址
        String clientIp = getClientIp(request);
        
        // 检查IP是否被锁定
        if (isIpLocked(clientIp)) {
            request.setAttribute("error", "由于多次登录失败，您的IP已被锁定，请10分钟后再试");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        UserDAO dao = new UserDAO();
        User user = dao.login(username, password);
        
        if (user != null) {
            // 登录成功，清除失败计数
            clearLoginAttempts(clientIp);
            
            // 登录成功后更新登录计数
            updateLoginCount(request);
            
            // 创建会话
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            
            // 如果选择了记住我，设置Cookie
            if ("on".equals(remember)) {
                Cookie cookie = new Cookie("user", username + ":" + password);
                cookie.setMaxAge(COOKIE_MAX_AGE);
                cookie.setPath("/");
                response.addCookie(cookie);
            }
            
            // 根据角色跳转到不同页面
            String redirectUrl = getRedirectUrlByRole(user.getRole());
            response.sendRedirect(redirectUrl);
        } else {
            // 登录失败，记录失败次数
            recordLoginAttempt(clientIp);
            
            int attempts = getLoginAttempts(clientIp);
            int remainingAttempts = MAX_LOGIN_ATTEMPTS - attempts;
            
            if (remainingAttempts <= 0) {
                request.setAttribute("error", "登录失败次数过多，IP已被锁定10分钟");
            } else {
                request.setAttribute("error", "用户名或密码错误（还剩" + remainingAttempts + "次尝试机会）");
            }
            
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    /**
     * 根据用户角色获取重定向URL
     */
    private String getRedirectUrlByRole(String role) {
        if (role == null) {
            return "repair?action=list";
        }
        
        switch (role) {
            case "STUDENT":
                return "repair?action=myList";  // 学生跳转到我的报修列表
            case "REPAIR":
                return "repair?action=pending";  // 维修人员跳转到待处理报修
            case "ADMIN":
                return "user?action=list";  // 管理员跳转到用户管理
            default:
                return "repair?action=list";
        }
    }

    /**
     * 更新登录计数
     */
    private void updateLoginCount(HttpServletRequest request) {
        String countFile ="D:/users/java web/01-Test/StudentManagementSystem/src/main/webapp/logincount.txt";
        System.out.println("Login count file path: " + countFile);
        int loginCount = 0;
        File file = new File(countFile);
        System.out.println("Login count file: " + file.getAbsolutePath());

        // 读取当前登录次数
        try (BufferedReader reader = new BufferedReader(new FileReader(countFile))) {
            String line = reader.readLine();
            System.out.println("Current count in file: " + line);
            if (line != null) {
                loginCount = Integer.parseInt(line);
            }
        } catch (Exception e) {
            System.out.println("Error reading login count file: " + e.getMessage());
            e.printStackTrace();
        }

        // 增加计数并写回文件
        loginCount++;
        System.out.println("New count to write: " + loginCount);

        try (FileWriter writer = new FileWriter(countFile)) {
            writer.write(String.valueOf(loginCount));
            System.out.println("Successfully wrote count to file");
        } catch (Exception e) {
            System.out.println("Error writing login count file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多个IP的情况（取第一个）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 检查IP是否被锁定
     */
    private boolean isIpLocked(String ip) {
        String lockKey = "login:lock:" + ip;
        return RedisUtil.exists(lockKey);
    }

    /**
     * 记录登录尝试
     */
    private void recordLoginAttempt(String ip) {
        String attemptsKey = "login:attempts:" + ip;
        String lockKey = "login:lock:" + ip;
        
        long attempts = RedisUtil.incr(attemptsKey);
        
        // 设置过期时间（10分钟）
        if (attempts == 1) {
            RedisUtil.setex(attemptsKey, LOCK_DURATION, String.valueOf(attempts));
        }
        
        // 如果达到最大尝试次数，锁定IP
        if (attempts >= MAX_LOGIN_ATTEMPTS) {
            RedisUtil.setex(lockKey, LOCK_DURATION, "locked");
        }
    }

    /**
     * 获取登录尝试次数
     */
    private int getLoginAttempts(String ip) {
        String attemptsKey = "login:attempts:" + ip;
        String attemptsStr = RedisUtil.get(attemptsKey);
        if (attemptsStr == null) {
            return 0;
        }
        try {
            return Integer.parseInt(attemptsStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * 清除登录尝试计数
     */
    private void clearLoginAttempts(String ip) {
        String attemptsKey = "login:attempts:" + ip;
        String lockKey = "login:lock:" + ip;
        RedisUtil.del(attemptsKey);
        RedisUtil.del(lockKey);
    }
}


