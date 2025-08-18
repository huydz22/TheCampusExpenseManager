package com.budgetwise.campusexpensemanager.utils;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Centralized constants for the entire application.
 * This class contains all constants used across the app to avoid magic numbers and strings.
 */
public final class AppConstants {
    
    // Prevent instantiation
    private AppConstants() {}
    
    // Database and Firebase
    public static final String FIREBASE_DATABASE_URL = "https://campus-expense-manager-default-rtdb.firebaseio.com/";
    public static final String FIREBASE_STORAGE_URL = "gs://campus-expense-manager.appspot.com";
    
    // Shared Preferences
    public static final String PREF_NAME = "CampusExpenseManagerPrefs";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";
    public static final String PREF_REMEMBER_ME = "remember_me";
    
    // Date and Time Formats
    public static final String DATE_FORMAT_MM_DD_YYYY = "MM/dd/yyyy";
    public static final String DATE_FORMAT_YYYY_MM_DD = "yyyy-MM-dd";
    public static final String TIME_FORMAT_HH_MM = "HH:mm";
    public static final String DATETIME_FORMAT_FULL = "MM/dd/yyyy HH:mm";
    public static final String MONTH_YEAR_FORMAT = "MMMM yyyy";
    public static final String DAY_FORMAT = "EEEE";
    
    // Currency and Number Formats
    public static final String CURRENCY_FORMAT = "$%.2f";
    public static final String PERCENTAGE_FORMAT = "%.1f%%";
    public static final String DECIMAL_FORMAT = "%.2f";
    public static final String INTEGER_FORMAT = "%d";
    
    // Default Values
    public static final String DEFAULT_CURRENCY = "$0.00";
    public static final String DEFAULT_PERCENTAGE = "0%";
    public static final String DEFAULT_STRING = "";
    public static final double DEFAULT_AMOUNT = 0.0;
    public static final int DEFAULT_INT = 0;
    public static final long DEFAULT_LONG = 0L;
    
    // Loading and Error States
    public static final String LOADING_TEXT = "Loading...";
    public static final String ERROR_TEXT = "Error";
    public static final String SUCCESS_TEXT = "Success";
    public static final String EMPTY_TEXT = "No data available";
    
    // Validation
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 50;
    public static final int MIN_EMAIL_LENGTH = 5;
    public static final int MAX_EMAIL_LENGTH = 100;
    public static final int MIN_DESCRIPTION_LENGTH = 1;
    public static final int MAX_DESCRIPTION_LENGTH = 100;
    public static final double MIN_AMOUNT = 0.01;
    public static final double MAX_AMOUNT = 999999.99;
    
    // Budget and Expense Limits
    public static final int MAX_UTILIZATION_PERCENTAGE = 1000;
    public static final int WARNING_THRESHOLD_MULTIPLIER = 10;
    public static final int EXTREME_OVERSPENDING_MULTIPLIER = 100;
    public static final int MAX_BUDGET_AMOUNT = 1000000;
    public static final int MAX_EXPENSE_AMOUNT = 1000000;
    
    // UI Constants
    public static final int ANIMATION_DURATION_SHORT = 200;
    public static final int ANIMATION_DURATION_MEDIUM = 300;
    public static final int ANIMATION_DURATION_LONG = 500;
    public static final int TOAST_DURATION_SHORT = 2000;
    public static final int TOAST_DURATION_LONG = 3500;
    
    // Request Codes
    public static final int REQUEST_CODE_ADD_EXPENSE = 1001;
    public static final int REQUEST_CODE_EDIT_EXPENSE = 1002;
    public static final int REQUEST_CODE_ADD_BUDGET = 1003;
    public static final int REQUEST_CODE_EDIT_BUDGET = 1004;
    public static final int REQUEST_CODE_IMAGE_PICKER = 1005;
    public static final int REQUEST_CODE_CAMERA = 1006;
    
