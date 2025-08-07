package com.budgetwise.campusexpensemanager.models;

import java.util.Calendar;

/**
 * CalendarDay - Model class đại diện cho một ngày trong lịch
 * Chức năng chính:
 * - Lưu trữ thông tin ngày, tháng, năm
 * - Quản lý trạng thái ngày (hôm nay, tháng hiện tại, được chọn)
 * - Theo dõi xem ngày có chi tiêu hay không
 * - Chuyển đổi sang Calendar object
 */
public class CalendarDay {
    // Số ngày (1-31)
    private int day;
    // Tháng (0-11, theo Calendar)
    private int month;
    // Năm
    private int year;
    // Có phải ngày trong tháng hiện tại không
    private boolean isCurrentMonth;
    // Có phải hôm nay không
    private boolean isToday;
    // Có chi tiêu trong ngày này không
    private boolean hasExpenses;
    // Có được chọn không
    private boolean isSelected;

    /**
     * Constructor tạo ngày trong lịch cơ bản
     * @param day Số ngày
     * @param month Tháng (0-11)
     * @param year Năm
     * @param isCurrentMonth Có phải tháng hiện tại không
     * @param isToday Có phải hôm nay không
     */
    public CalendarDay(int day, int month, int year, boolean isCurrentMonth, boolean isToday) {
        this.day = day;
        this.month = month;
        this.year = year;
        this.isCurrentMonth = isCurrentMonth;
        this.isToday = isToday;
        this.hasExpenses = false;
        this.isSelected = false;
    }

    /**
     * Constructor tạo ngày trong lịch với thông tin chi tiêu
     * @param day Số ngày
     * @param month Tháng (0-11)
     * @param year Năm
     * @param isCurrentMonth Có phải tháng hiện tại không
     * @param isToday Có phải hôm nay không
     * @param hasExpenses Có chi tiêu trong ngày này không
     */
    public CalendarDay(int day, int month, int year, boolean isCurrentMonth, boolean isToday, boolean hasExpenses) {
        this.day = day;
        this.month = month;
        this.year = year;
        this.isCurrentMonth = isCurrentMonth;
        this.isToday = isToday;
        this.hasExpenses = hasExpenses;
        this.isSelected = false;
    }

    // ===== GETTERS AND SETTERS =====

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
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

    public boolean isCurrentMonth() {
        return isCurrentMonth;
    }

    public void setCurrentMonth(boolean currentMonth) {
        isCurrentMonth = currentMonth;
    }

    public boolean isToday() {
        return isToday;
    }

    public void setToday(boolean today) {
        isToday = today;
    }

    public boolean hasExpenses() {
        return hasExpenses;
    }

    public void setHasExpenses(boolean hasExpenses) {
        this.hasExpenses = hasExpenses;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    /**
     * Chuyển đổi CalendarDay sang Calendar object
     * @return Calendar object với ngày, tháng, năm tương ứng
     */
    public Calendar toCalendar() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day);
        return calendar;
    }

    @Override
    public String toString() {
        return "CalendarDay{" +
                "day=" + day +
                ", month=" + month +
                ", year=" + year +
                ", isCurrentMonth=" + isCurrentMonth +
                ", isToday=" + isToday +
                '}';
    }
} 