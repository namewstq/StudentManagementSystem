package com.example.dao;

import com.example.bean.Device;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeviceDAO extends BaseDAO {

    /**
     * 查询所有设备
     */
    public List<Device> findAll() throws SQLException {
        String sql = "SELECT * FROM devices ORDER BY create_time DESC";
        List<Device> devices = new ArrayList<>();
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                devices.add(mapRowToDevice(rs));
            }
        }
        return devices;
    }

    /**
     * 根据设备ID查询
     */
    public Device findByDeviceId(String deviceId) throws SQLException {
        String sql = "SELECT * FROM devices WHERE device_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deviceId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapRowToDevice(rs);
            }
        }
        return null;
    }

    /**
     * 根据类型查询设备
     */
    public List<Device> findByType(String deviceType) throws SQLException {
        String sql = "SELECT * FROM devices WHERE device_type = ? ORDER BY create_time DESC";
        List<Device> devices = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deviceType);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                devices.add(mapRowToDevice(rs));
            }
        }
        return devices;
    }

    /**
     * 根据状态查询设备
     */
    public List<Device> findByStatus(int status) throws SQLException {
        String sql = "SELECT * FROM devices WHERE status = ? ORDER BY create_time DESC";
        List<Device> devices = new ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                devices.add(mapRowToDevice(rs));
            }
        }
        return devices;
    }

    /**
     * 插入设备
     */
    public int insert(Device device) throws SQLException {
        String sql = "INSERT INTO devices (device_id, device_name, device_type, ip_address, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, device.getDeviceId());
            ps.setString(2, device.getDeviceName());
            ps.setString(3, device.getDeviceType());
            ps.setString(4, device.getIpAddress());
            ps.setInt(5, device.getStatus());
            
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * 更新设备状态
     */
    public boolean updateStatus(String deviceId, int status) throws SQLException {
        String sql = "UPDATE devices SET status = ? WHERE device_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setString(2, deviceId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 删除设备
     */
    public boolean delete(String deviceId) throws SQLException {
        String sql = "DELETE FROM devices WHERE device_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deviceId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 统计在线设备数量
     */
    public int countOnlineDevices() throws SQLException {
        String sql = "SELECT COUNT(*) FROM devices WHERE status = 1";
        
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
     * 统计离线设备数量
     */
    public int countOfflineDevices() throws SQLException {
        String sql = "SELECT COUNT(*) FROM devices WHERE status = 0";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Device mapRowToDevice(ResultSet rs) throws SQLException {
        Device device = new Device();
        device.setId(rs.getInt("id"));
        device.setDeviceId(rs.getString("device_id"));
        device.setDeviceName(rs.getString("device_name"));
        device.setDeviceType(rs.getString("device_type"));
        device.setIpAddress(rs.getString("ip_address"));
        device.setStatus(rs.getInt("status"));
        device.setCreateTime(rs.getTimestamp("create_time"));
        return device;
    }
}
