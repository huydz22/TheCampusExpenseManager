package com.budgetwise.campusexpensemanager.models;

/**
 * UserSettings - Model class đại diện cho cài đặt người dùng
 * Chứa thông tin: theme, currency, language, notifications
 */
public class UserSettings {
    // ID duy nhất của settings (username)
    private String username;
    
    // Theme preference (dark/light)
    private String theme;
    
    // Currency format (VND, USD, EUR...)
    private String currency;
    
    // Language setting (vi, en...)
    private String language;
    
    // Notification preferences
    private boolean dailyNotifications;
    private boolean budgetAlerts;
    private boolean expenseReminders;
    
    // Timestamp khi cập nhật settings
    private long lastUpdated;

    /**
     * Constructor mặc định
     */
    public UserSettings() {
        this.lastUpdated = System.currentTimeMillis();
    }

    /**
     * Constructor tạo settings mới
     */
    public UserSettings(String username) {
        this.username = username;
        this.theme = "light";
        this.currency = "VND";
        this.language = "vi";
        this.dailyNotifications = true;
        this.budgetAlerts = true;
        this.expenseReminders = true;
        this.lastUpdated = System.currentTimeMillis();
    }

    // ===== GETTERS AND SETTERS =====
    
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
        this.lastUpdated = System.currentTimeMillis();
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
        this.lastUpdated = System.currentTimeMillis();
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
        this.lastUpdated = System.currentTimeMillis();
    }

    public boolean isDailyNotifications() {
        return dailyNotifications;
    }

    public void setDailyNotifications(boolean dailyNotifications) {
        this.dailyNotifications = dailyNotifications;
        this.lastUpdated = System.currentTimeMillis();
    }

    public boolean isBudgetAlerts() {
        return budgetAlerts;
    }

    public void setBudgetAlerts(boolean budgetAlerts) {
        this.budgetAlerts = budgetAlerts;
        this.lastUpdated = System.currentTimeMillis();
    }

    public boolean isExpenseReminders() {
        return expenseReminders;
    }

    public void setExpenseReminders(boolean expenseReminders) {
        this.expenseReminders = expenseReminders;
        this.lastUpdated = System.currentTimeMillis();
    }

    public long getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
