package com.example.dao;

import com.example.bean.AccessLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccessLogDAO extends BaseDAO {

    /**
     * 添加门禁日志
     */
    public void addAccessLog(AccessLog log) {
        String sql = "INSERT INTO access_logs (user_id, username, dormitory_no, access_type, access_result, ip_address, device_info) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, log.getUserId());
            pstmt.setString(2, log.getUsername());
            pstmt.setString(3, log.getDormitoryNo());
            pstmt.setString(4, log.getAccessType());
            pstmt.setString(5, log.getAccessResult());
            pstmt.setString(6, log.getIpAddress());
            pstmt.setString(7, log.getDeviceInfo());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据用户ID查询门禁日志
     */
    public List<AccessLog> getLogsByUserId(int userId) {
        List<AccessLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM access_logs WHERE user_id = ? ORDER BY access_time DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                logs.add(mapLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    /**
     * 分页查询用户的门禁日志
     */
    public List<AccessLog> getLogsByUserIdWithPage(int userId, int page, int size) {
        List<AccessLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM access_logs WHERE user_id = ? ORDER BY access_time DESC LIMIT ? OFFSET ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, size);
            pstmt.setInt(3, (page - 1) * size);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                logs.add(mapLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    /**
     * 获取门禁日志总数
     */
    public int getLogCountByUserId(int userId) {
        String sql = "SELECT COUNT(*) FROM access_logs WHERE user_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 获取所有门禁日志(管理员使用)
     */
    public List<AccessLog> getAllLogs() {
        List<AccessLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM access_logs ORDER BY access_time DESC LIMIT 100";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                logs.add(mapLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    /**
     * 将ResultSet映射为AccessLog对象
     */
    private AccessLog mapLog(ResultSet rs) throws SQLException {
        AccessLog log = new AccessLog();
        log.setId(rs.getInt("id"));
        log.setUserId(rs.getInt("user_id"));
        log.setUsername(rs.getString("username"));
        log.setDormitoryNo(rs.getString("dormitory_no"));
        log.setAccessType(rs.getString("access_type"));
        log.setAccessTime(rs.getTimestamp("access_time"));
        log.setAccessResult(rs.getString("access_result"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setDeviceInfo(rs.getString("device_info"));
        return log;
    }
}