    // Bundle Keys
    public static final String BUNDLE_EXPENSE = "expense";
    public static final String BUNDLE_BUDGET = "budget";
    public static final String BUNDLE_ACCOUNT = "account";
    public static final String BUNDLE_MODE = "mode";
    public static final String BUNDLE_ID = "id";
    public static final String BUNDLE_POSITION = "position";
    
    // Intent Actions
    public static final String ACTION_ADD_EXPENSE = "com.budgetwise.campusexpensemanager.ADD_EXPENSE";
    public static final String ACTION_EDIT_EXPENSE = "com.budgetwise.campusexpensemanager.EDIT_EXPENSE";
    public static final String ACTION_ADD_BUDGET = "com.budgetwise.campusexpensemanager.ADD_BUDGET";
    public static final String ACTION_EDIT_BUDGET = "com.budgetwise.campusexpensemanager.EDIT_BUDGET";
    public static final String ACTION_REFRESH_DATA = "com.budgetwise.campusexpensemanager.REFRESH_DATA";
    
    // Notification
    public static final String NOTIFICATION_CHANNEL_ID = "campus_expense_manager_channel";
    public static final String NOTIFICATION_CHANNEL_NAME = "Campus Expense Manager";
    public static final String NOTIFICATION_CHANNEL_DESCRIPTION = "Notifications for expense and budget reminders";
    public static final int NOTIFICATION_ID_DAILY = 1001;
    public static final int NOTIFICATION_ID_WEEKLY = 1002;
    public static final int NOTIFICATION_ID_MONTHLY = 1003;
    
    // Error Messages
    public static final String ERROR_INVALID_EMAIL = "Please enter a valid email address";
    public static final String ERROR_INVALID_PASSWORD = "Password must be at least 6 characters";
    public static final String ERROR_INVALID_AMOUNT = "Please enter a valid amount";
    public static final String ERROR_INVALID_DESCRIPTION = "Please enter a description";
    public static final String ERROR_NETWORK = "Network error. Please check your connection";
    public static final String ERROR_FIREBASE = "Database error. Please try again";
    public static final String ERROR_UNKNOWN = "An unknown error occurred";
    
    // Success Messages
    public static final String SUCCESS_LOGIN = "Login successful";
    public static final String SUCCESS_REGISTER = "Registration successful";
    public static final String SUCCESS_LOGOUT = "Logout successful";
    public static final String SUCCESS_SAVE = "Data saved successfully";
    public static final String SUCCESS_DELETE = "Data deleted successfully";
    public static final String SUCCESS_UPDATE = "Data updated successfully";
    
    // Warning Messages
    public static final String WARNING_BUDGET_EXCEEDED = "You have exceeded your budget!";
    public static final String WARNING_BUDGET_APPROACHING = "You are approaching your budget limit";
    public static final String WARNING_HIGH_SPENDING = "Warning: Spending is much higher than budget!";
    public static final String WARNING_LOW_BALANCE = "Your balance is getting low";
    
    // Category Names
    public static final String[] EXPENSE_CATEGORIES = {
        "Food & Dining",
        "Transportation",
        "Shopping",
        "Entertainment",
        "Education",
        "Healthcare",
        "Utilities",
        "Housing",
        "Personal Care",
        "Other"
    };
    
    // Month Names
    public static final String[] MONTH_NAMES = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };
    
    // Utility Methods
    public static SimpleDateFormat getDateFormat(String pattern) {
        return new SimpleDateFormat(pattern, Locale.getDefault());
    }
    
    public static boolean isValidEmail(String email) {
        return email != null && email.length() >= MIN_EMAIL_LENGTH && 
               email.length() <= MAX_EMAIL_LENGTH && email.contains("@");
    }
    
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH && 
               password.length() <= MAX_PASSWORD_LENGTH;
    }
    
    public static boolean isValidAmount(double amount) {
        return amount >= MIN_AMOUNT && amount <= MAX_AMOUNT;
    }
    
    public static boolean isValidDescription(String description) {
        return description != null && description.trim().length() >= MIN_DESCRIPTION_LENGTH && 
               description.trim().length() <= MAX_DESCRIPTION_LENGTH;
    }
} 