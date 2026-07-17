package com.example.dao;

import com.example.bean.VisitorAppointment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 访客预约数据访问层
 */
public class VisitorAppointmentDAO extends BaseDAO {

    /**
     * 创建访客预约
     */
    public int create(VisitorAppointment appointment) throws SQLException {
        String sql = "INSERT INTO visitor_appointments (student_id, student_name, dormitory_no, visitor_name, " +
                "visitor_id_card, visitor_phone, visit_start_time, visit_end_time, qrcode_token, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, appointment.getStudentId());
            ps.setString(2, appointment.getStudentName());
            ps.setString(3, appointment.getDormitoryNo());
            ps.setString(4, appointment.getVisitorName());
            ps.setString(5, appointment.getVisitorIdCard());
            ps.setString(6, appointment.getVisitorPhone());
            ps.setTimestamp(7, new Timestamp(appointment.getVisitStartTime().getTime()));
            ps.setTimestamp(8, new Timestamp(appointment.getVisitEndTime().getTime()));
            ps.setString(9, appointment.getQrcodeToken());
            ps.setString(10, appointment.getStatus());
            
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 根据ID查询预约
     */
    public VisitorAppointment findById(int id) throws SQLException {
        String sql = "SELECT * FROM visitor_appointments WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapRowToAppointment(rs);
            }
            return null;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 根据二维码Token查询预约
     */
    public VisitorAppointment findByQrcodeToken(String token) throws SQLException {
        String sql = "SELECT * FROM visitor_appointments WHERE qrcode_token = ?";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, token);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapRowToAppointment(rs);
            }
            return null;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 查询学生的预约列表
     */
    public List<VisitorAppointment> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT * FROM visitor_appointments WHERE student_id = ? ORDER BY create_time DESC";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            
            List<VisitorAppointment> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRowToAppointment(rs));
            }
            return list;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 查询学生当前有效的预约数量
     */
    public int countActiveAppointments(int studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM visitor_appointments WHERE student_id = ? AND status IN ('PENDING', 'APPROVED')";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 更新预约状态
     */
    public boolean updateStatus(int id, String status, String remark) throws SQLException {
        String sql = "UPDATE visitor_appointments SET status = ?, approval_remark = ? WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement ps = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, remark);
            ps.setInt(3, id);
            
            return ps.executeUpdate() > 0;
        } finally {
            closeResources(null, ps, conn);
        }
    }

    /**
     * 标记预约为已使用
     */
    public boolean markAsUsed(int id) throws SQLException {
        String sql = "UPDATE visitor_appointments SET status = 'USED' WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement ps = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            
            return ps.executeUpdate() > 0;
        } finally {
            closeResources(null, ps, conn);
        }
    }

    /**
     * 分页查询所有预约（管理员用）
     */
    public List<VisitorAppointment> findAll(int page, int pageSize) throws SQLException {
        String sql = "SELECT * FROM visitor_appointments ORDER BY create_time DESC LIMIT ? OFFSET ?";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);
            rs = ps.executeQuery();
            
            List<VisitorAppointment> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRowToAppointment(rs));
            }
            return list;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 查询总数
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM visitor_appointments";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            closeResources(rs, ps, conn);
        }
    }

    /**
     * 将ResultSet映射为VisitorAppointment对象
     */
    private VisitorAppointment mapRowToAppointment(ResultSet rs) throws SQLException {
        VisitorAppointment appointment = new VisitorAppointment();
        appointment.setId(rs.getInt("id"));
        appointment.setStudentId(rs.getInt("student_id"));
        appointment.setStudentName(rs.getString("student_name"));
        appointment.setDormitoryNo(rs.getString("dormitory_no"));
        appointment.setVisitorName(rs.getString("visitor_name"));
        appointment.setVisitorIdCard(rs.getString("visitor_id_card"));
        appointment.setVisitorPhone(rs.getString("visitor_phone"));
        appointment.setVisitStartTime(rs.getTimestamp("visit_start_time"));
        appointment.setVisitEndTime(rs.getTimestamp("visit_end_time"));
        appointment.setQrcodeToken(rs.getString("qrcode_token"));
        appointment.setStatus(rs.getString("status"));
        appointment.setApprovalRemark(rs.getString("approval_remark"));
        appointment.setCreateTime(rs.getTimestamp("create_time"));
        appointment.setUpdateTime(rs.getTimestamp("update_time"));
        return appointment;
    }

    /**
     * 关闭资源
     */
    private void closeResources(ResultSet rs, Statement ps, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
