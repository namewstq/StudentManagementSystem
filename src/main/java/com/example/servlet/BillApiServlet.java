package com.example.servlet;

import com.example.bean.Bill;
import com.example.bean.PaymentRecord;
import com.example.dao.BillDAO;
import com.example.util.ApiResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * 账单和支付API
 */
@WebServlet("/api/bills/*")
public class BillApiServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private final BillDAO billDAO = new BillDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // GET /api/bills/all - 获取所有账单（仅管理员）
        if ("/all".equals(pathInfo)) {
            getAllBills(request, response);
        }
        // GET /api/bills/my - 获取我的账单
        else if ("/my".equals(pathInfo)) {
            getMyBills(request, response);
        }
        // GET /api/bills/student/{id} - 根据学生ID获取账单（兼容旧接口）
        else if (pathInfo != null && pathInfo.startsWith("/student/")) {
            getStudentBills(request, response, pathInfo);
        }
        else {
            ApiResponse.badRequest(response, "无效的请求路径");
        }
    }
    
    /**
     * 获取所有账单（仅管理员）
     */
    private void getAllBills(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            // 获取当前登录用户信息
            Integer currentUserId = (Integer) request.getAttribute("userId");
            String userRole = (String) request.getAttribute("role");
            
            System.out.println("[BillApiServlet] getAllBills - userId: " + currentUserId + ", role: " + userRole);

            // 权限验证：只有管理员可以查看所有账单
            if (currentUserId == null) {
                ApiResponse.unauthorized(response, "未登录");
                return;
            }

            if (!"ADMIN".equals(userRole)) {
                System.out.println("[BillApiServlet] getAllBills - 权限拒绝: 用户角色=" + userRole);
                ApiResponse.forbidden(response, "无权查看所有账单");
                return;
            }

            List<Bill> bills = billDAO.findAll();
            System.out.println("[BillApiServlet] getAllBills - 成功返回 " + bills.size() + " 条账单");
            ApiResponse.success(response, bills);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取我的账单
     */
    private void getMyBills(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            Integer studentId = (Integer) request.getAttribute("userId");
            List<Bill> bills = billDAO.findByStudentId(studentId);
            ApiResponse.success(response, bills);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学生ID获取账单
     */
    private void getStudentBills(HttpServletRequest request, HttpServletResponse response, String pathInfo) 
            throws IOException {
        try {
            String[] parts = pathInfo.split("/");
            if (parts.length >= 3) {
                int studentId = Integer.parseInt(parts[2]);

                // 获取当前登录用户信息
                Integer currentUserId = (Integer) request.getAttribute("userId");
                String userRole = (String) request.getAttribute("role");
                
                System.out.println("[BillApiServlet] getStudentBills - userId: " + currentUserId + ", role: " + userRole + ", targetStudentId: " + studentId);

                // 权限验证：只有学生本人或管理员可以查看账单
                if (currentUserId == null) {
                    ApiResponse.unauthorized(response, "未登录");
                    return;
                }

                // 如果不是管理员且不是查询自己的账单，则拒绝访问
                if (!"ADMIN".equals(userRole) && !currentUserId.equals(studentId)) {
                    System.out.println("[BillApiServlet] getStudentBills - 权限拒绝");
                    ApiResponse.forbidden(response, "无权查看其他学生的账单");
                    return;
                }

                List<Bill> bills = billDAO.findByStudentId(studentId);
                System.out.println("[BillApiServlet] getStudentBills - 成功返回 " + bills.size() + " 条账单");
                ApiResponse.success(response, bills);
            } else {
                ApiResponse.badRequest(response, "缺少学生ID参数");
            }
        } catch (NumberFormatException e) {
            ApiResponse.badRequest(response, "学生ID格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
}
