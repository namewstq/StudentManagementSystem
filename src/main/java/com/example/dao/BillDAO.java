package com.example.dao;

import com.example.bean.Bill;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillDAO extends BaseDAO {

    /**
     * 根据学生ID查询账单列表
     */
    public List<Bill> findByStudentId(int studentId) throws SQLException {
        // 先查询用户的 username
        String getUserSql = "SELECT username FROM users WHERE id = ?";
        String username = null;
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(getUserSql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                username = rs.getString("username");
            }
        }
        
        if (username == null) {
            return new ArrayList<>();
        }
        
        // 使用 username 查询账单
        return findByUsername(username);
    }
    
    /**
     * 根据用户名（学号）查询账单列表
     */
    public List<Bill> findByUsername(String username) throws SQLException {
        String sql = "SELECT b.*, u.name as student_name FROM bills b " +
                     "LEFT JOIN users u ON b.student_id = u.id " +
                     "WHERE b.username = ? ORDER BY b.period DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                bills.add(mapRowToBill(rs));
            }
        }
        return bills;
    }

    /**
     * 根据宿舍号查询账单列表
     */
    public List<Bill> findByDormitoryNo(String dormitoryNo) throws SQLException {
        String sql = "SELECT b.*, u.name as student_name FROM bills b LEFT JOIN users u ON b.student_id = u.id WHERE b.dormitory_no = ? ORDER BY b.period DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dormitoryNo);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                bills.add(mapRowToBill(rs));
            }
        }
        return bills;
    }

    /**
     * 查询所有账单
     */
    public List<Bill> findAll() throws SQLException {
        String sql = "SELECT b.*, u.name as student_name FROM bills b LEFT JOIN users u ON b.student_id = u.id ORDER BY b.create_time DESC";
        List<Bill> bills = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                bills.add(mapRowToBill(rs));
            }
        }
        return bills;
    }

    /**
     * 根据ID查询账单
     */
    public Bill findById(int id) throws SQLException {
        String sql = "SELECT b.*, u.name as student_name FROM bills b LEFT JOIN users u ON b.student_id = u.id WHERE b.id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapRowToBill(rs);
            }
        }
        return null;
    }

    /**
     * 插入账单
     */
    public int insert(Bill bill) throws SQLException {
        String sql = "INSERT INTO bills (student_id, dormitory_no, period, water_usage, elec_usage, " +
                     "public_share_water, public_share_elec, total_amount, pay_status, due_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bill.getStudentId());
            ps.setString(2, bill.getDormitoryNo());
            ps.setString(3, bill.getPeriod());
            ps.setBigDecimal(4, bill.getWaterUsage());
            ps.setBigDecimal(5, bill.getElecUsage());
            ps.setBigDecimal(6, bill.getPublicShareWater());
            ps.setBigDecimal(7, bill.getPublicShareElec());
            ps.setBigDecimal(8, bill.getTotalAmount());
            ps.setInt(9, bill.getPayStatus());
            ps.setDate(10, bill.getDueDate() != null ? new java.sql.Date(bill.getDueDate().getTime()) : null);
            
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * 更新缴费状态
     */
    public boolean updatePayStatus(int billId, int payStatus) throws SQLException {
        String sql = "UPDATE bills SET pay_status = ?, pay_time = NOW() WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payStatus);
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        }
    }
    
    /**
     * 更新缴费状态（指定支付时间）
     */
    public boolean updatePayStatus(int billId, int payStatus, Timestamp payTime) throws SQLException {
        String sql = "UPDATE bills SET pay_status = ?, pay_time = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payStatus);
            ps.setTimestamp(2, payTime);
            ps.setInt(3, billId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 统计待缴费账单数量
     */
    public int countPendingBills() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bills WHERE pay_status = 0";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Bill mapRowToBill(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setId(rs.getInt("id"));
        bill.setStudentId(rs.getInt("student_id"));
        // 尝试读取学生姓名（如果有的话）
        try {
            bill.setStudentName(rs.getString("student_name"));
        } catch (SQLException e) {
            // 如果字段不存在，忽略
            bill.setStudentName(null);
        }
        bill.setDormitoryNo(rs.getString("dormitory_no"));
        bill.setPeriod(rs.getString("period"));
        bill.setWaterUsage(rs.getBigDecimal("water_usage"));
        bill.setElecUsage(rs.getBigDecimal("elec_usage"));
        bill.setPublicShareWater(rs.getBigDecimal("public_share_water"));
        bill.setPublicShareElec(rs.getBigDecimal("public_share_elec"));
        bill.setTotalAmount(rs.getBigDecimal("total_amount"));
        bill.setPayStatus(rs.getInt("pay_status"));
        bill.setDueDate(rs.getDate("due_date"));
        bill.setCreateTime(rs.getTimestamp("create_time"));
        bill.setPayTime(rs.getTimestamp("pay_time"));
        return bill;
    }
}
