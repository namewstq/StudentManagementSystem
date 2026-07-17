package com.example.bean;

import java.util.Date;

public class Device {
    private int id;
    private String deviceId;        // 设备ID
    private String deviceName;      // 设备名称
    private String deviceType;      // 设备类型: METER, DOOR, SENSOR, GATEWAY
    private String ipAddress;       // IP地址
    private int status;             // 0-离线,1-在线
    private Date createTime;        // 创建时间

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取设备类型中文名称
     */
    public String getDeviceTypeName() {
        if (deviceType == null) return "";
        switch (deviceType) {
            case "METER": return "水电表";
            case "DOOR": return "门禁";
            case "SENSOR": return "传感器";
            case "GATEWAY": return "网关";
            default: return deviceType;
        }
    }

    /**
     * 获取状态中文名称
     */
    public String getStatusName() {
        return status == 1 ? "在线" : "离线";
    }
}
