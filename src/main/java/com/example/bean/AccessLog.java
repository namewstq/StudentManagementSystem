package com.example.bean;

import java.util.Date;

public class AccessLog {
    private int id;
    private int userId;             // 用户ID
    private String username;        // 用户名
    private String dormitoryNo;     // 宿舍号
    private String accessType;      // 开门方式: QR_CODE, PASSWORD, CARD
    private Date accessTime;        // 开门时间
    private String accessResult;    // 结果: SUCCESS, FAILED
    private String ipAddress;       // IP地址
    private String deviceInfo;      // 设备信息

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDormitoryNo() {
        return dormitoryNo;
    }

    public void setDormitoryNo(String dormitoryNo) {
        this.dormitoryNo = dormitoryNo;
    }

    public String getAccessType() {
        return accessType;
    }

    public void setAccessType(String accessType) {
        this.accessType = accessType;
    }

    public Date getAccessTime() {
        return accessTime;
    }

    public void setAccessTime(Date accessTime) {
        this.accessTime = accessTime;
    }

    public String getAccessResult() {
        return accessResult;
    }

    public void setAccessResult(String accessResult) {
        this.accessResult = accessResult;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    /**
     * 获取开门方式的中文名称
     */
    public String getAccessTypeName() {
        if (accessType == null) return "";
        switch (accessType) {
            case "QR_CODE": return "二维码";
            case "PASSWORD": return "密码";
            case "CARD": return "门禁卡";
            default: return accessType;
        }
    }

    /**
     * 获取结果的中文名称
     */
    public String getAccessResultName() {
        if (accessResult == null) return "";
        switch (accessResult) {
            case "SUCCESS": return "成功";
            case "FAILED": return "失败";
            default: return accessResult;
        }
    }
}
