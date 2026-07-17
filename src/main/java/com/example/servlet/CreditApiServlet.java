package com.example.servlet;

import com.example.bean.CreditLog;
import com.example.bean.CreditScore;
import com.example.dao.CreditScoreDAO;
import com.example.util.ApiResponse;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 信用积分API
 */
@WebServlet("/api/credit/*")
public class CreditApiServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private final CreditScoreDAO creditScoreDAO = new CreditScoreDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // GET /api/credit/my - 获取我的信用信息
        if ("/my".equals(pathInfo)) {
            getMyCredit(request, response);
        }
        else {
            ApiResponse.badRequest(response, "无效的请求路径");
        }
    }
    
    /**
     * 获取我的信用信息
     */
    private void getMyCredit(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            Integer studentId = (Integer) request.getAttribute("userId");
            
            CreditScore credit = creditScoreDAO.findByStudentId(studentId);
            List<CreditLog> logs = creditScoreDAO.getLogByStudentId(studentId);
            
            Map<String, Object> data = new HashMap<>();
            data.put("credit", credit);
            data.put("logs", logs);
            
            ApiResponse.success(response, data);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "查询失败: " + e.getMessage());
        }
    }
}
