package com.example.bean;

import java.util.Date;

public class CreditScore {
    private int studentId;          // 学生ID
    private int score;              // 当前积分
    private String level;           // 等级
    private int limitStatus;        // 0-正常,1-受限
    private Date updateTime;        // 更新时间

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getLimitStatus() {
        return limitStatus;
    }

    public void setLimitStatus(int limitStatus) {
        this.limitStatus = limitStatus;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取限制状态中文名称
     */
    public String getLimitStatusName() {
        return limitStatus == 0 ? "正常" : "受限";
    }
}
