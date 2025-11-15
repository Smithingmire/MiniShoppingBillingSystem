package com.minishoppingbillingsystem.model;

import java.util.Date;

public class BillSummary {
    private int id;
    private String billNo;
    private String customerName;
    private double totalAmount;
    private Date createdAt;

    // getters / setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBillNo() { return billNo; }
    public void setBillNo(String billNo) { this.billNo = billNo; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
