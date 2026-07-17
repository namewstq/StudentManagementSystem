package com.example.servlet;

import com.example.bean.Device;
import com.example.bean.User;
import com.example.dao.DeviceDAO;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 设备管理Servlet
 */
@WebServlet("/api/devices/*")
public class DeviceServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final DeviceDAO deviceDAO = new DeviceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(401);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        User user = (User) session.getAttribute("user");
        
        // 只有管理员可以访问设备管理
        if (!"ADMIN".equals(user.getRole())) {
            resp.setStatus(403);
            gson.toJson(Map.of("success", false, "message", "权限不足"), resp.getWriter());
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/devices - 获取所有设备
                String type = req.getParameter("type");
                String status = req.getParameter("status");

                List<Device> devices;
                if (type != null && !type.isEmpty()) {
                    devices = deviceDAO.findByType(type);
                } else {
                    devices = deviceDAO.findAll();
                }

                // 状态过滤
                if (status != null && !status.isEmpty()) {
                    int statusCode = Integer.parseInt(status);
                    devices = devices.stream()
                            .filter(d -> d.getStatus() == statusCode)
                            .toList();
                }

                gson.toJson(Map.of("success", true, "data", devices), resp.getWriter());
            } else {
                resp.setStatus(404);
                gson.toJson(Map.of("success", false, "message", "接口不存在"), resp.getWriter());
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            gson.toJson(Map.of("success", false, "message", "服务器错误: " + e.getMessage()), resp.getWriter());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(401);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equals(user.getRole())) {
            resp.setStatus(403);
            gson.toJson(Map.of("success", false, "message", "权限不足"), resp.getWriter());
            return;
        }

        try {
            // 解析请求体
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = req.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> requestData = gson.fromJson(sb.toString(), Map.class);
            
            String deviceId = (String) requestData.get("deviceId");
            String deviceName = (String) requestData.get("deviceName");
            String deviceType = (String) requestData.get("deviceType");
            String ipAddress = (String) requestData.get("ipAddress");
            
            if (deviceId == null || deviceId.isEmpty()) {
                resp.setStatus(400);
                gson.toJson(Map.of("success", false, "message", "设备ID不能为空"), resp.getWriter());
                return;
            }
            
            Device device = new Device();
            device.setDeviceId(deviceId);
            device.setDeviceName(deviceName);
            device.setDeviceType(deviceType);
            device.setIpAddress(ipAddress);
            device.setStatus(1); // 默认在线
            
            int id = deviceDAO.insert(device);
            
            if (id > 0) {
                gson.toJson(Map.of("success", true, "message", "添加成功", "data", Map.of("id", id)), resp.getWriter());
            } else {
                resp.setStatus(500);
                gson.toJson(Map.of("success", false, "message", "添加失败"), resp.getWriter());
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            gson.toJson(Map.of("success", false, "message", "服务器错误: " + e.getMessage()), resp.getWriter());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(401);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equals(user.getRole())) {
            resp.setStatus(403);
            gson.toJson(Map.of("success", false, "message", "权限不足"), resp.getWriter());
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || !pathInfo.matches("/\\d+/status")) {
            resp.setStatus(404);
            gson.toJson(Map.of("success", false, "message", "接口不存在"), resp.getWriter());
            return;
        }

        try {
            // 解析设备ID
            String deviceId = pathInfo.split("/")[1];
            
            // 解析请求体
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = req.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> requestData = gson.fromJson(sb.toString(), Map.class);
            
            int status = ((Number) requestData.get("status")).intValue();
            
            boolean success = deviceDAO.updateStatus(deviceId, status);
            
            if (success) {
                gson.toJson(Map.of("success", true, "message", "更新成功"), resp.getWriter());
            } else {
                resp.setStatus(500);
                gson.toJson(Map.of("success", false, "message", "更新失败"), resp.getWriter());
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            gson.toJson(Map.of("success", false, "message", "服务器错误: " + e.getMessage()), resp.getWriter());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(401);
            gson.toJson(Map.of("success", false, "message", "未登录"), resp.getWriter());
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"ADMIN".equals(user.getRole())) {
            resp.setStatus(403);
            gson.toJson(Map.of("success", false, "message", "权限不足"), resp.getWriter());
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(400);
            gson.toJson(Map.of("success", false, "message", "请提供设备ID"), resp.getWriter());
            return;
        }

        try {
            String deviceId = pathInfo.substring(1);
            
            boolean success = deviceDAO.delete(deviceId);
            
            if (success) {
                gson.toJson(Map.of("success", true, "message", "删除成功"), resp.getWriter());
            } else {
                resp.setStatus(500);
                gson.toJson(Map.of("success", false, "message", "删除失败"), resp.getWriter());
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            gson.toJson(Map.of("success", false, "message", "服务器错误: " + e.getMessage()), resp.getWriter());
        }
    }
}
