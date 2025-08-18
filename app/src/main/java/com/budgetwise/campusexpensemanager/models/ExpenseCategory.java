package com.budgetwise.campusexpensemanager.models;

/**
 * ExpenseCategory - Enum định nghĩa các danh mục chi tiêu trong ứng dụng
 * Chức năng chính:
 * - Định nghĩa các danh mục chi tiêu cố định
 * - Cung cấp tên hiển thị cho mỗi danh mục
 * - Chuyển đổi từ tên hiển thị sang enum
 */
public enum ExpenseCategory {
    // Tiền thuê nhà
    RENT("Rent"),
    // Thực phẩm và đồ gia dụng
    GROCERIES("Groceries"),
    // Vận chuyển (xe buýt, taxi, xăng xe...)
    TRANSPORTATION("Transportation"),
    // Tiện ích (điện, nước, internet...)
    UTILITIES("Utilities"),
    // Giải trí (xem phim, chơi game...)
    ENTERTAINMENT("Entertainment"),
    // Ăn uống ngoài (nhà hàng, cafe...)
    DINING("Dining"),
    // Mua sắm (quần áo, đồ dùng...)
    SHOPPING("Shopping"),
    // Sức khỏe (khám bệnh, thuốc...)
    HEALTH("Health"),
    // Giáo dục (học phí, sách vở...)
    EDUCATION("Education"),
    // Khác
    OTHER("Other");




    // Tên hiển thị của danh mục
    private final String displayName;

    /**
     * Constructor cho enum
     * @param displayName Tên hiển thị của danh mục
     */
    ExpenseCategory(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Lấy tên hiển thị của danh mục
     * @return Tên hiển thị
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Chuyển đổi từ tên hiển thị sang enum
     * @param displayName Tên hiển thị cần tìm
     * @return Enum tương ứng, hoặc OTHER nếu không tìm thấy
     */
    public static ExpenseCategory fromDisplayName(String displayName) {
        for (ExpenseCategory category : values()) {
            if (category.displayName.equals(displayName)) {
                return category;
            }
        }
        return OTHER;
    }
} 