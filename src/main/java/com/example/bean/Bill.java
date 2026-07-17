package com.example.bean;

import java.math.BigDecimal;
import java.util.Date;

public class Bill {
    private int id;
    private int studentId;          // 学生ID
    private String studentName;     // 学生姓名（用于管理员查看）
    private String dormitoryNo;     // 宿舍号
    private String period;          // 账期 YYYY-MM
    private BigDecimal waterUsage;  // 用水量(吨)
    private BigDecimal elecUsage;   // 用电量(度)
    private BigDecimal publicShareWater;    // 公摊水费
    private BigDecimal publicShareElec;     // 公摊电费
    private BigDecimal totalAmount;         // 总金额
    private int payStatus;          // 0-待缴,1-已缴,2-逾期
    private Date dueDate;           // 截止日期
    private Date createTime;        // 创建时间
    private Date payTime;           // 缴费时间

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

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public BigDecimal getWaterUsage() {
        return waterUsage;
    }

    public void setWaterUsage(BigDecimal waterUsage) {
        this.waterUsage = waterUsage;
    }

    public BigDecimal getElecUsage() {
        return elecUsage;
    }

    public void setElecUsage(BigDecimal elecUsage) {
        this.elecUsage = elecUsage;
    }

    public BigDecimal getPublicShareWater() {
        return publicShareWater;
    }

    public void setPublicShareWater(BigDecimal publicShareWater) {
        this.publicShareWater = publicShareWater;
    }

    public BigDecimal getPublicShareElec() {
        return publicShareElec;
    }

    public void setPublicShareElec(BigDecimal publicShareElec) {
        this.publicShareElec = publicShareElec;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(int payStatus) {
        this.payStatus = payStatus;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    /**
     * 获取缴费状态中文名称
     */
    public String getPayStatusName() {
        switch (payStatus) {
            case 0: return "待缴费";
            case 1: return "已缴费";
            case 2: return "逾期";
            default: return "未知";
        }
    }
}
