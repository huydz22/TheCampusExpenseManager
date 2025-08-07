package com.budgetwise.campusexpensemanager.models;

/**
 * Budget - Model class đại diện cho ngân sách chi tiêu
 * Chức năng chính:
 * - Lưu trữ thông tin ngân sách theo danh mục và thời gian
 * - Quản lý giới hạn chi tiêu cho từng danh mục
 * - Theo dõi ngân sách theo tháng/năm
 */
public class Budget {
    // ID duy nhất của ngân sách
    public String id;
    // ID tài khoản sở hữu ngân sách này
    public String accountId;
    // Danh mục chi tiêu (ăn uống, giải trí, vận chuyển...)
    public String category;
    // Giới hạn chi tiêu cho danh mục này
    public double limit;
    // Tháng của ngân sách (1-12)
    public int month;
    // Năm của ngân sách
    public int year;
}
