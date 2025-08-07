package com.budgetwise.campusexpensemanager.firebase.models;

import java.util.Date;

/**
 * FirebaseExpense - Model class cho dữ liệu chi tiêu từ Firebase Database
 * Chức năng chính:
 * - Lưu trữ thông tin chi tiêu trong Firebase
 * - Xử lý chuyển đổi dữ liệu giữa Firebase và Java Date
 * - Tương thích với Firebase Realtime Database
 */
public class FirebaseExpense {
    // ID duy nhất của chi tiêu (Firebase key)
    private String id;
    // ID tài khoản sở hữu chi tiêu này
    private String accountId;
    // Mô tả chi tiêu
    private String description;
    // Số tiền chi tiêu
    private double amount;
    // Danh mục chi tiêu
    private String category;
    // Ngày chi tiêu (Java Date)
    private Date date;
    // Ngày chi tiêu (Firebase format - có thể là Map hoặc Timestamp)
    private Object firebaseDate;
    // ID user sở hữu chi tiêu này
    private String userId;
    // Timestamp khi tạo chi tiêu
    private long timestamp;
    
    /**
     * Constructor mặc định cho Firebase (cần thiết để deserialize)
     */
    public FirebaseExpense() {}
    
    /**
     * Constructor tạo chi tiêu mới
     * @param accountId ID tài khoản
     * @param description Mô tả chi tiêu
     * @param amount Số tiền chi tiêu
     * @param category Danh mục chi tiêu
     */
    public FirebaseExpense(String accountId, String description, double amount, String category) {
        this.accountId = accountId;
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = new Date();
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
    
    /**
     * Lấy ngày chi tiêu
     * Xử lý chuyển đổi từ Firebase format sang Java Date
     * @return Ngày chi tiêu hoặc null nếu không có dữ liệu
     */
    public Date getDate() {
        if (date != null) {
            return date;
        }
        // Xử lý Firebase date format (có thể là Map với key "time")
        if (firebaseDate instanceof java.util.Map) {
            java.util.Map<String, Object> dateMap = (java.util.Map<String, Object>) firebaseDate;
            if (dateMap.containsKey("time")) {
                return new Date((Long) dateMap.get("time"));
            }
        }
        return null;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    public Object getFirebaseDate() {
        return firebaseDate;
    }
    
    public void setFirebaseDate(Object firebaseDate) {
        this.firebaseDate = firebaseDate;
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