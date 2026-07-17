package com.example.servlet;

import com.example.bean.RepairOrder;
import com.example.bean.User;
import com.example.dao.RepairOrderDAO;
import com.example.dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/repair")
public class RepairServlet extends HttpServlet {
    private RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if (action == null) {
            action = "list";
        }
        
        // 调试信息：打印请求参数
        System.out.println("[DEBUG] RepairServlet doGet - action: " + action);
        
        switch (action) {
            case "list":
                listOrders(request, response);
                break;
            case "myList":
                myOrders(request, response);
                break;
            case "pending":
                pendingOrders(request, response);
                break;
            case "detail":
                orderDetail(request, response);
                break;
            case "create":
                showCreateForm(request, response);
                break;
            case "accept":
                acceptOrder(request, response);
                break;
            case "updateStatus":
                updateStatus(request, response);
                break;
            case "rate":
                rateOrder(request, response);
                break;
            default:
                response.sendRedirect("repair?action=list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if (action == null) {
            response.sendRedirect("repair?action=list");
            return;
        }
        
        switch (action) {
            case "create":
                createOrder(request, response);
                break;
            case "cancel":
                cancelOrder(request, response);
                break;
            case "accept":
                acceptOrder(request, response);
                break;
            case "updateStatus":
                updateStatus(request, response);
                break;
            case "rate":
                rateOrder(request, response);
                break;
            default:
                response.sendRedirect("repair?action=list");
        }
    }

    /**
     * 查看所有报修单(管理员)
     */
    private void listOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        // 只有管理员可以查看所有报修
        if (!"ADMIN".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
            return;
        }
        
