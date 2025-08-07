package com.budgetwise.campusexpensemanager.models;

import java.io.Serializable;

/**
 * BaseModel - Class cơ sở cho tất cả các model dữ liệu trong ứng dụng
 * Chức năng chính:
 * - Cung cấp cấu trúc chung cho tất cả models
 * - Quản lý ID, thời gian tạo và cập nhật
 * - Cung cấp các phương thức tiện ích chung
 */
public abstract class BaseModel implements Serializable {
    
    // Các trường chung mà hầu hết models sẽ có
    protected String id;
    protected long createdAt;
    protected long updatedAt;
    
    // Hằng số cho các thao tác chung
    protected static final String DEFAULT_ID = "";
    protected static final long DEFAULT_TIMESTAMP = 0L;
    
    /**
     * Constructor mặc định
     * Khởi tạo ID rỗng và timestamp hiện tại
     */
    public BaseModel() {
        this.id = DEFAULT_ID;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
    }
    
    /**
     * Constructor với ID cụ thể
     * @param id ID của model
     */
    public BaseModel(String id) {
        this.id = id != null ? id : DEFAULT_ID;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
    }
    
    // ===== GETTERS AND SETTERS =====
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id != null ? id : DEFAULT_ID;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // ===== UTILITY METHODS =====
    
    /**
     * Kiểm tra xem model có hợp lệ không
     * @return true nếu ID không null và không rỗng
     */
    public boolean isValid() {
        return id != null && !id.isEmpty();
    }
    
    /**
     * Cập nhật timestamp cập nhật thành thời gian hiện tại
     */
    public void updateTimestamp() {
        this.updatedAt = System.currentTimeMillis();
    }
    
    /**
     * So sánh hai model dựa trên ID
     * @param obj Object cần so sánh
     * @return true nếu hai model có cùng ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BaseModel baseModel = (BaseModel) obj;
        return id != null ? id.equals(baseModel.id) : baseModel.id == null;
    }
    
    /**
     * Tính hash code dựa trên ID
     * @return Hash code của ID
     */
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
} 