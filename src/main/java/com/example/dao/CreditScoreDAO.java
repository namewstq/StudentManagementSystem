package com.example.dao;

import com.example.bean.CreditLog;
import com.example.bean.CreditScore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CreditScoreDAO extends BaseDAO {

    /**
     * 根据学生ID查询信用积分
     */
    public CreditScore findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT * FROM credit_scores WHERE student_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapRowToCreditScore(rs);
            }
        }
        return null;
    }

    /**
     * 查询所有信用积分
     */
    public List<CreditScore> findAll() throws SQLException {
        String sql = "SELECT * FROM credit_scores ORDER BY score DESC";
        List<CreditScore> scores = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                scores.add(mapRowToCreditScore(rs));
            }
        }
        return scores;
    }

    /**
     * 插入或更新信用积分
     */
    public boolean saveOrUpdate(CreditScore creditScore) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM credit_scores WHERE student_id = ?";
        String insertSql = "INSERT INTO credit_scores (student_id, score, level, limit_status) VALUES (?, ?, ?, ?)";
        String updateSql = "UPDATE credit_scores SET score = ?, level = ?, limit_status = ? WHERE student_id = ?";
        
        try (Connection conn = getConnection()) {
            // 检查是否存在
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, creditScore.getStudentId());
            ResultSet rs = checkPs.executeQuery();
            
            boolean exists = false;
            if (rs.next()) {
                exists = rs.getInt(1) > 0;
            }
            
            if (exists) {
                // 更新
                PreparedStatement updatePs = conn.prepareStatement(updateSql);
                updatePs.setInt(1, creditScore.getScore());
                updatePs.setString(2, creditScore.getLevel());
                updatePs.setInt(3, creditScore.getLimitStatus());
                updatePs.setInt(4, creditScore.getStudentId());
                return updatePs.executeUpdate() > 0;
            } else {
                // 插入
                PreparedStatement insertPs = conn.prepareStatement(insertSql);
                insertPs.setInt(1, creditScore.getStudentId());
                insertPs.setInt(2, creditScore.getScore());
                insertPs.setString(3, creditScore.getLevel());
                insertPs.setInt(4, creditScore.getLimitStatus());
                return insertPs.executeUpdate() > 0;
            }
        }
    }

    /**
     * 更新积分
     */
    public boolean updateScore(int studentId, int score, String level) throws SQLException {
        String sql = "UPDATE credit_scores SET score = ?, level = ?, update_time = NOW() WHERE student_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, score);
            ps.setString(2, level);
            ps.setInt(3, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 更新限制状态
     */
    public boolean updateLimitStatus(int studentId, int limitStatus) throws SQLException {
        String sql = "UPDATE credit_scores SET limit_status = ?, update_time = NOW() WHERE student_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limitStatus);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 初始化学生信用积分
     */
    public boolean initCreditScore(int studentId) throws SQLException {
        String sql = "INSERT IGNORE INTO credit_scores (student_id, score, level, limit_status) VALUES (?, 100, '良好', 0)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() >= 0;
        }
    }
    
    /**
     * 增加/减少积分
     */
    public boolean addScore(int studentId, int changeValue, String changeType, String reason, Integer operatorId) throws SQLException {
        String sql = "UPDATE credit_scores SET score = score + ? WHERE student_id = ?";
        
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                // 更新积分
                PreparedStatement updatePs = conn.prepareStatement(sql);
                updatePs.setInt(1, changeValue);
                updatePs.setInt(2, studentId);
                updatePs.executeUpdate();
                
                // 查询更新后的积分
                CreditScore credit = findByStudentId(studentId);
                if (credit != null) {
                    // 插入积分变更日志
                    String logSql = "INSERT INTO credit_log (student_id, change_type, change_value, before_score, after_score, reason, operator_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement logPs = conn.prepareStatement(logSql);
                    logPs.setInt(1, studentId);
                    logPs.setString(2, changeType);
                    logPs.setInt(3, changeValue);
                    logPs.setInt(4, credit.getScore() - changeValue);
                    logPs.setInt(5, credit.getScore());
                    logPs.setString(6, reason);
                    logPs.setObject(7, operatorId);
                    logPs.executeUpdate();
                }
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
    
    /**
     * 获取学生的积分变更日志
     */
    public List<CreditLog> getLogByStudentId(int studentId) throws SQLException {
        String sql = "SELECT * FROM credit_log WHERE student_id = ? ORDER BY create_time DESC";
        List<CreditLog> logs = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(mapRowToCreditLog(rs));
            }
        }
        return logs;
    }

    private CreditScore mapRowToCreditScore(ResultSet rs) throws SQLException {
        CreditScore cs = new CreditScore();
        cs.setStudentId(rs.getInt("student_id"));
        cs.setScore(rs.getInt("score"));
        cs.setLevel(rs.getString("level"));
        cs.setLimitStatus(rs.getInt("limit_status"));
        cs.setUpdateTime(rs.getTimestamp("update_time"));
        return cs;
    }
    
    private CreditLog mapRowToCreditLog(ResultSet rs) throws SQLException {
        CreditLog log = new CreditLog();
        log.setId(rs.getInt("id"));
        log.setStudentId(rs.getInt("student_id"));
        log.setChangeType(rs.getString("change_type"));
        log.setChangeValue(rs.getInt("change_value"));
        log.setBeforeScore(rs.getInt("before_score"));
        log.setAfterScore(rs.getInt("after_score"));
        log.setReason(rs.getString("reason"));
        log.setOperatorId(rs.getObject("operator_id") != null ? rs.getInt("operator_id") : null);
        log.setCreateTime(rs.getTimestamp("create_time"));
        return log;
    }
}
