package com.budgetwise.campusexpensemanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.budgetwise.campusexpensemanager.models.UserSettings;
import com.budgetwise.campusexpensemanager.utils.PasswordHasher;

/**
 * UserDatabaseHelper - SQLite database helper cho user accounts
 * Quản lý đăng ký, đăng nhập local
 */
public class UserDatabaseHelper extends SQLiteOpenHelper {
    
    // Database info
    private static final String DATABASE_NAME = "campus_expense_users.db";
    private static final int DATABASE_VERSION = 1;
    
    // Table info
    private static final String TABLE_USERS = "users";
    private static final String TABLE_SETTINGS = "user_settings";
    
    // User table columns
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD_HASH = "password_hash";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_CREATED_AT = "created_at";
    private static final String COLUMN_LAST_LOGIN = "last_login";
    
    // Settings table columns (đã có trong SettingsDatabaseHelper)
    private static final String COLUMN_THEME = "theme";
    private static final String COLUMN_CURRENCY = "currency";
    private static final String COLUMN_LANGUAGE = "language";
    private static final String COLUMN_DAILY_NOTIFICATIONS = "daily_notifications";
    private static final String COLUMN_BUDGET_ALERTS = "budget_alerts";
    private static final String COLUMN_EXPENSE_REMINDERS = "expense_reminders";
    private static final String COLUMN_LAST_UPDATED = "last_updated";
    
    // Create tables SQL
    private static final String CREATE_TABLE_USERS = 
        "CREATE TABLE " + TABLE_USERS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_USERNAME + " TEXT UNIQUE NOT NULL, " +
        COLUMN_PASSWORD_HASH + " TEXT NOT NULL, " +
        COLUMN_EMAIL + " TEXT UNIQUE, " +
        COLUMN_CREATED_AT + " INTEGER NOT NULL, " +
        COLUMN_LAST_LOGIN + " INTEGER" +
        ")";
    
    private static final String CREATE_TABLE_SETTINGS = 
        "CREATE TABLE " + TABLE_SETTINGS + " (" +
        COLUMN_USERNAME + " TEXT PRIMARY KEY, " +
        COLUMN_THEME + " TEXT DEFAULT 'light', " +
        COLUMN_CURRENCY + " TEXT DEFAULT 'VND', " +
        COLUMN_LANGUAGE + " TEXT DEFAULT 'vi', " +
        COLUMN_DAILY_NOTIFICATIONS + " INTEGER DEFAULT 1, " +
        COLUMN_BUDGET_ALERTS + " INTEGER DEFAULT 1, " +
        COLUMN_EXPENSE_REMINDERS + " INTEGER DEFAULT 1, " +
        COLUMN_LAST_UPDATED + " INTEGER" +
        ")";
    
    private static final String TAG = "UserDatabaseHelper";
    
