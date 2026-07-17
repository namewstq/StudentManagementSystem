package com.example.dao;

import com.example.bean.ViolationLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ViolationLogDAO extends BaseDAO {

    /**
     * 查询所有违章记录
     */
    public List<ViolationLog> findAll() throws SQLException {
        String sql = "SELECT * FROM violation_log ORDER BY create_time DESC";
        List<ViolationLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                logs.add(mapRowToViolationLog(rs));
            }
        }
        return logs;
    }

    /**
     * 根据宿舍号查询违章记录
     */
    public List<ViolationLog> findByDormitoryNo(String dormitoryNo) throws SQLException {
        String sql = "SELECT * FROM violation_log WHERE dormitory_no = ? ORDER BY create_time DESC";
        List<ViolationLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dormitoryNo);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(mapRowToViolationLog(rs));
            }
        }
        return logs;
    }

    /**
     * 根据状态查询违章记录
     */
    public List<ViolationLog> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM violation_log WHERE status = ? ORDER BY create_time DESC";
        List<ViolationLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(mapRowToViolationLog(rs));
            }
        }
        return logs;
    }

    /**
     * 根据ID查询违章记录
     */
    public ViolationLog findById(int id) throws SQLException {
        String sql = "SELECT * FROM violation_log WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapRowToViolationLog(rs);
            }
        }
        return null;
    }

    /**
     * 插入违章记录
     */
    public int insert(ViolationLog log) throws SQLException {
        String sql = "INSERT INTO violation_log (student_id, dormitory_no, violation_type, description, power_value, threshold, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getStudentId());
            ps.setString(2, log.getDormitoryNo());
            ps.setString(3, log.getViolationType());
            ps.setString(4, log.getDescription());
            ps.setObject(5, log.getPowerValue());
            ps.setObject(6, log.getThreshold());
            ps.setString(7, log.getStatus());
            
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * 处理违章记录
     */
    public boolean handleViolation(int id, int handlerId, String handlerName) throws SQLException {
        String sql = "UPDATE violation_log SET status = 'CONFIRMED', handler_id = ?, handle_time = NOW() WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, handlerId);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 标记为误报
     */
    public boolean markAsFalseAlarm(int id) throws SQLException {
        String sql = "UPDATE violation_log SET status = 'FALSE_ALARM' WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 统计待处理违章数量
     */
    public int countPendingViolations() throws SQLException {
        String sql = "SELECT COUNT(*) FROM violation_log WHERE status = 'PENDING'";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private ViolationLog mapRowToViolationLog(ResultSet rs) throws SQLException {
        ViolationLog log = new ViolationLog();
        log.setId(rs.getInt("id"));
        log.setStudentId(rs.getInt("student_id"));
        log.setDormitoryNo(rs.getString("dormitory_no"));
        log.setViolationType(rs.getString("violation_type"));
        log.setDescription(rs.getString("description"));
        log.setPowerValue(rs.getDouble("power_value"));
        log.setThreshold(rs.getDouble("threshold"));
        log.setStatus(rs.getString("status"));
        log.setHandlerId(rs.getObject("handler_id") != null ? rs.getInt("handler_id") : null);
        log.setCreateTime(rs.getTimestamp("create_time"));
        log.setHandleTime(rs.getTimestamp("handle_time"));
        return log;
    }
}
