package com.example.dao;

import com.example.bean.Announcement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO extends BaseDAO {

    /**
     * 查询所有公告
     */
    public List<Announcement> findAll() throws SQLException {
        String sql = "SELECT a.*, COUNT(ar.id) as read_count FROM announcements a " +
                     "LEFT JOIN announcement_reads ar ON a.id = ar.announcement_id " +
                     "GROUP BY a.id ORDER BY a.publish_time DESC";
        List<Announcement> announcements = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                announcements.add(mapRowToAnnouncement(rs));
            }
        }
        return announcements;
    }

    /**
     * 根据状态查询公告
     */
    public List<Announcement> findByStatus(int status) throws SQLException {
        String sql = "SELECT a.*, COUNT(ar.id) as read_count FROM announcements a " +
                     "LEFT JOIN announcement_reads ar ON a.id = ar.announcement_id " +
                     "WHERE a.status = ? GROUP BY a.id ORDER BY a.publish_time DESC";
        List<Announcement> announcements = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                announcements.add(mapRowToAnnouncement(rs));
            }
        }
        return announcements;
    }
    
    /**
     * 查询所有已发布的公告
     */
    public List<Announcement> findAllPublished() throws SQLException {
        return findByStatus(1);
    }

    /**
     * 根据ID查询公告
     */
    public Announcement findById(int id) throws SQLException {
        String sql = "SELECT a.*, COUNT(ar.id) as read_count FROM announcements a " +
                     "LEFT JOIN announcement_reads ar ON a.id = ar.announcement_id " +
                     "WHERE a.id = ? GROUP BY a.id";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapRowToAnnouncement(rs);
            }
        }
        return null;
    }

    /**
     * 插入公告
     */
    public int insert(Announcement announcement) throws SQLException {
        String sql = "INSERT INTO announcements (title, content, range_type, building_ids, publisher, status, publish_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, announcement.getTitle());
            ps.setString(2, announcement.getContent());
            ps.setInt(3, announcement.getRangeType());
            ps.setString(4, announcement.getBuildingIds());
            ps.setString(5, announcement.getPublisher());
            ps.setInt(6, announcement.getStatus());
            ps.setTimestamp(7, announcement.getPublishTime() != null ? 
                new java.sql.Timestamp(announcement.getPublishTime().getTime()) : null);
            
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * 更新公告
     */
    public boolean update(Announcement announcement) throws SQLException {
        String sql = "UPDATE announcements SET title = ?, content = ?, range_type = ?, " +
                     "building_ids = ?, status = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, announcement.getTitle());
            ps.setString(2, announcement.getContent());
            ps.setInt(3, announcement.getRangeType());
            ps.setString(4, announcement.getBuildingIds());
            ps.setInt(5, announcement.getStatus());
            ps.setInt(6, announcement.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 发布/下架公告
     */
    public boolean updateStatus(int id, int status) throws SQLException {
        String sql = "UPDATE announcements SET status = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 删除公告
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM announcements WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    
    /**
     * 标记公告为已读
     */
    public void markAsRead(int announcementId, int studentId) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM announcement_reads WHERE announcement_id = ? AND student_id = ?";
        String insertSql = "INSERT INTO announcement_reads (announcement_id, student_id) VALUES (?, ?)";
        
        try (Connection conn = getConnection()) {
            // 检查是否已经读过
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, announcementId);
            checkPs.setInt(2, studentId);
            ResultSet rs = checkPs.executeQuery();
            
            if (rs.next() && rs.getInt(1) == 0) {
                // 插入阅读记录
                PreparedStatement insertPs = conn.prepareStatement(insertSql);
                insertPs.setInt(1, announcementId);
                insertPs.setInt(2, studentId);
                insertPs.executeUpdate();
            }
        }
    }

    private Announcement mapRowToAnnouncement(ResultSet rs) throws SQLException {
        Announcement ann = new Announcement();
        ann.setId(rs.getInt("id"));
        ann.setTitle(rs.getString("title"));
        ann.setContent(rs.getString("content"));
        ann.setRangeType(rs.getInt("range_type"));
        ann.setBuildingIds(rs.getString("building_ids"));
        ann.setPublisher(rs.getString("publisher"));
        ann.setStatus(rs.getInt("status"));
        ann.setPublishTime(rs.getTimestamp("publish_time"));
        ann.setCreateTime(rs.getTimestamp("create_time"));
        ann.setReadCount(rs.getInt("read_count"));
        // 这里需要设置totalCount，实际应该从用户表统计
        ann.setTotalCount(1000); // 临时设置为固定值
        return ann;
    }
}
