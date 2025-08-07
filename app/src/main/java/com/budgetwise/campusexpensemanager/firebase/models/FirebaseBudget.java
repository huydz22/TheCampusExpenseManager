package com.budgetwise.campusexpensemanager.firebase.models;

/**
 * FirebaseBudget - Model class cho dữ liệu ngân sách từ Firebase Database
 * Chức năng chính:
 * - Lưu trữ thông tin ngân sách theo danh mục và tháng/năm
 * - Quản lý giới hạn chi tiêu cho từng danh mục
 * - Tương thích với Firebase Realtime Database
 */
public class FirebaseBudget {
    // ID duy nhất của ngân sách (Firebase key)
    private String id;
    // ID tài khoản sở hữu ngân sách này
    private String accountId;
    // Danh mục chi tiêu (ăn uống, giải trí, vận chuyển...)
    private String category;
    // Giới hạn chi tiêu cho danh mục này
    private double limit;
    // Tháng của ngân sách (1-12)
    private int month;
    // Năm của ngân sách
    private int year;
    
    /**
     * Constructor mặc định cho Firebase (cần thiết để deserialize)
     */
    public FirebaseBudget() {}
    
    /**
     * Constructor tạo ngân sách mới
     * @param accountId ID tài khoản
     * @param category Danh mục chi tiêu
     * @param limit Giới hạn chi tiêu
     * @param month Tháng (1-12)
     * @param year Năm
     */
    public FirebaseBudget(String accountId, String category, double limit, int month, int year) {
        this.accountId = accountId;
        this.category = category;
        this.limit = limit;
        this.month = month;
        this.year = year;
    }
    
    // ===== GETTERS AND SETTERS =====
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public double getLimit() {
        return limit;
    }
    
    public void setLimit(double limit) {
        this.limit = limit;
    }
    
    public int getMonth() {
        return month;
    }
    
    public void setMonth(int month) {
        this.month = month;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
} 