    public UserDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        Log.d(TAG, "UserDatabaseHelper initialized with database: " + DATABASE_NAME + " version: " + DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            Log.d(TAG, "Creating user tables...");
            Log.d(TAG, "Creating table: " + TABLE_USERS);
            db.execSQL(CREATE_TABLE_USERS);
            Log.d(TAG, "Creating table: " + TABLE_SETTINGS);
            db.execSQL(CREATE_TABLE_SETTINGS);
            Log.d(TAG, "User tables created successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error creating user tables: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop old tables and recreate for simplicity
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        onCreate(db);
    }
    
    /**
     * Đăng ký user mới
     * @param username Tên đăng nhập
     * @param password Mật khẩu (sẽ được hash)
     * @param email Email (optional)
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean registerUser(String username, String password, String email) {
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            Log.e(TAG, "Invalid username or password");
            return false;
        }
        
        // Hash password
        String passwordHash = PasswordHasher.hashPassword(password);
        if (passwordHash == null) {
            Log.e(TAG, "Failed to hash password");
            return false;
        }
        
        Log.d(TAG, "Registering user: " + username + " with hash: " + passwordHash.substring(0, 10) + "...");
        
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues userValues = new ContentValues();
        ContentValues settingsValues = new ContentValues();
        
        try {
            // Begin transaction
            db.beginTransaction();
            
            // Insert user
            userValues.put(COLUMN_USERNAME, username.trim());
            userValues.put(COLUMN_PASSWORD_HASH, passwordHash);
            userValues.put(COLUMN_EMAIL, email != null ? email.trim() : "");
            userValues.put(COLUMN_CREATED_AT, System.currentTimeMillis());
            
            long userId = db.insert(TABLE_USERS, null, userValues);
            if (userId == -1) {
                Log.e(TAG, "Failed to insert user");
                db.endTransaction();
                return false;
            }
            
            Log.d(TAG, "User inserted with ID: " + userId);
            
            // Insert default settings
            settingsValues.put(COLUMN_USERNAME, username.trim());
            settingsValues.put(COLUMN_THEME, "light");
            settingsValues.put(COLUMN_CURRENCY, "VND");
            settingsValues.put(COLUMN_LANGUAGE, "vi");
            settingsValues.put(COLUMN_DAILY_NOTIFICATIONS, 1);
            settingsValues.put(COLUMN_BUDGET_ALERTS, 1);
            settingsValues.put(COLUMN_EXPENSE_REMINDERS, 1);
            settingsValues.put(COLUMN_LAST_UPDATED, System.currentTimeMillis());
            
            long settingsId = db.insert(TABLE_SETTINGS, null, settingsValues);
            if (settingsId == -1) {
                Log.e(TAG, "Failed to insert settings, but user was created");
                // User created but settings failed - still consider it success
            } else {
                Log.d(TAG, "Settings inserted with ID: " + settingsId);
            }
            
            // Commit transaction
            db.setTransactionSuccessful();
            Log.d(TAG, "User registered successfully: " + username);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error registering user: " + e.getMessage());
            e.printStackTrace(); // Thêm stack trace để debug
            return false;
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }
    }
    
    /**
     * Đăng nhập user
     * @param username Tên đăng nhập
     * @param password Mật khẩu
     * @return true nếu đăng nhập thành công, false nếu thất bại
     */
    public boolean loginUser(String username, String password) {
        if (username == null || password == null) {
            Log.e(TAG, "Invalid username or password");
            return false;
        }
        
        Log.d(TAG, "Attempting login for user: " + username);
        
        SQLiteDatabase db = this.getReadableDatabase();
        
        try {
            String[] columns = {COLUMN_PASSWORD_HASH, COLUMN_ID};
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username.trim()};
            
            Log.d(TAG, "Querying database with selection: " + selection + " and args: " + selectionArgs[0]);
            
            Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, 
                                   null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                String storedHash = cursor.getString(cursor.getColumnIndex(COLUMN_PASSWORD_HASH));
                int userId = cursor.getInt(cursor.getColumnIndex(COLUMN_ID));
                
                Log.d(TAG, "User found with ID: " + userId);
                Log.d(TAG, "Stored hash: " + storedHash.substring(0, 10) + "...");
                
                // Hash the input password for comparison
                String inputHash = PasswordHasher.hashPassword(password);
                Log.d(TAG, "Input hash: " + inputHash.substring(0, 10) + "...");
                
                // Verify password
                if (PasswordHasher.verifyPassword(password, storedHash)) {
                    // Update last login time
                    updateLastLogin(username.trim());
                    Log.d(TAG, "User login successful: " + username);
                    cursor.close();
                    return true;
                } else {
                    Log.d(TAG, "Password verification failed for user: " + username);
                    Log.d(TAG, "Hash comparison failed - stored: " + storedHash + " vs input: " + inputHash);
                }
                
                cursor.close();
            } else {
                Log.d(TAG, "User not found: " + username);
                Log.d(TAG, "Cursor count: " + (cursor != null ? cursor.getCount() : "null"));
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during login: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.close();
        }
        
        return false;
    }
    
