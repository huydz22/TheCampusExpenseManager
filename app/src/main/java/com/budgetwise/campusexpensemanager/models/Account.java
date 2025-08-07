package com.budgetwise.campusexpensemanager.models;

/**
 * Account - Model class đại diện cho tài khoản người dùng
 * Chức năng chính:
 * - Lưu trữ thông tin tài khoản người dùng
 * - Quản lý thông tin đăng nhập
 * - Theo dõi thời gian tạo tài khoản
 */
public class Account {
    // ID duy nhất của tài khoản
    public int id;
    // Tên đăng nhập
    public String username;
    // Mật khẩu (đã được hash)
    public String password;
    // Thời gian tạo tài khoản (timestamp)
    public long createdAt;
}
