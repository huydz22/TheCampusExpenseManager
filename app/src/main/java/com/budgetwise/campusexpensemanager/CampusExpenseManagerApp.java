package com.budgetwise.campusexpensemanager;

import android.app.Application;
import com.google.firebase.FirebaseApp;

/**
 * CampusExpenseManagerApp - Application class chính của ứng dụng
 * Chức năng chính:
 * - Khởi tạo Firebase khi ứng dụng khởi động
 * - Quản lý lifecycle của ứng dụng
 * - Thiết lập các cấu hình toàn cục
 */
public class CampusExpenseManagerApp extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Khởi tạo Firebase khi ứng dụng khởi động
        FirebaseApp.initializeApp(this);
    }
} 