package com.example.servlet;

import com.example.bean.CreditScore;
import com.example.bean.User;
import com.example.dao.CreditScoreDAO;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

/**
 * 信用积分Servlet
 */
@WebServlet("/credit/*")
public class CreditServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final CreditScoreDAO creditScoreDAO = new CreditScoreDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/\\d+")) {
                // GET /api/credit/{studentId} - 查询信用积分
                int studentId = Integer.parseInt(pathInfo.split("/")[1]);
                CreditScore creditScore = creditScoreDAO.findByStudentId(studentId);

                if (creditScore == null) {
                    // 如果没有记录，创建默认积分
                    creditScore = new CreditScore();
                    creditScore.setStudentId(studentId);
                    creditScore.setScore(100);
                    creditScore.setLevel("优秀");
                    creditScore.setLimitStatus(0);
                }

                gson.toJson(Map.of("success", true, "data", creditScore), resp.getWriter());
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            gson.toJson(Map.of("success", false, "message", "服务器错误: " + e.getMessage()), resp.getWriter());
        }
    }
}
