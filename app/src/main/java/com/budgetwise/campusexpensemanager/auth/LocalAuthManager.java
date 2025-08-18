package com.budgetwise.campusexpensemanager.auth;

import android.content.Context;
import android.util.Log;

import com.budgetwise.campusexpensemanager.database.UserDatabaseHelper;
import com.budgetwise.campusexpensemanager.models.UserSettings;
import com.budgetwise.campusexpensemanager.utils.SessionManager;

/**
 * LocalAuthManager - Quản lý authentication local sử dụng SQLite
 * Theo cấu trúc Manager Pattern của dự án
 */
public class LocalAuthManager {
    
    private static final String TAG = "LocalAuthManager";
    
    private final Context context;
    private final UserDatabaseHelper userDatabaseHelper;
    private final SessionManager sessionManager;
    
    public LocalAuthManager(Context context) {
        this.context = context;
        this.userDatabaseHelper = new UserDatabaseHelper(context);
        this.sessionManager = new SessionManager(context);
    }
    
    /**
     * Đăng ký user mới
     * @param username Tên đăng nhập
     * @param password Mật khẩu
     * @param email Email (optional)
     * @return AuthResult chứa kết quả đăng ký
     */
    public AuthResult registerUser(String username, String password, String email) {
        try {
            // Validation
            if (username == null || username.trim().isEmpty()) {
                return new AuthResult(false, "Username không được để trống");
            }
            
            if (password == null || password.trim().isEmpty()) {
                return new AuthResult(false, "Mật khẩu không được để trống");
            }
            
            if (username.trim().length() < 3) {
                return new AuthResult(false, "Username phải có ít nhất 3 ký tự");
            }
            
            if (password.trim().length() < 8) {
                return new AuthResult(false, "Mật khẩu phải có ít nhất 8 ký tự");
            }
            
            // Kiểm tra mật khẩu mạnh
            if (!isStrongPassword(password)) {
                return new AuthResult(false, "Mật khẩu phải có ít nhất 1 chữ viết hoa và 1 ký hiệu đặc biệt");
            }
            
            // Check username exists
            if (userDatabaseHelper.isUsernameExists(username.trim())) {
                return new AuthResult(false, "Username đã tồn tại");
            }
            
            // Check email exists (if provided)
            if (email != null && !email.trim().isEmpty()) {
                if (userDatabaseHelper.isEmailExists(email.trim())) {
                    return new AuthResult(false, "Email đã được sử dụng");
                }
            }
            
            // Kiểm tra database health trước khi đăng ký
            if (!userDatabaseHelper.isDatabaseHealthy()) {
                Log.e(TAG, "Database is not healthy");
                return new AuthResult(false, "Lỗi database, vui lòng thử lại");
            }
            
            if (!userDatabaseHelper.checkTablesExist()) {
                Log.e(TAG, "Database tables do not exist");
                return new AuthResult(false, "Lỗi cấu trúc database, vui lòng thử lại");
            }
            
            // Register user
            boolean success = userDatabaseHelper.registerUser(username.trim(), password.trim(), email);
            
            if (success) {
                Log.d(TAG, "User registered successfully: " + username);
                
                // Debug: In ra tất cả users sau khi đăng ký
                userDatabaseHelper.debugPrintAllUsers();
                
                return new AuthResult(true, "Đăng ký thành công");
            } else {
                Log.e(TAG, "Failed to register user: " + username);
                return new AuthResult(false, "Đăng ký thất bại, vui lòng thử lại");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during registration: " + e.getMessage());
            return new AuthResult(false, "Lỗi hệ thống: " + e.getMessage());
        }
    }
    
    /**
     * Đăng nhập user
     * @param username Tên đăng nhập
     * @param password Mật khẩu
     * @return AuthResult chứa kết quả đăng nhập
     */
    public AuthResult loginUser(String username, String password) {
        try {
            // Validation
            if (username == null || username.trim().isEmpty()) {
                return new AuthResult(false, "Username không được để trống");
            }
            
            if (password == null || password.trim().isEmpty()) {
                return new AuthResult(false, "Mật khẩu không được để trống");
            }
            
            // Kiểm tra database health trước khi đăng nhập
            if (!userDatabaseHelper.isDatabaseHealthy()) {
                Log.e(TAG, "Database is not healthy");
                return new AuthResult(false, "Lỗi database, vui lòng thử lại");
            }
            
            if (!userDatabaseHelper.checkTablesExist()) {
                Log.e(TAG, "Database tables do not exist");
                return new AuthResult(false, "Lỗi cấu trúc database, vui lòng thử lại");
            }
            
            // Debug: In ra tất cả users trước khi đăng nhập
            userDatabaseHelper.debugPrintAllUsers();
            
            // Attempt login
            boolean success = userDatabaseHelper.loginUser(username.trim(), password.trim());
            
            if (success) {
                // Login successful - save session with accountId
                // Sử dụng username làm accountId cho SQLite (vì không có Firebase key)
                String accountId = username.trim();
                sessionManager.login(username.trim(), accountId);
                
                // Load user settings
                UserSettings settings = userDatabaseHelper.getUserSettings(username.trim());
                if (settings != null) {
                    // Save settings to session if needed
                    Log.d(TAG, "User settings loaded for: " + username);
                }
                
                Log.d(TAG, "User login successful: " + username + " with accountId: " + accountId);
                return new AuthResult(true, "Đăng nhập thành công");
            } else {
                Log.d(TAG, "Login failed for user: " + username);
                return new AuthResult(false, "Username hoặc mật khẩu không đúng");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during login: " + e.getMessage());
            return new AuthResult(false, "Lỗi hệ thống: " + e.getMessage());
        }
    }
    
    /**
     * Đăng xuất user
     */
    public void logoutUser() {
        try {
            sessionManager.logout();
            Log.d(TAG, "User logged out successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error during logout: " + e.getMessage());
        }
    }
    
    /**
     * Kiểm tra user đã đăng nhập chưa
     * @return true nếu đã đăng nhập, false nếu chưa
     */
    public boolean isUserLoggedIn() {
        return sessionManager.isLoggedIn();
    }
    
    /**
     * Lấy username hiện tại
     * @return Username hoặc null nếu chưa đăng nhập
     */
    public String getCurrentUsername() {
        return sessionManager.getUsername();
    }
    
    /**
     * Lấy user settings
     * @param username Username cần lấy settings
     * @return UserSettings object hoặc null nếu không tìm thấy
     */
    public UserSettings getUserSettings(String username) {
        try {
            return userDatabaseHelper.getUserSettings(username);
        } catch (Exception e) {
            Log.e(TAG, "Error getting user settings: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Cập nhật user settings
     * @param settings UserSettings cần cập nhật
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean updateUserSettings(UserSettings settings) {
        try {
            if (settings == null || settings.getUsername() == null) {
                return false;
            }
            
            // Update settings in database
            boolean success = userDatabaseHelper.saveSettings(settings);
            
            if (success) {
                Log.d(TAG, "User settings updated for: " + settings.getUsername());
            } else {
                Log.e(TAG, "Failed to update user settings for: " + settings.getUsername());
            }
            
            return success;
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating user settings: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Kiểm tra kết nối internet (đơn giản)
     * @return true nếu có thể kết nối internet
     */
    public boolean isInternetAvailable() {
        try {
            // Simple internet check - có thể cải thiện sau
            Runtime runtime = Runtime.getRuntime();
            Process process = runtime.exec("/system/bin/ping -c 1 8.8.8.8");
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            Log.e(TAG, "Error checking internet: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * AuthResult - Kết quả của authentication operations
     */
    public static class AuthResult {
        private final boolean success;
        private final String message;
        
        public AuthResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
    }
    
    /**
     * Kiểm tra mật khẩu có đủ mạnh không
     * @param password Mật khẩu cần kiểm tra
     * @return true nếu mật khẩu mạnh, false nếu yếu
     */
    private boolean isStrongPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        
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
    private boolean isSpecialCharacter(char c) {
        // Các ký hiệu đặc biệt phổ biến
        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        return specialChars.indexOf(c) != -1;
    }
    
    /**
     * Đổi mật khẩu cho user
     * @param currentPassword Mật khẩu hiện tại
     * @param newPassword Mật khẩu mới
     * @return AuthResult chứa kết quả đổi mật khẩu
     */
    public AuthResult changePassword(String currentPassword, String newPassword) {
        try {
            // Kiểm tra user đã đăng nhập chưa
            if (!isUserLoggedIn()) {
                return new AuthResult(false, "Vui lòng đăng nhập để đổi mật khẩu");
            }
            
            String username = getCurrentUsername();
            if (username == null) {
                return new AuthResult(false, "Không tìm thấy thông tin user");
            }
            
            // Validation mật khẩu mới
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return new AuthResult(false, "Mật khẩu mới không được để trống");
            }
            
            if (newPassword.trim().length() < 8) {
                return new AuthResult(false, "Mật khẩu mới phải có ít nhất 8 ký tự");
            }
            
            if (!isStrongPassword(newPassword)) {
                return new AuthResult(false, "Mật khẩu mới phải có ít nhất 1 chữ viết hoa và 1 ký hiệu đặc biệt");
            }
            
            // Kiểm tra database health
            if (!userDatabaseHelper.isDatabaseHealthy()) {
                return new AuthResult(false, "Lỗi database, vui lòng thử lại");
            }
            
            // Debug: Kiểm tra cấu trúc database trước
            Log.d(TAG, "=== DEBUG: Checking database structure ===");
            userDatabaseHelper.debugDatabaseStructure();
            
            // Debug: Kiểm tra mật khẩu hiện tại trước - sử dụng test trực tiếp
            Log.d(TAG, "=== DEBUG: Checking current password before change ===");
            boolean currentPasswordValid = userDatabaseHelper.testPasswordDirectly(username, currentPassword);
            Log.d(TAG, "Current password check result: " + currentPasswordValid);
            
            if (!currentPasswordValid) {
                Log.e(TAG, "Current password is incorrect for user: " + username);
                return new AuthResult(false, "Mật khẩu hiện tại không đúng");
            }
            
            // Thực hiện đổi mật khẩu - sử dụng test method
            Log.d(TAG, "=== Using test change password method ===");
            boolean success = userDatabaseHelper.testChangePassword(username, newPassword);
            
            if (success) {
                Log.d(TAG, "Password changed successfully for user: " + username);
                return new AuthResult(true, "Đổi mật khẩu thành công");
            } else {
                Log.e(TAG, "Failed to change password for user: " + username);
                return new AuthResult(false, "Mật khẩu mới không đúng hoặc có lỗi xảy ra");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during password change: " + e.getMessage());
            return new AuthResult(false, "Lỗi hệ thống: " + e.getMessage());
        }
    }
}
