package com.budgetwise.campusexpensemanager.firebase.models;

import java.util.Date;

/**
 * FirebaseAccount - Model class cho dữ liệu tài khoản từ Firebase Database
 * Chức năng chính:
 * - Lưu trữ thông tin tài khoản người dùng trong Firebase
 * - Xử lý chuyển đổi dữ liệu ngày tạo từ Firebase format
 * - Tương thích với Firebase Realtime Database
 */
public class FirebaseAccount {
    // ID duy nhất của tài khoản (Firebase key)
    private String id;
    
    // Tên đăng nhập
    private String username;
    // Mật khẩu (đã được hash)
    private String password;
    // Email của người dùng
    private String email;
    
    // Ngày tạo tài khoản (có thể là Date hoặc Long từ Firebase)
    private Object createdAt;
    
    /**
     * Constructor mặc định cho Firebase (cần thiết để deserialize)
     */
    public FirebaseAccount() {}
    
    /**
     * Constructor tạo tài khoản mới với username và password
     * @param username Tên đăng nhập
     * @param password Mật khẩu
     */
    public FirebaseAccount(String username, String password) {
        this.username = username;
        this.password = password;
        this.createdAt = new Date();
    }
    
    /**
     * Constructor tạo tài khoản mới với đầy đủ thông tin
     * @param username Tên đăng nhập
     * @param password Mật khẩu
     * @param email Email
     */
    public FirebaseAccount(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.createdAt = new Date();
    }
    
    // ===== GETTERS AND SETTERS =====
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Lấy ngày tạo tài khoản
     * Xử lý chuyển đổi từ Firebase format (có thể là Date hoặc Long) sang Java Date
     * @return Ngày tạo tài khoản hoặc null nếu không có dữ liệu
     */
    public Date getCreatedAt() {
        if (createdAt instanceof Date) {
            return (Date) createdAt;
        } else if (createdAt instanceof Long) {
            return new Date((Long) createdAt);
        }
        return null;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }
} 