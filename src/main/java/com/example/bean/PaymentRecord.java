package com.example.bean;

import java.math.BigDecimal;
import java.util.Date;

public class PaymentRecord {
    private int id;
    private int billId;             // 账单ID
    private int studentId;          // 学生ID
    private BigDecimal amount;      // 支付金额
    private String payMethod;       // 支付方式(WECHAT/CARD)
    private String transactionNo;   // 第三方交易号
    private Date payTime;           // 支付时间

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(String payMethod) {
        this.payMethod = payMethod;
    }

    public String getTransactionNo() {
        return transactionNo;
    }

    public void setTransactionNo(String transactionNo) {
        this.transactionNo = transactionNo;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    /**
     * 获取支付方式中文名称
     */
    public String getPayMethodName() {
        if (payMethod == null) return "";
        switch (payMethod) {
            case "WECHAT": return "微信支付";
            case "CARD": return "一卡通";
            default: return payMethod;
        }
    }
}
