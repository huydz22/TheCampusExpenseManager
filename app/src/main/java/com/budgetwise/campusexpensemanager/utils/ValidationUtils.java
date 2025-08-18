package com.budgetwise.campusexpensemanager.utils;

import android.text.TextUtils;
import android.util.Patterns;

import java.util.Calendar;
import java.util.Date;

/**
 * Utility class for validation operations across the application.
 * Provides centralized validation logic for forms and data.
 */
public final class ValidationUtils {
    
    // Prevent instantiation
    private ValidationUtils() {}
    
    /**
     * Validates email format
     */
    public static boolean isValidEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    /**
     * Validates password strength
     */
    public static boolean isValidPassword(String password) {
        if (TextUtils.isEmpty(password)) {
            return false;
        }
        
        // Kiểm tra độ dài
        if (password.length() < AppConstants.MIN_PASSWORD_LENGTH || 
            password.length() > AppConstants.MAX_PASSWORD_LENGTH) {
            return false;
        }
        
        // Kiểm tra mật khẩu mạnh (có chữ hoa và ký hiệu đặc biệt)
        boolean hasUpperCase = false;
        boolean hasSpecialChar = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpperCase = true;
            }
            if (isSpecialCharacter(c)) {
                hasSpecialChar = true;
            }
        }
        
        return hasUpperCase && hasSpecialChar;
    }
    
    /**
     * Kiểm tra ký tự có phải là ký hiệu đặc biệt không
     * @param c Ký tự cần kiểm tra
     * @return true nếu là ký hiệu đặc biệt
     */
    private static boolean isSpecialCharacter(char c) {
        // Các ký hiệu đặc biệt phổ biến
        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        return specialChars.indexOf(c) != -1;
    }
    
    /**
     * Validates amount (must be positive and within limits)
     */
    public static boolean isValidAmount(double amount) {
        return amount >= AppConstants.MIN_AMOUNT && amount <= AppConstants.MAX_AMOUNT;
    }
    
    /**
     * Validates amount string
     */
    public static boolean isValidAmountString(String amountStr) {
        if (TextUtils.isEmpty(amountStr)) {
            return false;
        }
        try {
            double amount = Double.parseDouble(amountStr);
            return isValidAmount(amount);
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Validates description (not empty and within length limits)
     */
    public static boolean isValidDescription(String description) {
        if (TextUtils.isEmpty(description)) {
            return false;
        }
        String trimmed = description.trim();
        return trimmed.length() >= AppConstants.MIN_DESCRIPTION_LENGTH && 
               trimmed.length() <= AppConstants.MAX_DESCRIPTION_LENGTH;
    }
    
    /**
     * Validates date (not null and not in the future for expenses)
     */
    public static boolean isValidExpenseDate(Date date) {
        if (date == null) {
            return false;
        }
        // Expenses should not be in the future
        return !date.after(new Date());
    }
    
    /**
     * Validates budget date (not null and not in the past for budgets)
     */
    public static boolean isValidBudgetDate(Date date) {
        if (date == null) {
            return false;
        }
        // Budgets can be set for current or future months
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        
        return !date.before(calendar.getTime());
    }
    
    /**
     * Validates category (not empty and exists in predefined list)
     */
    public static boolean isValidCategory(String category) {
        if (TextUtils.isEmpty(category)) {
            return false;
        }
        for (String validCategory : AppConstants.EXPENSE_CATEGORIES) {
            if (validCategory.equals(category)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Validates month (1-12)
     */
    public static boolean isValidMonth(int month) {
        return month >= 1 && month <= 12;
    }
    
    /**
     * Validates year (reasonable range)
     */
    public static boolean isValidYear(int year) {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        return year >= currentYear - 10 && year <= currentYear + 10;
    }
    
    /**
     * Validates account ID (not empty)
     */
    public static boolean isValidAccountId(String accountId) {
        return !TextUtils.isEmpty(accountId);
    }
    
    /**
     * Validates budget limit (positive and within limits)
     */
    public static boolean isValidBudgetLimit(double limit) {
        return limit > 0 && limit <= AppConstants.MAX_BUDGET_AMOUNT;
    }
    
    /**
     * Validates expense amount (positive and within limits)
     */
    public static boolean isValidExpenseAmount(double amount) {
        return amount > 0 && amount <= AppConstants.MAX_EXPENSE_AMOUNT;
    }
    
    /**
     * Gets validation error message for email
     */
    public static String getEmailErrorMessage(String email) {
        if (TextUtils.isEmpty(email)) {
            return "Email is required";
        }
        if (!isValidEmail(email)) {
            return AppConstants.ERROR_INVALID_EMAIL;
        }
        return null;
    }
    
    /**
     * Gets validation error message for password
     */
    public static String getPasswordErrorMessage(String password) {
        if (TextUtils.isEmpty(password)) {
            return "Password is required";
        }
        if (!isValidPassword(password)) {
            return AppConstants.ERROR_INVALID_PASSWORD;
        }
        return null;
    }
    
    /**
     * Gets validation error message for amount
     */
    public static String getAmountErrorMessage(double amount) {
        if (!isValidAmount(amount)) {
            return AppConstants.ERROR_INVALID_AMOUNT;
        }
        return null;
    }
    
    /**
     * Gets validation error message for description
     */
    public static String getDescriptionErrorMessage(String description) {
        if (TextUtils.isEmpty(description)) {
            return "Description is required";
        }
        if (!isValidDescription(description)) {
            return AppConstants.ERROR_INVALID_DESCRIPTION;
        }
        return null;
    }
    
    /**
     * Gets validation error message for category
     */
    public static String getCategoryErrorMessage(String category) {
        if (TextUtils.isEmpty(category)) {
            return "Category is required";
        }
        if (!isValidCategory(category)) {
            return "Please select a valid category";
        }
        return null;
    }
    
    /**
     * Validates form data for expense
     */
    public static ValidationResult validateExpenseForm(String description, double amount, 
                                                    String category, Date date) {
        ValidationResult result = new ValidationResult();
        
        String descError = getDescriptionErrorMessage(description);
        if (descError != null) {
            result.addError("description", descError);
        }
        
        String amountError = getAmountErrorMessage(amount);
        if (amountError != null) {
            result.addError("amount", amountError);
        }
        
        String categoryError = getCategoryErrorMessage(category);
        if (categoryError != null) {
            result.addError("category", categoryError);
        }
        
        if (!isValidExpenseDate(date)) {
            result.addError("date", "Please select a valid date");
        }
        
        return result;
    }
    
    /**
     * Validates form data for budget
     */
    public static ValidationResult validateBudgetForm(String description, double limit, 
                                                   int month, int year) {
        ValidationResult result = new ValidationResult();
        
        String descError = getDescriptionErrorMessage(description);
        if (descError != null) {
            result.addError("description", descError);
        }
        
        if (!isValidBudgetLimit(limit)) {
            result.addError("limit", "Please enter a valid budget limit");
        }
        
        if (!isValidMonth(month)) {
            result.addError("month", "Please select a valid month");
        }
        
        if (!isValidYear(year)) {
            result.addError("year", "Please select a valid year");
        }
        
        return result;
    }
    
    /**
     * Validation result class to hold multiple validation errors
     */
    public static class ValidationResult {
        private final java.util.Map<String, String> errors = new java.util.HashMap<>();
        
        public void addError(String field, String message) {
            errors.put(field, message);
        }
        
        public boolean isValid() {
            return errors.isEmpty();
        }
        
        public String getError(String field) {
            return errors.get(field);
        }
        
        public java.util.Map<String, String> getAllErrors() {
            return new java.util.HashMap<>(errors);
        }
        
        public String getFirstError() {
            if (errors.isEmpty()) {
                return null;
            }
            return errors.values().iterator().next();
        }
    }
} 