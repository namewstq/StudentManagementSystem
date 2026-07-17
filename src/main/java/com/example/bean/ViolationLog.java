package com.example.bean;

import java.util.Date;

public class ViolationLog {
    private int id;
    private int studentId;          // 学生ID
    private String studentName;     // 学生姓名（冗余字段）
    private String dormitoryNo;     // 宿舍号
    private String violationType;   // 违章类型：HIGH_POWER, SMOKING, NOISE, PET, OTHER
    private String description;     // 违章描述
    private Double powerValue;      // 检测功率(W)
    private Double threshold;       // 阈值(W)
    private String status;          // PENDING-待处理, CONFIRMED-已确认, FALSE_ALARM-误报
    private Integer handlerId;      // 处理人ID
    private String handlerName;     // 处理人姓名
    private Date createTime;        // 创建时间
    private Date handleTime;        // 处理时间

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDormitoryNo() {
        return dormitoryNo;
    }

    public void setDormitoryNo(String dormitoryNo) {
        this.dormitoryNo = dormitoryNo;
    }

    public String getViolationType() {
        return violationType;
    }

    public void setViolationType(String violationType) {
        this.violationType = violationType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPowerValue() {
        return powerValue;
    }

    public void setPowerValue(Double powerValue) {
        this.powerValue = powerValue;
    }

    public Double getThreshold() {
        return threshold;
    }

    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Integer handlerId) {
        this.handlerId = handlerId;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(Date handleTime) {
        this.handleTime = handleTime;
    }

    /**
     * 获取违章类型中文名称
     */
    public String getViolationTypeName() {
        if (violationType == null) return "未知";
        switch (violationType) {
            case "HIGH_POWER": return "大功率电器";
            case "SMOKING": return "吸烟";
            case "NOISE": return "噪音";
            case "PET": return "宠物";
            case "OTHER": return "其他";
            default: return violationType;
        }
    }

    /**
     * 获取状态中文名称
     */
    public String getStatusName() {
        if (status == null) return "未知";
        switch (status) {
            case "PENDING": return "待处理";
            case "CONFIRMED": return "已确认";
            case "FALSE_ALARM": return "误报";
            default: return status;
        }
    }
}
