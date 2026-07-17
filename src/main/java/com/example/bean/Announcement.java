package com.example.bean;

import java.util.Date;

public class Announcement {
    private int id;
    private String title;           // 标题
    private String content;         // 内容
    private int rangeType;          // 1-全校,2-楼栋,3-年级
    private String buildingIds;     // 楼栋ID列表
    private String publisher;       // 发布人
    private int status;             // 0-草稿,1-已发布,2-下架
    private Date publishTime;       // 发布时间
    private Date createTime;        // 创建时间
    private int totalCount;         // 总人数
    private int readCount;          // 已读人数

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getRangeType() {
        return rangeType;
    }

    public void setRangeType(int rangeType) {
        this.rangeType = rangeType;
    }

    public String getBuildingIds() {
        return buildingIds;
    }

    public void setBuildingIds(String buildingIds) {
        this.buildingIds = buildingIds;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getReadCount() {
        return readCount;
    }

    public void setReadCount(int readCount) {
        this.readCount = readCount;
    }

    /**
     * 获取范围类型中文名称
     */
    public String getRangeTypeName() {
        switch (rangeType) {
            case 1: return "全校";
            case 2: return "按楼栋";
            case 3: return "按年级";
            default: return "未知";
        }
    }

    /**
     * 获取状态中文名称
     */
    public String getStatusName() {
        switch (status) {
            case 0: return "草稿";
            case 1: return "已发布";
            case 2: return "下架";
            default: return "未知";
        }
    }

    /**
     * 获取阅读率
     */
    public double getReadRate() {
        if (totalCount == 0) return 0;
        return (double) readCount / totalCount * 100;
    }
}
