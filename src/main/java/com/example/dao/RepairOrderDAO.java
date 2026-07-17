package com.example.dao;

import com.example.bean.RepairOrder;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepairOrderDAO extends BaseDAO {

    /**
     * 创建报修单
     */
    public int createRepairOrder(RepairOrder order) {
        String sql = "INSERT INTO repair_orders (student_id, student_name, dormitory_no, contact_phone, category, description, images, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, order.getStudentId());
            pstmt.setString(2, order.getStudentName());
            pstmt.setString(3, order.getDormitoryNo());
            pstmt.setString(4, order.getContactPhone());
            pstmt.setString(5, order.getCategory());
            pstmt.setString(6, order.getDescription());
            pstmt.setString(7, order.getImages());
            pstmt.setString(8, order.getStatus() != null ? order.getStatus() : "PENDING");
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    /**
     * 保存报修单（别名）
     */
    public int save(RepairOrder order) {
        return createRepairOrder(order);
    }

    /**
     * 根据ID查询报修单
     */
    public RepairOrder getOrderById(int id) {
        String sql = "SELECT * FROM repair_orders WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapOrder(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 根据ID查询报修单（别名）
     */
    public RepairOrder findById(int id) {
        return getOrderById(id);
    }

    /**
     * 获取学生的报修单列表
     */
    public List<RepairOrder> getOrdersByStudentId(int studentId, String status) {
        List<RepairOrder> orders = new ArrayList<>();
        String sql = "SELECT * FROM repair_orders WHERE student_id = ?";
        if (status != null && !status.isEmpty()) {
            sql += " AND status = ?";
        }
        sql += " ORDER BY create_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            if (status != null && !status.isEmpty()) {
                pstmt.setString(2, status);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
    
    /**
     * 获取学生的所有报修单（别名）
     */
    public List<RepairOrder> findByStudentId(int studentId) {
        return getOrdersByStudentId(studentId, null);
    }

    /**
     * 获取维修人员的报修单列表
     */
    public List<RepairOrder> getOrdersByRepairmanId(int repairmanId, String status) {
        List<RepairOrder> orders = new ArrayList<>();
        String sql = "SELECT * FROM repair_orders WHERE assigned_repairman_id = ?";
        if (status != null && !status.isEmpty()) {
            sql += " AND status = ?";
        }
        sql += " ORDER BY create_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, repairmanId);
            if (status != null && !status.isEmpty()) {
                pstmt.setString(2, status);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
    
    /**
     * 获取维修人员的所有工单（别名）
     */
    public List<RepairOrder> findByRepairmanId(int repairmanId) {
        return getOrdersByRepairmanId(repairmanId, null);
    }

    /**
     * 获取待处理的报修单列表(维修人员使用)
     */
    public List<RepairOrder> getPendingOrders() {
        List<RepairOrder> orders = new ArrayList<>();
        String sql = "SELECT * FROM repair_orders WHERE status = 'PENDING' ORDER BY create_time ASC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * 获取所有报修单(管理员使用)
     */
    public List<RepairOrder> getAllOrders() {
        List<RepairOrder> orders = new ArrayList<>();
        String sql = "SELECT * FROM repair_orders ORDER BY create_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
    
    /**
     * 获取所有报修单（别名）
     */
    public List<RepairOrder> findAll() {
        return getAllOrders();
    }

    /**
     * 根据状态获取报修单列表
     */
    public List<RepairOrder> getOrdersByStatus(String status) {
        List<RepairOrder> orders = new ArrayList<>();
        String sql = "SELECT * FROM repair_orders WHERE status = ? ORDER BY create_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * 更新报修单状态
     */
    public void updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE repair_orders SET status = ? WHERE id = ?";
        if ("COMPLETED".equals(status)) {
            sql = "UPDATE repair_orders SET status = ?, complete_time = NOW() WHERE id = ?";
        }
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if ("COMPLETED".equals(status)) {
                pstmt.setString(1, status);
                pstmt.setInt(2, orderId);
            } else {
                pstmt.setString(1, status);
                pstmt.setInt(2, orderId);
            }
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 更新报修单状态（返回boolean）
     */
    public boolean updateStatus(int orderId, String status) {
        try {
            updateOrderStatus(orderId, status);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 指派维修人员
     */
    public void assignRepairman(int orderId, int repairmanId, String repairmanName) {
        String sql = "UPDATE repair_orders SET assigned_repairman_id = ?, assigned_repairman_name = ?, status = 'ASSIGNED' WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, repairmanId);
            pstmt.setString(2, repairmanName);
            pstmt.setInt(3, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 取消报修单
     */
    public void cancelOrder(int orderId, String reason) {
        String sql = "UPDATE repair_orders SET status = 'CANCELLED', cancel_reason = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reason);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 评价报修单
     */
    public void rateOrder(int orderId, int rating, String feedback) {
        String sql = "UPDATE repair_orders SET rating = ?, feedback = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, rating);
            pstmt.setString(2, feedback);
            pstmt.setInt(3, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 删除报修单
     */
    public void deleteOrder(int orderId) {
        String sql = "DELETE FROM repair_orders WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 将ResultSet映射为RepairOrder对象
     */
    private RepairOrder mapOrder(ResultSet rs) throws SQLException {
        RepairOrder order = new RepairOrder();
        order.setId(rs.getInt("id"));
        order.setStudentId(rs.getInt("student_id"));
        order.setStudentName(rs.getString("student_name"));
        order.setDormitoryNo(rs.getString("dormitory_no"));
        order.setContactPhone(rs.getString("contact_phone"));
        order.setCategory(rs.getString("category"));
        order.setDescription(rs.getString("description"));
        order.setImages(rs.getString("images"));
        order.setStatus(rs.getString("status"));
        order.setAssignedRepairmanId(rs.getObject("assigned_repairman_id") != null ? rs.getInt("assigned_repairman_id") : null);
        order.setAssignedRepairmanName(rs.getString("assigned_repairman_name"));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setUpdateTime(rs.getTimestamp("update_time"));
        order.setCompleteTime(rs.getTimestamp("complete_time"));
        order.setRating(rs.getObject("rating") != null ? rs.getInt("rating") : null);
        order.setFeedback(rs.getString("feedback"));
        order.setCancelReason(rs.getString("cancel_reason"));
        return order;
    }
}
