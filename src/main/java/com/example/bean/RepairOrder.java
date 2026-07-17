package com.example.bean;

import java.util.Date;

public class RepairOrder {
    private int id;
    private int studentId;          // 学生ID
    private String studentName;     // 学生姓名
    private String dormitoryNo;     // 宿舍号
    private String contactPhone;    // 联系电话
    private String category;        // 报修类别: ELECTRICITY, WATER, FURNITURE, DOOR_WINDOW, NETWORK, OTHER
    private String description;     // 问题描述
    private String images;          // 图片URL列表(逗号分隔)
    private String status;          // 状态: PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED
    private Integer assignedRepairmanId;    // 指派的维修人员ID
    private String assignedRepairmanName;   // 维修人员姓名
    private Date createTime;        // 创建时间
    private Date updateTime;        // 更新时间
    private Date completeTime;      // 完成时间
    private Integer rating;         // 评分(1-5)
    private String feedback;        // 评价反馈
    private String cancelReason;    // 取消原因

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

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getAssignedRepairmanId() {
        return assignedRepairmanId;
    }

    public void setAssignedRepairmanId(Integer assignedRepairmanId) {
        this.assignedRepairmanId = assignedRepairmanId;
    }

    public String getAssignedRepairmanName() {
        return assignedRepairmanName;
    }

    public void setAssignedRepairmanName(String assignedRepairmanName) {
        this.assignedRepairmanName = assignedRepairmanName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Date getCompleteTime() {
        return completeTime;
    }

    public void setCompleteTime(Date completeTime) {
        this.completeTime = completeTime;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    /**
     * 获取报修类别的中文名称
     */
    public String getCategoryName() {
        if (category == null) return "";
        switch (category) {
            case "ELECTRICITY": return "电力";
            case "WATER": return "水务";
            case "FURNITURE": return "家具";
            case "DOOR_WINDOW": return "门窗";
            case "NETWORK": return "网络";
            case "OTHER": return "其他";
            default: return category;
        }
    }

    /**
     * 获取状态的中文名称
     */
    public String getStatusName() {
        if (status == null) return "";
        switch (status) {
            case "PENDING": return "待处理";
            case "ASSIGNED": return "已指派";
            case "IN_PROGRESS": return "维修中";
            case "COMPLETED": return "已完成";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }
}
