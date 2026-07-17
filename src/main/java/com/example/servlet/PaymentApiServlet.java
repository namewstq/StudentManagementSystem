package com.example.servlet;

import com.example.bean.Bill;
import com.example.bean.CreditScore;
import com.example.bean.PaymentRecord;
import com.example.dao.BillDAO;
import com.example.dao.CreditScoreDAO;
import com.example.util.ApiResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付API
 */
@WebServlet("/api/payment/*")
public class PaymentApiServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private final BillDAO billDAO = new BillDAO();
    private final CreditScoreDAO creditScoreDAO = new CreditScoreDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // POST /api/payment/pay - 缴费
        if ("/pay".equals(pathInfo)) {
            payBill(request, response);
        }
        else {
            ApiResponse.badRequest(response, "无效的请求路径");
        }
    }
    
    /**
     * 缴费
     */
    private void payBill(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        try {
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            
            JsonObject json = gson.fromJson(sb.toString(), JsonObject.class);
            int billId = json.get("billId").getAsInt();
            String payMethod = json.get("payMethod").getAsString();
            
            Integer studentId = (Integer) request.getAttribute("userId");
            
            // 查询账单
            Bill bill = billDAO.findById(billId);
            if (bill == null) {
                ApiResponse.notFound(response, "账单不存在");
                return;
            }
            
            if (!studentId.equals(bill.getStudentId())) {
                ApiResponse.forbidden(response, "无权操作此账单");
                return;
            }
            
            if (bill.getPayStatus() == 1) {
                ApiResponse.badRequest(response, "账单已缴费");
                return;
            }
            
            // 生成交易号（模拟）
            String transactionNo = "TXN" + System.currentTimeMillis();
            
            // 创建支付记录
            PaymentRecord payment = new PaymentRecord();
            payment.setBillId(billId);
            payment.setStudentId(studentId);
            payment.setAmount(bill.getTotalAmount());
            payment.setPayMethod(payMethod);
            payment.setTransactionNo(transactionNo);
            payment.setPayTime(new Date());
            
            // TODO: 保存支付记录到数据库
            
            // 更新账单状态
            billDAO.updatePayStatus(billId, 1, new Timestamp(System.currentTimeMillis()));
            
            // 增加信用积分
            CreditScore credit = creditScoreDAO.findByStudentId(studentId);
            if (credit != null) {
                creditScoreDAO.addScore(studentId, 5, "PAYMENT", "缴费加分", null);
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("transactionNo", transactionNo);
            data.put("amount", bill.getTotalAmount());
            data.put("payTime", new Date());
            
            ApiResponse.success(response, "缴费成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse.serverError(response, "缴费失败: " + e.getMessage());
        }
    }
}
