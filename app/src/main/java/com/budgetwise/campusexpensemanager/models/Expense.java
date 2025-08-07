package com.budgetwise.campusexpensemanager.models;

import java.util.Date;

/**
 * Model class đại diện cho một khoản chi tiêu
 * Chứa thông tin: mô tả, số tiền, danh mục, ngày chi, tài khoản, user
 */
public class Expense {
    // ID duy nhất của chi tiêu (Firebase key)
    private String id;
    // Mô tả chi tiêu
    private String description;
    // Số tiền chi tiêu
    private double amount;
    // Danh mục chi tiêu (ăn uống, giải trí, vận chuyển...)
    private String category;
    // Ngày chi tiêu
    private Date date;
    // ID tài khoản sở hữu chi tiêu này
    private String accountId;
    // ID user sở hữu chi tiêu này
    private String userId;
    // Timestamp khi tạo chi tiêu
    private long timestamp;

    /**
     * Constructor mặc định cho Firebase (cần thiết để deserialize)
     */
    public Expense() {
    }

    /**
     * Constructor tạo chi tiêu mới
     * @param description Mô tả chi tiêu
     * @param amount Số tiền chi tiêu
     * @param category Danh mục chi tiêu
     * @param date Ngày chi tiêu
     * @param accountId ID tài khoản
     */
    public Expense(String description, double amount, String category, Date date, String accountId) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.accountId = accountId;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
