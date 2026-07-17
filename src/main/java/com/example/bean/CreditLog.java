package com.example.bean;

import java.util.Date;

public class CreditLog {
    private int id;
    private int studentId;          // 学生ID
    private String changeType;      // 变更类型: VIOLATION, REWARD, PAYMENT, REPAIR, OTHER
    private int changeValue;        // 变更值(正数增加,负数减少)
    private int beforeScore;        // 变更前积分
    private int afterScore;         // 变更后积分
    private String reason;          // 变更原因
    private Integer operatorId;     // 操作人ID
    private Date createTime;        // 创建时间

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

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public int getChangeValue() {
        return changeValue;
    }

    public void setChangeValue(int changeValue) {
        this.changeValue = changeValue;
    }

    public int getBeforeScore() {
        return beforeScore;
    }

    public void setBeforeScore(int beforeScore) {
        this.beforeScore = beforeScore;
    }

    public int getAfterScore() {
        return afterScore;
    }

    public void setAfterScore(int afterScore) {
        this.afterScore = afterScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取变更类型中文名称
     */
    public String getChangeTypeName() {
        if (changeType == null) return "";
        switch (changeType) {
            case "VIOLATION": return "违章扣分";
            case "REWARD": return "奖励加分";
            case "PAYMENT": return "缴费加分";
            case "REPAIR": return "报修加分";
            case "OTHER": return "其他";
            default: return changeType;
        }
    }
}
