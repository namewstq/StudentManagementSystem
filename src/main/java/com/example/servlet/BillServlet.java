package com.example.servlet;

import com.example.bean.Bill;
import com.example.dao.BillDAO;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/bills/*")
public class BillServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final BillDAO billDAO = new BillDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        String pathInfo = req.getPathInfo();
        
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // 获取所有账单
                List<Bill> bills = billDAO.findAll();
                gson.toJson(Map.of("success", true, "data", bills), resp.getWriter());
            } else if (pathInfo.startsWith("/student/")) {
                // 根据学生ID获取账单
                String[] parts = pathInfo.split("/");
                if (parts.length >= 3) {
                    int studentId = Integer.parseInt(parts[2]);
                    List<Bill> bills = billDAO.findByStudentId(studentId);
                    gson.toJson(Map.of("success", true, "data", bills), resp.getWriter());
                }
            } else if (pathInfo.startsWith("/dormitory/")) {
                // 根据宿舍号获取账单
                String[] parts = pathInfo.split("/");
                if (parts.length >= 3) {
                    String dormitoryNo = parts[2];
                    List<Bill> bills = billDAO.findByDormitoryNo(dormitoryNo);
                    gson.toJson(Map.of("success", true, "data", bills), resp.getWriter());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            gson.toJson(Map.of("success", false, "message", "数据库错误: " + e.getMessage()), resp.getWriter());
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            gson.toJson(Map.of("success", false, "message", "参数格式错误"), resp.getWriter());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        try {
            Map<String, Object> params = gson.fromJson(req.getReader(), Map.class);
            
            Bill bill = new Bill();
            bill.setStudentId(((Number) params.get("studentId")).intValue());
            bill.setDormitoryNo((String) params.get("dormitoryNo"));
            bill.setPeriod((String) params.get("period"));
            bill.setWaterUsage(new BigDecimal(params.get("waterUsage").toString()));
            bill.setElecUsage(new BigDecimal(params.get("elecUsage").toString()));
            bill.setPublicShareWater(new BigDecimal(params.getOrDefault("publicShareWater", "0").toString()));
            bill.setPublicShareElec(new BigDecimal(params.getOrDefault("publicShareElec", "0").toString()));
            bill.setTotalAmount(new BigDecimal(params.get("totalAmount").toString()));
            bill.setPayStatus(0); // 默认待缴费
            
            int id = billDAO.insert(bill);
            
            if (id > 0) {
                gson.toJson(Map.of("success", true, "message", "账单创建成功", "id", id), resp.getWriter());
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                gson.toJson(Map.of("success", false, "message", "账单创建失败"), resp.getWriter());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            gson.toJson(Map.of("success", false, "message", "数据库错误: " + e.getMessage()), resp.getWriter());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        try {
            Map<String, Object> params = gson.fromJson(req.getReader(), Map.class);
            int billId = ((Number) params.get("billId")).intValue();
            int payStatus = ((Number) params.get("payStatus")).intValue();
            
            boolean success = billDAO.updatePayStatus(billId, payStatus);
            
            if (success) {
                gson.toJson(Map.of("success", true, "message", "缴费状态更新成功"), resp.getWriter());
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                gson.toJson(Map.of("success", false, "message", "更新失败"), resp.getWriter());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            gson.toJson(Map.of("success", false, "message", "数据库错误: " + e.getMessage()), resp.getWriter());
        }
    }
}
