package com.budgetwise.campusexpensemanager.ui;

import android.content.Intent;
import android.util.Log;
import android.view.Gravity;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import com.budgetwise.campusexpensemanager.notifications.DailyNotificationService;

import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import com.budgetwise.campusexpensemanager.R;
import com.google.android.material.navigation.NavigationView;

/**
 * MainActivity - Activity chính của ứng dụng
 * Chức năng: 
 * - Khởi động notification service
 * - Chuyển hướng đến OverviewActivity (màn hình chính)
 */
public class MainActivity extends BaseActivity {

    // Drawer layout cho navigation menu
    private DrawerLayout drawerLayout;
    // Navigation view bên phải
    private NavigationView rightDrawer;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_dashboard;
    }

    @Override
    protected void setupActivity() {
        // Khởi động daily notification service để gửi thông báo hàng ngày
        DailyNotificationService dailyNotificationService = new DailyNotificationService(this);
        dailyNotificationService.scheduleDailyNotifications();
        
        // Chuyển hướng đến OverviewActivity làm màn hình chính
        // FLAG_ACTIVITY_CLEAR_TOP để xóa stack activity trước đó
        Intent overviewIntent = new Intent(this, OverviewActivity.class);
        overviewIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(overviewIntent);
        finish();
    }
}
