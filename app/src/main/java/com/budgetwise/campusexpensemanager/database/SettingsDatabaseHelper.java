package com.budgetwise.campusexpensemanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.budgetwise.campusexpensemanager.models.UserSettings;

/**
 * SettingsDatabaseHelper - SQLite database helper cho user settings
 * Theo cấu trúc Repository Pattern của dự án
 */
public class SettingsDatabaseHelper extends SQLiteOpenHelper {
    
    // Database info
    private static final String DATABASE_NAME = "user_settings.db";
    private static final int DATABASE_VERSION = 1;
    
    // Table info
    private static final String TABLE_SETTINGS = "user_settings";
    
    // Column names
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_THEME = "theme";
    private static final String COLUMN_CURRENCY = "currency";
    private static final String COLUMN_LANGUAGE = "language";
    private static final String COLUMN_DAILY_NOTIFICATIONS = "daily_notifications";
    private static final String COLUMN_BUDGET_ALERTS = "budget_alerts";
    private static final String COLUMN_EXPENSE_REMINDERS = "expense_reminders";
    private static final String COLUMN_LAST_UPDATED = "last_updated";
    
    // Create table SQL
    private static final String CREATE_TABLE_SETTINGS = 
        "CREATE TABLE " + TABLE_SETTINGS + " (" +
        COLUMN_USERNAME + " TEXT PRIMARY KEY, " +
        COLUMN_THEME + " TEXT, " +
        COLUMN_CURRENCY + " TEXT, " +
        COLUMN_LANGUAGE + " TEXT, " +
        COLUMN_DAILY_NOTIFICATIONS + " INTEGER, " +
        COLUMN_BUDGET_ALERTS + " INTEGER, " +
        COLUMN_EXPENSE_REMINDERS + " INTEGER, " +
        COLUMN_LAST_UPDATED + " INTEGER" +
        ")";
    
    private static final String TAG = "SettingsDatabaseHelper";
    
    public SettingsDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL(CREATE_TABLE_SETTINGS);
            Log.d(TAG, "Settings table created successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error creating settings table: " + e.getMessage());
        }
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop old table and recreate for simplicity
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        onCreate(db);
    }
    
    /**
     * Lưu hoặc cập nhật user settings
     * @param settings UserSettings object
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
            values.put(COLUMN_LAST_UPDATED, settings.getLastUpdated());
            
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
     * Lấy user settings theo username
     * @param username Username cần tìm
     * @return UserSettings object hoặc null nếu không tìm thấy
     */
    public UserSettings getSettings(String username) {
        if (username == null) {
            Log.e(TAG, "Username is null");
            return null;
        }
        
        SQLiteDatabase db = this.getReadableDatabase();
        UserSettings settings = null;
        
        try {
            String[] columns = {
                COLUMN_USERNAME, COLUMN_THEME, COLUMN_CURRENCY, COLUMN_LANGUAGE,
                COLUMN_DAILY_NOTIFICATIONS, COLUMN_BUDGET_ALERTS, 
                COLUMN_EXPENSE_REMINDERS, COLUMN_LAST_UPDATED
            };
            
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username};
            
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
                
                Log.d(TAG, "Settings loaded for user: " + username);
            } else {
                Log.d(TAG, "No settings found for user: " + username);
            }
            
            if (cursor != null) {
                cursor.close();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading settings: " + e.getMessage());
        } finally {
            db.close();
        }
        
        return settings;
    }
    
    /**
     * Xóa user settings
     * @param username Username cần xóa
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean deleteSettings(String username) {
        if (username == null) {
            Log.e(TAG, "Username is null");
            return false;
        }
        
        SQLiteDatabase db = this.getWritableDatabase();
        
        try {
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username};
            
            int result = db.delete(TABLE_SETTINGS, selection, selectionArgs);
            Log.d(TAG, "Settings deleted for user: " + username);
            return result > 0;
            
        } catch (Exception e) {
            Log.e(TAG, "Error deleting settings: " + e.getMessage());
            return false;
        } finally {
            db.close();
        }
    }
    
    /**
     * Kiểm tra xem user có settings hay không
     * @param username Username cần kiểm tra
     * @return true nếu có settings, false nếu không
     */
    public boolean hasSettings(String username) {
        if (username == null) return false;
        
        SQLiteDatabase db = this.getReadableDatabase();
        boolean exists = false;
        
        try {
            String selection = COLUMN_USERNAME + " = ?";
            String[] selectionArgs = {username};
            
            Cursor cursor = db.query(TABLE_SETTINGS, new String[]{COLUMN_USERNAME}, 
                                   selection, selectionArgs, null, null, null);
            
            exists = cursor != null && cursor.getCount() > 0;
            
            if (cursor != null) {
                cursor.close();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking settings existence: " + e.getMessage());
        } finally {
            db.close();
        }
        
        return exists;
    }
}