    /**
     * Cập nhật thời gian đăng nhập cuối
     * @param username Username cần cập nhật
     */
    private void updateLastLogin(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_LAST_LOGIN, System.currentTimeMillis());
            
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username};
            
            db.update(TABLE_USERS, values, selection, selectionArgs);
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating last login: " + e.getMessage());
        } finally {
            db.close();
        }
    }
    
    /**
     * Kiểm tra username đã tồn tại chưa
     * @param username Username cần kiểm tra
     * @return true nếu đã tồn tại, false nếu chưa
     */
    public boolean isUsernameExists(String username) {
        if (username == null) return false;
        
        SQLiteDatabase db = this.getReadableDatabase();
        boolean exists = false;
        
        try {
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username.trim()};
            
            Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USERNAME}, 
                                   selection, selectionArgs, null, null, null);
            
            exists = cursor != null && cursor.getCount() > 0;
            
            if (cursor != null) {
                cursor.close();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking username existence: " + e.getMessage());
        } finally {
            db.close();
        }
        
        return exists;
    }
    
    /**
     * Kiểm tra email đã tồn tại chưa
     * @param email Email cần kiểm tra
     * @return true nếu đã tồn tại, false nếu chưa
     */
    public boolean isEmailExists(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        
        SQLiteDatabase db = this.getReadableDatabase();
        boolean exists = false;
        
        try {
            String selection = COLUMN_EMAIL + " = ?";
            String[] selectionArgs = {email.trim()};
            
            Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_EMAIL}, 
                                   selection, selectionArgs, null, null, null);
            
            exists = cursor != null && cursor.getCount() > 0;
            
            if (cursor != null) {
                cursor.close();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking email existence: " + e.getMessage());
        } finally {
            db.close();
        }
        
        return exists;
    }
    
    /**
     * Debug method: In ra tất cả users trong database
     */
    public void debugPrintAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        
        try {
            Cursor cursor = db.query(TABLE_USERS, null, null, null, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                Log.d(TAG, "=== DEBUG: All Users in Database ===");
                do {
                    String username = cursor.getString(cursor.getColumnIndex(COLUMN_USERNAME));
                    String email = cursor.getString(cursor.getColumnIndex(COLUMN_EMAIL));
                    String hash = cursor.getString(cursor.getColumnIndex(COLUMN_PASSWORD_HASH));
                    long createdAt = cursor.getLong(cursor.getColumnIndex(COLUMN_CREATED_AT));
                    
                    Log.d(TAG, "User: " + username + 
                          ", Email: " + email + 
                          ", Hash: " + (hash != null ? hash.substring(0, 10) + "..." : "null") +
                          ", Created: " + createdAt);
                } while (cursor.moveToNext());
                Log.d(TAG, "=== END DEBUG ===");
            } else {
                Log.d(TAG, "DEBUG: No users found in database");
            }
            
            if (cursor != null) {
                cursor.close();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in debugPrintAllUsers: " + e.getMessage());
        } finally {
            db.close();
        }
    }
    
    /**
     * Lấy user settings
     * @param username Username cần lấy settings
     * @return UserSettings object hoặc null nếu không tìm thấy
     */
    public UserSettings getUserSettings(String username) {
        if (username == null) return null;
        
        SQLiteDatabase db = this.getReadableDatabase();
        UserSettings settings = null;
        
        try {
            String[] columns = {
                COLUMN_USERNAME, COLUMN_THEME, COLUMN_CURRENCY, COLUMN_LANGUAGE,
                COLUMN_DAILY_NOTIFICATIONS, COLUMN_BUDGET_ALERTS, 
                COLUMN_EXPENSE_REMINDERS, COLUMN_LAST_UPDATED
            };
            
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username.trim()};
            
            Cursor cursor = db.query(TABLE_SETTINGS, columns, selection, selectionArgs, 
                                   null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                settings = new UserSettings();
                settings.setUsername(cursor.getString(cursor.getColumnIndex(COLUMN_USERNAME)));
                settings.setTheme(cursor.getString(cursor.getColumnIndex(COLUMN_THEME)));
                settings.setCurrency(cursor.getString(cursor.getColumnIndex(COLUMN_CURRENCY)));
                settings.setLanguage(cursor.getString(cursor.getColumnIndex(COLUMN_LANGUAGE)));
                settings.setDailyNotifications(cursor.getInt(cursor.getColumnIndex(COLUMN_DAILY_NOTIFICATIONS)) == 1);
                settings.setBudgetAlerts(cursor.getInt(cursor.getColumnIndex(COLUMN_BUDGET_ALERTS)) == 1);
                settings.setExpenseReminders(cursor.getInt(cursor.getColumnIndex(COLUMN_EXPENSE_REMINDERS)) == 1);
                settings.setLastUpdated(cursor.getLong(cursor.getColumnIndex(COLUMN_LAST_UPDATED)));
            }
            
            if (cursor != null) {
                cursor.close();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading user settings: " + e.getMessage());
        } finally {
            db.close();
        }
        
        return settings;
    }
    
    /**
     * Lưu hoặc cập nhật user settings
     * @param settings UserSettings object cần lưu
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean saveSettings(UserSettings settings) {
        if (settings == null || settings.getUsername() == null) {
            Log.e(TAG, "Invalid settings data");
            return false;
        }
        
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        try {
            values.put(COLUMN_USERNAME, settings.getUsername());
            values.put(COLUMN_THEME, settings.getTheme());
            values.put(COLUMN_CURRENCY, settings.getCurrency());
            values.put(COLUMN_LANGUAGE, settings.getLanguage());
            values.put(COLUMN_DAILY_NOTIFICATIONS, settings.isDailyNotifications() ? 1 : 0);
            values.put(COLUMN_BUDGET_ALERTS, settings.isBudgetAlerts() ? 1 : 0);
            values.put(COLUMN_EXPENSE_REMINDERS, settings.isExpenseReminders() ? 1 : 0);
            values.put(COLUMN_LAST_UPDATED, System.currentTimeMillis());
            
            // Insert or replace (upsert)
            long result = db.replace(TABLE_SETTINGS, null, values);
            Log.d(TAG, "Settings saved for user: " + settings.getUsername());
            return result != -1;
            
        } catch (Exception e) {
            Log.e(TAG, "Error saving settings: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }
    
    /**
     * Kiểm tra database có hoạt động bình thường không
     * @return true nếu database hoạt động, false nếu có vấn đề
     */
    public boolean isDatabaseHealthy() {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean isHealthy = false;
        
        try {
            // Kiểm tra xem có thể query được không
            Cursor cursor = db.rawQuery("SELECT 1", null);
            if (cursor != null) {
                isHealthy = cursor.moveToFirst();
                cursor.close();
            }
            
            Log.d(TAG, "Database health check: " + (isHealthy ? "HEALTHY" : "UNHEALTHY"));
            
        } catch (Exception e) {
            Log.e(TAG, "Database health check failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.close();
        }
        
        return isHealthy;
    }
    
    /**
     * Kiểm tra xem tables có tồn tại không
     * @return true nếu cả 2 tables đều tồn tại
     */
    public boolean checkTablesExist() {
        SQLiteDatabase db = this.getReadableDatabase();
        boolean tablesExist = false;
        
        try {
            // Kiểm tra table users
            Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", 
                                      new String[]{TABLE_USERS});
            boolean usersTableExists = cursor != null && cursor.getCount() > 0;
            if (cursor != null) cursor.close();
            
            // Kiểm tra table settings
            cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", 
                               new String[]{TABLE_SETTINGS});
            boolean settingsTableExists = cursor != null && cursor.getCount() > 0;
            if (cursor != null) cursor.close();
            
            tablesExist = usersTableExists && settingsTableExists;
            
            Log.d(TAG, "Tables check - Users: " + usersTableExists + ", Settings: " + settingsTableExists);
            
        } catch (Exception e) {
            Log.e(TAG, "Table existence check failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.close();
        }
        
        return tablesExist;
    }
    
    /**
     * Test method: Kiểm tra mật khẩu đơn giản (không dùng loginUser)
     * @param username Username cần kiểm tra
     * @param password Mật khẩu cần kiểm tra
     * @return true nếu mật khẩu đúng, false nếu sai
     */
    public boolean testPasswordDirectly(String username, String password) {
        if (username == null || password == null) {
            Log.e(TAG, "Invalid parameters for test password");
            return false;
        }
        
        Log.d(TAG, "=== TEST PASSWORD DIRECTLY ===");
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Password to test: " + password);
        
        SQLiteDatabase db = this.getReadableDatabase();
        
        try {
            // Sử dụng tất cả columns để debug
            Cursor cursor = db.query(TABLE_USERS, null, null, null, null, null, null);
            
            if (cursor != null) {
                Log.d(TAG, "=== DEBUG: All columns in users table ===");
                String[] columnNames = cursor.getColumnNames();
                for (String colName : columnNames) {
                    Log.d(TAG, "Column: " + colName);
                }
                cursor.close();
            }
            
            // Query user cụ thể
            String[] columns = {COLUMN_PASSWORD_HASH, COLUMN_ID};
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username.trim()};
            
            Log.d(TAG, "Querying database with selection: " + selection + " and args: " + selectionArgs[0]);
            
            cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, 
                           null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                // Sử dụng column index an toàn
                int passwordHashIndex = cursor.getColumnIndex(COLUMN_PASSWORD_HASH);
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                
                Log.d(TAG, "Column indices - Password: " + passwordHashIndex + ", ID: " + idIndex);
                
                if (passwordHashIndex == -1 || idIndex == -1) {
                    Log.e(TAG, "Column not found in cursor!");
                    cursor.close();
                    return false;
                }
                
                String storedHash = cursor.getString(passwordHashIndex);
                int userId = cursor.getInt(idIndex);
                
                Log.d(TAG, "User found with ID: " + userId);
                Log.d(TAG, "Stored hash: " + (storedHash != null ? storedHash.substring(0, 10) + "..." : "null"));
                
                // Hash the input password for comparison
                String inputHash = PasswordHasher.hashPassword(password);
                Log.d(TAG, "Input hash: " + (inputHash != null ? inputHash.substring(0, 10) + "..." : "null"));
                
                // Verify password
                boolean isValid = PasswordHasher.verifyPassword(password, storedHash);
                Log.d(TAG, "Password verification result: " + isValid);
                
                cursor.close();
                return isValid;
            } else {
                Log.d(TAG, "User not found: " + username);
                Log.d(TAG, "Cursor count: " + (cursor != null ? cursor.getCount() : "null"));
                if (cursor != null) cursor.close();
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during test password: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }
    
    /**
     * Debug method: Kiểm tra mật khẩu hiện tại của user
     * @param username Username cần kiểm tra
     * @param password Mật khẩu cần kiểm tra
     * @return true nếu mật khẩu đúng, false nếu sai
     */
    public boolean debugCheckPassword(String username, String password) {
        if (username == null || password == null) {
            Log.e(TAG, "Invalid parameters for debug password check");
            return false;
        }
        
        Log.d(TAG, "=== DEBUG PASSWORD CHECK ===");
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Password to check: " + password);
        
        SQLiteDatabase db = this.getReadableDatabase();
        
        try {
            String[] columns = {COLUMN_PASSWORD_HASH, COLUMN_ID};
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username.trim()};
            
            Log.d(TAG, "Querying database with selection: " + selection + " and args: " + selectionArgs[0]);
            
            Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, 
                                   null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                String storedHash = cursor.getString(cursor.getColumnIndex(COLUMN_PASSWORD_HASH));
                int userId = cursor.getInt(cursor.getColumnIndex(COLUMN_ID));
                
                Log.d(TAG, "User found with ID: " + userId);
                Log.d(TAG, "Stored hash: " + (storedHash != null ? storedHash.substring(0, 10) + "..." : "null"));
                
                // Hash the input password for comparison
                String inputHash = PasswordHasher.hashPassword(password);
                Log.d(TAG, "Input hash: " + (inputHash != null ? inputHash.substring(0, 10) + "..." : "null"));
                
                // Verify password
                boolean isValid = PasswordHasher.verifyPassword(password, storedHash);
                Log.d(TAG, "Password verification result: " + isValid);
                
                cursor.close();
                return isValid;
            } else {
                Log.d(TAG, "User not found: " + username);
                Log.d(TAG, "Cursor count: " + (cursor != null ? cursor.getCount() : "null"));
                if (cursor != null) cursor.close();
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during debug password check: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }
    
    /**
     * Đổi mật khẩu cho user
     * @param username Username cần đổi mật khẩu
     * @param currentPassword Mật khẩu hiện tại
     * @param newPassword Mật khẩu mới
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean changePassword(String username, String currentPassword, String newPassword) {
        if (username == null || currentPassword == null || newPassword == null) {
            Log.e(TAG, "Invalid parameters for password change");
            return false;
        }
        
        Log.d(TAG, "=== CHANGE PASSWORD DEBUG ===");
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Current password length: " + (currentPassword != null ? currentPassword.length() : "null"));
        Log.d(TAG, "New password length: " + (newPassword != null ? newPassword.length() : "null"));
        
        SQLiteDatabase db = this.getWritableDatabase();
        
        try {
            // Debug: In ra tất cả users trước khi verify
            Log.d(TAG, "=== Users before password change ===");
            debugPrintAllUsers();
            
            // Verify current password first - sử dụng test trực tiếp thay vì loginUser
            Log.d(TAG, "Verifying current password for user: " + username);
            boolean currentPasswordValid = testPasswordDirectly(username, currentPassword);
            Log.d(TAG, "Current password verification result: " + currentPasswordValid);
            
            if (!currentPasswordValid) {
                Log.e(TAG, "Current password verification failed for user: " + username);
                return false;
            }
            
            Log.d(TAG, "Current password verified successfully");
            
            // Hash new password
            String newPasswordHash = PasswordHasher.hashPassword(newPassword);
            if (newPasswordHash == null) {
                Log.e(TAG, "Failed to hash new password");
                return false;
            }
            
            Log.d(TAG, "New password hashed successfully: " + newPasswordHash.substring(0, 10) + "...");
            
            // Update password in database
            ContentValues values = new ContentValues();
            values.put(COLUMN_PASSWORD_HASH, newPasswordHash);
            
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username.trim()};
            
            Log.d(TAG, "Updating password with selection: " + selection + " and args: " + selectionArgs[0]);
            
            int rowsAffected = db.update(TABLE_USERS, values, selection, selectionArgs);
            Log.d(TAG, "Rows affected by update: " + rowsAffected);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Password changed successfully for user: " + username);
                
                // Debug: In ra tất cả users sau khi thay đổi
                Log.d(TAG, "=== Users after password change ===");
                debugPrintAllUsers();
                
                return true;
            } else {
                Log.e(TAG, "No rows affected when updating password for user: " + username);
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error changing password: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }
    
    /**
     * Debug method: Kiểm tra cấu trúc database
     */
    public void debugDatabaseStructure() {
        SQLiteDatabase db = this.getReadableDatabase();
        
        try {
            Log.d(TAG, "=== DEBUG DATABASE STRUCTURE ===");
            
            // Kiểm tra tất cả tables
            Cursor tableCursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);
            if (tableCursor != null && tableCursor.moveToFirst()) {
                Log.d(TAG, "Tables in database:");
                do {
                    String tableName = tableCursor.getString(0);
                    Log.d(TAG, "Table: " + tableName);
                    
                    // Kiểm tra schema của từng table
                    Cursor schemaCursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
                    if (schemaCursor != null && schemaCursor.moveToFirst()) {
                        Log.d(TAG, "  Columns in " + tableName + ":");
                        do {
                            String colName = schemaCursor.getString(1);
                            String colType = schemaCursor.getString(2);
                            int notNull = schemaCursor.getInt(3);
                            int primaryKey = schemaCursor.getInt(5);
                            
                            Log.d(TAG, "    " + colName + " (" + colType + ") " + 
                                  (notNull == 1 ? "NOT NULL" : "NULL") + 
                                  (primaryKey == 1 ? " PRIMARY KEY" : ""));
                        } while (schemaCursor.moveToNext());
                        schemaCursor.close();
                    }
                    
                } while (tableCursor.moveToNext());
                tableCursor.close();
            }
            
            Log.d(TAG, "=== END DATABASE STRUCTURE ===");
            
        } catch (Exception e) {
            Log.e(TAG, "Error in debugDatabaseStructure: " + e.getMessage());
            e.printStackTrace();
        } finally {
            db.close();
        }
    }
    
    /**
     * Test method: Đổi mật khẩu đơn giản (không verify mật khẩu cũ)
     * @param username Username cần đổi mật khẩu
     * @param newPassword Mật khẩu mới
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean testChangePassword(String username, String newPassword) {
        if (username == null || newPassword == null) {
            Log.e(TAG, "Invalid parameters for test password change");
            return false;
        }
        
        Log.d(TAG, "=== TEST CHANGE PASSWORD ===");
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "New password length: " + (newPassword != null ? newPassword.length() : "null"));
        
        SQLiteDatabase db = this.getWritableDatabase();
        
        try {
            // Debug: Kiểm tra user có tồn tại trước khi update không
            Log.d(TAG, "=== DEBUG: Checking if user exists before update ===");
            Cursor checkCursor = db.query(TABLE_USERS, new String[]{COLUMN_USERNAME}, 
                                        COLUMN_USERNAME + " = ?", new String[]{username.trim()}, 
                                        null, null, null);
            
            if (checkCursor != null && checkCursor.moveToFirst()) {
                Log.d(TAG, "User exists in database: " + username);
                checkCursor.close();
            } else {
                Log.e(TAG, "User does not exist in database: " + username);
                if (checkCursor != null) checkCursor.close();
                return false;
            }
            
            // Hash new password
            String newPasswordHash = PasswordHasher.hashPassword(newPassword);
            if (newPasswordHash == null) {
                Log.e(TAG, "Failed to hash new password");
                return false;
            }
            
            Log.d(TAG, "New password hashed successfully: " + newPasswordHash.substring(0, 10) + "...");
            
            // Update password in database
            ContentValues values = new ContentValues();
            values.put(COLUMN_PASSWORD_HASH, newPasswordHash);
            
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username.trim()};
            
            Log.d(TAG, "Updating password with selection: " + selection + " and args: " + selectionArgs[0]);
            
            int rowsAffected = db.update(TABLE_USERS, values, selection, selectionArgs);
            Log.d(TAG, "Rows affected by update: " + rowsAffected);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Password changed successfully for user: " + username);
                
                // Debug: In ra tất cả users sau khi thay đổi
                Log.d(TAG, "=== Users after password change ===");
                debugPrintAllUsers();
                
                return true;
            } else {
                Log.e(TAG, "No rows affected when updating password for user: " + username);
                
                // Debug: Kiểm tra lại user sau khi update
                Cursor afterCursor = db.query(TABLE_USERS, new String[]{COLUMN_USERNAME, COLUMN_PASSWORD_HASH}, 
                                            COLUMN_USERNAME + " = ?", new String[]{username.trim()}, 
                                            null, null, null);
                
                if (afterCursor != null && afterCursor.moveToFirst()) {
                    String afterHash = afterCursor.getString(afterCursor.getColumnIndex(COLUMN_PASSWORD_HASH));
                    Log.d(TAG, "Password hash after update attempt: " + (afterHash != null ? afterHash.substring(0, 10) + "..." : "null"));
                    afterCursor.close();
                }
                
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in test change password: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }
}