        // 获取所有报修单(不限状态)
        List<RepairOrder> orders = repairOrderDAO.getAllOrders();
        request.setAttribute("orders", orders);
        request.getRequestDispatcher("repairList.jsp").forward(request, response);
    }

    /**
     * 查看我的报修单(学生)
     */
    private void myOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        String status = request.getParameter("status");
        
        List<RepairOrder> orders = repairOrderDAO.getOrdersByStudentId(user.getId(), status);
        request.setAttribute("orders", orders);
        request.setAttribute("currentStatus", status);
        request.getRequestDispatcher("myRepairList.jsp").forward(request, response);
    }

    /**
     * 查看待处理报修单(维修人员)
     */
    private void pendingOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // 验证维修人员权限
        if (!"REPAIR".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有维修人员可以访问");
            return;
        }
        
        // 获取所有待处理的报修单
        List<RepairOrder> pendingOrders = repairOrderDAO.getPendingOrders();
        
        // 获取我接单的报修单
        List<RepairOrder> myOrders = repairOrderDAO.getOrdersByRepairmanId(user.getId(), null);
        
        // 统计数据
        int pendingCount = pendingOrders.size();
        int inProgressCount = 0;
        int completedCount = 0;
        
        for (RepairOrder order : myOrders) {
            if ("IN_PROGRESS".equals(order.getStatus())) {
                inProgressCount++;
            } else if ("COMPLETED".equals(order.getStatus())) {
                completedCount++;
            }
        }
        
        int totalCount = pendingCount + myOrders.size();
        
        request.setAttribute("pendingOrders", pendingOrders);
        request.setAttribute("myOrders", myOrders);
        request.setAttribute("pendingCount", pendingCount);
        request.setAttribute("inProgressCount", inProgressCount);
        request.setAttribute("completedCount", completedCount);
        request.setAttribute("totalCount", totalCount);
        request.getRequestDispatcher("repairmanDashboard.jsp").forward(request, response);
    }

    /**
     * 查看报修单详情
     */
    private void orderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendRedirect("repair?action=list");
            return;
        }
        
        int orderId = Integer.parseInt(idStr);
        RepairOrder order = repairOrderDAO.getOrderById(orderId);
        
        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "报修单不存在");
            return;
        }
        
        request.setAttribute("order", order);
        request.getRequestDispatcher("repairDetail.jsp").forward(request, response);
    }

    /**
     * 显示创建报修单表单
     */
    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        request.getRequestDispatcher("createRepair.jsp").forward(request, response);
    }

    /**
     * 创建报修单
     */
    private void createOrder(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        String category = request.getParameter("category");
        String description = request.getParameter("description");
        String images = request.getParameter("images");
        
        if (category == null || description == null || category.isEmpty() || description.isEmpty()) {
            request.setAttribute("error", "请填写完整信息");
            request.getRequestDispatcher("createRepair.jsp").forward(request, response);
            return;
        }
        
        RepairOrder order = new RepairOrder();
        order.setStudentId(user.getId());
        order.setStudentName(user.getName());
        order.setDormitoryNo(user.getDormitoryNo());
        order.setContactPhone(user.getPhone());
        order.setCategory(category);
        order.setDescription(description);
        order.setImages(images);
        order.setStatus("PENDING");
        
        int orderId = repairOrderDAO.createRepairOrder(order);
        
        if (orderId > 0) {
            response.sendRedirect("repair?action=myList&success=1");
        } else {
            request.setAttribute("error", "报修提交失败，请稍后重试");
            request.getRequestDispatcher("createRepair.jsp").forward(request, response);
        }
    }

    /**
     * 取消报修单
     */
    private void cancelOrder(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // 只有学生可以取消自己的报修单
        if (!"STUDENT".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
            return;
        }
        
        String idStr = request.getParameter("id");
        String reason = request.getParameter("reason");
        
        if (idStr == null) {
            response.sendRedirect("repair?action=myList");
            return;
        }
        
        int orderId = Integer.parseInt(idStr);
        
        // 验证报修单是否属于当前学生
        RepairOrder order = repairOrderDAO.getOrderById(orderId);
        if (order == null || order.getStudentId() != user.getId()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "无权操作此报修单");
            return;
        }
        
        // 只有PENDING状态的报修单可以取消
        if (!"PENDING".equals(order.getStatus())) {
            response.sendRedirect("repair?action=myList&error=only_pending_can_cancel");
            return;
        }
        
        repairOrderDAO.cancelOrder(orderId, reason != null ? reason : "用户取消");
        
        response.sendRedirect("repair?action=myList&success=cancelled");
    }

    /**
     * 接单(维修人员)
     */
    private void acceptOrder(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // 调试信息：打印用户角色
        System.out.println("[DEBUG] acceptOrder - User: " + user.getUsername() + ", Role: " + user.getRole());
        
        // 验证维修人员或管理员权限
        if (!"REPAIR".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
            System.out.println("[ERROR] 权限不足 - 当前角色: " + user.getRole());
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有维修人员可以接单。当前角色: " + user.getRole());
            return;
        }
        
        String idStr = request.getParameter("id");
        
        if (idStr == null) {
            response.sendRedirect("repair?action=pending");
            return;
        }
        
        int orderId = Integer.parseInt(idStr);
        
        // 验证工单是否存在且为待处理状态
        RepairOrder order = repairOrderDAO.getOrderById(orderId);
        if (order == null) {
            response.sendRedirect("repair?action=pending&error=order_not_found");
            return;
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            response.sendRedirect("repair?action=pending&error=order_already_assigned");
            return;
        }
        
        repairOrderDAO.assignRepairman(orderId, user.getId(), user.getName());
        
        response.sendRedirect("repair?action=pending&success=accepted");
    }

    /**
     * 更新报修单状态(维修人员)
     */
    private void updateStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // 验证维修人员或管理员权限
        if (!"REPAIR".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有维修人员可以更新状态");
            return;
        }
        
        String idStr = request.getParameter("id");
        String status = request.getParameter("status");
        
        if (idStr == null || status == null) {
            response.sendRedirect("repair?action=pending");
            return;
        }
        
        int orderId = Integer.parseInt(idStr);
        
        // 验证工单是否存在
        RepairOrder order = repairOrderDAO.getOrderById(orderId);
        if (order == null) {
            response.sendRedirect("repair?action=pending&error=order_not_found");
            return;
        }
        
        // 如果是维修人员，只能更新自己接单的工单
        if ("REPAIR".equals(user.getRole())) {
            if (order.getAssignedRepairmanId() == null || order.getAssignedRepairmanId() != user.getId()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "只能更新自己接单的工单");
                return;
            }
        }
        
        repairOrderDAO.updateOrderStatus(orderId, status);
        
        response.sendRedirect("repair?action=pending&success=status_updated");
    }

    /**
     * 评价报修单(学生)
     */
    private void rateOrder(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }
        
        String idStr = request.getParameter("id");
        String ratingStr = request.getParameter("rating");
        String feedback = request.getParameter("feedback");
        
        if (idStr == null || ratingStr == null) {
            response.sendRedirect("repair?action=myList");
            return;
        }
        
        int orderId = Integer.parseInt(idStr);
        int rating = Integer.parseInt(ratingStr);
        
        repairOrderDAO.rateOrder(orderId, rating, feedback);
        
        response.sendRedirect("repair?action=myList");
    }
}
