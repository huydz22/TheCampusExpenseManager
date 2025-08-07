package com.budgetwise.campusexpensemanager.firebase.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;

/**
 * FirebaseRepository - Base class cho các repository tương tác với Firebase Database
 * Chức năng chính:
 * - Khởi tạo kết nối đến Firebase Database
 * - Cung cấp các phương thức tiện ích để truy cập database
 * - Sử dụng region Singapore để tối ưu tốc độ
 */
public class FirebaseRepository {
    // Instance của Firebase Database
    protected final FirebaseDatabase database;
    
    /**
     * Constructor khởi tạo kết nối đến Firebase Database
     * Sử dụng region Singapore để tối ưu tốc độ cho khu vực châu Á
     */
    public FirebaseRepository() {
        // Sử dụng region Singapore để phù hợp với expense repository đang hoạt động
        this.database = FirebaseDatabase.getInstance("https://campus-expense-manager-c16e3-default-rtdb.asia-southeast1.firebasedatabase.app");
    }
    
    /**
     * Lấy DatabaseReference cho đường dẫn cụ thể
     * @param path Đường dẫn trong database
     * @return DatabaseReference cho đường dẫn
     */
    protected DatabaseReference getReference(String path) {
        return database.getReference(path);
    }
    
    /**
     * Lấy DatabaseReference cho child node
     * @param parentPath Đường dẫn parent
     * @param childPath Đường dẫn child
     * @return DatabaseReference cho child node
     */
    protected DatabaseReference getChildReference(String parentPath, String childPath) {
        return database.getReference(parentPath).child(childPath);
    }
    
    /**
     * Lấy Query object cho đường dẫn cụ thể
     * @param path Đường dẫn trong database
     * @return Query object cho đường dẫn
     */
    protected Query getQuery(String path) {
        return database.getReference(path);
    }
} 