package com.budgetwise.campusexpensemanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.firebase.FirebaseManager;
import com.budgetwise.campusexpensemanager.firebase.models.FirebaseAccount;
import com.budgetwise.campusexpensemanager.utils.SessionManager;
import com.budgetwise.campusexpensemanager.utils.PasswordHasher;
import com.budgetwise.campusexpensemanager.auth.LocalAuthManager;

public class LoginActivity extends AppCompatActivity {

    EditText usernameInput, passwordInput;
    Button loginButton;
    TextView goToRegister;
    private FirebaseManager firebaseManager;
    private DynamicGradientView dynamicGradientView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameInput = findViewById(R.id.input_username);
        passwordInput = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.button_login);
        goToRegister = findViewById(R.id.text_register);
        dynamicGradientView = findViewById(R.id.dynamic_gradient_background);
        
        // Initialize Firebase manager
        firebaseManager = FirebaseManager.getInstance();
        
        // Request notification permission for first-time users
        requestNotificationPermission();
        
        // Start the dynamic gradient animation
        if (dynamicGradientView != null) {
            dynamicGradientView.startAnimation();
        }
        
        // Enable anonymous authentication
        com.google.firebase.auth.FirebaseAuth.getInstance().signInAnonymously()
            .addOnSuccessListener(authResult -> {
                android.util.Log.d("LoginActivity", "Firebase auth ready");
            })
            .addOnFailureListener(e -> {
                android.util.Log.e("LoginActivity", "Firebase auth failed: " + e.getMessage());
            });

        // Auto-login if session exists
        SessionManager session = new SessionManager(getApplicationContext());
        if (session.isLoggedIn()) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        loginButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Add loading indicator
            loginButton.setEnabled(false);
            loginButton.setText("Logging in...");

            // Use LocalAuthManager for SQLite authentication
            LocalAuthManager localAuthManager = new LocalAuthManager(this);
            
            // Attempt local login
            LocalAuthManager.AuthResult result = localAuthManager.loginUser(username, password);
            
            if (result.isSuccess()) {
                // Login successful
                Toast.makeText(LoginActivity.this, result.getMessage(), Toast.LENGTH_SHORT).show();
                
                // Schedule daily notifications after successful login
                com.budgetwise.campusexpensemanager.notifications.DailyNotificationService dailyNotificationService = 
                    new com.budgetwise.campusexpensemanager.notifications.DailyNotificationService(LoginActivity.this);
                dailyNotificationService.scheduleDailyNotifications();
                
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                // Login failed
                loginButton.setEnabled(true);
                loginButton.setText("Login");
                Toast.makeText(LoginActivity.this, result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        goToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }
    
    private void requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                // Use system default permission request
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifications enabled! You'll receive daily budget reminders.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "You can enable notifications later in Settings if you change your mind.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
