package com.example.dao;

import com.example.bean.AuditLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 审计日志DAO
 */
public class AuditLogDAO extends BaseDAO {

    /**
     * 插入审计日志
     */
    public int insert(AuditLog log) throws SQLException {
        String sql = "INSERT INTO audit_logs (user_id, username, operation, module, method, url, ip_address, user_agent, request_params, response_status, execution_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, log.getUserId());
            ps.setString(2, log.getUsername());
            ps.setString(3, log.getOperation());
            ps.setString(4, log.getModule());
            ps.setString(5, log.getMethod());
            ps.setString(6, log.getUrl());
            ps.setString(7, log.getIpAddress());
            ps.setString(8, log.getUserAgent());
            ps.setString(9, log.getRequestParams());
            ps.setObject(10, log.getResponseStatus());
            ps.setObject(11, log.getExecutionTime());
            
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * 查询所有审计日志（分页）
     */
    public List<AuditLog> findAll(int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM audit_logs ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<AuditLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(mapRowToAuditLog(rs));
            }
        }
        return logs;
    }

    /**
     * 根据用户名查询审计日志
     */
    public List<AuditLog> findByUsername(String username, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM audit_logs WHERE username = ? ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<AuditLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(mapRowToAuditLog(rs));
            }
        }
        return logs;
    }

    /**
     * 根据模块查询审计日志
     */
    public List<AuditLog> findByModule(String module, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM audit_logs WHERE module = ? ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<AuditLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, module);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(mapRowToAuditLog(rs));
            }
        }
        return logs;
    }

    /**
     * 根据操作类型查询审计日志
     */
    public List<AuditLog> findByOperation(String operation, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM audit_logs WHERE operation = ? ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<AuditLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, operation);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(mapRowToAuditLog(rs));
            }
        }
        return logs;
    }

    /**
     * 统计总数
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM audit_logs";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * 根据用户名统计
     */
    public int countByUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM audit_logs WHERE username = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private AuditLog mapRowToAuditLog(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getLong("id"));
        log.setUserId(rs.getObject("user_id", Integer.class));
        log.setUsername(rs.getString("username"));
        log.setOperation(rs.getString("operation"));
        log.setModule(rs.getString("module"));
        log.setMethod(rs.getString("method"));
        log.setUrl(rs.getString("url"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setUserAgent(rs.getString("user_agent"));
        log.setRequestParams(rs.getString("request_params"));
        log.setResponseStatus(rs.getObject("response_status", Integer.class));
        log.setExecutionTime(rs.getObject("execution_time", Integer.class));
        log.setCreateTime(rs.getTimestamp("create_time"));
        return log;
    }
}
