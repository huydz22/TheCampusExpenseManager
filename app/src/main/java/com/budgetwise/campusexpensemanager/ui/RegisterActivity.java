package com.budgetwise.campusexpensemanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.budgetwise.campusexpensemanager.auth.LocalAuthManager;

import androidx.appcompat.app.AppCompatActivity;

import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.firebase.FirebaseManager;
import com.budgetwise.campusexpensemanager.firebase.models.FirebaseAccount;
import com.budgetwise.campusexpensemanager.utils.PasswordHasher;

public class RegisterActivity extends AppCompatActivity {

    EditText usernameInput, emailInput, passwordInput, confirmPasswordInput;
    Button registerButton;
    private FirebaseManager firebaseManager;
    private DynamicGradientView dynamicGradientView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        usernameInput = findViewById(R.id.input_username);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        confirmPasswordInput = findViewById(R.id.input_confirm_password);
        registerButton = findViewById(R.id.button_register);
        dynamicGradientView = findViewById(R.id.dynamic_gradient_background);
        
        // Initialize Firebase manager
        firebaseManager = FirebaseManager.getInstance();
        
        // Enable anonymous authentication
        com.google.firebase.auth.FirebaseAuth.getInstance().signInAnonymously()
            .addOnSuccessListener(authResult -> {
                android.util.Log.d("RegisterActivity", "Firebase auth ready");
            })
            .addOnFailureListener(e -> {
                android.util.Log.e("RegisterActivity", "Firebase auth failed: " + e.getMessage());
            });
        
        // Start the dynamic gradient animation
        if (dynamicGradientView != null) {
            dynamicGradientView.startAnimation();
        }
        

        

        


        TextView goToLogin = findViewById(R.id.text_go_to_login);
        goToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });



        registerButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String confirmPassword = confirmPasswordInput.getText().toString().trim();

            // Clear previous errors
            usernameInput.setError(null);
            emailInput.setError(null);
            passwordInput.setError(null);
            confirmPasswordInput.setError(null);

            // Validation
            if (!validateRegistrationInputs(username, email, password, confirmPassword)) {
                return;
            }

            // Add loading indicator
            registerButton.setEnabled(false);
            registerButton.setText("Checking Availability...");

            checkUsernameAndEmailAvailability(username, email, password);
        });
    }
    
    private boolean validateRegistrationInputs(String username, String email, String password, String confirmPassword) {
        // Check if all fields are filled
        if (username.isEmpty()) {
            usernameInput.setError("Username is required");
            return false;
        }
        
        if (email.isEmpty()) {
            emailInput.setError("Email is required");
            return false;
        }
        
        if (password.isEmpty()) {
            passwordInput.setError("Password is required");
            return false;
        }
        
        if (confirmPassword.isEmpty()) {
            confirmPasswordInput.setError("Please confirm your password");
            return false;
        }
        
        // Check minimum length requirements
        if (username.length() < 3) {
            usernameInput.setError("Username must be at least 3 characters");
            return false;
        }
        
        if (password.length() < 8) {
            passwordInput.setError("Password must be at least 8 characters");
            return false;
        }
        
        // Kiểm tra mật khẩu mạnh
        if (!isStrongPassword(password)) {
            passwordInput.setError("Password must contain at least 1 uppercase letter and 1 special character");
            return false;
        }
        
        // Check email format
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Please enter a valid email address");
            return false;
        }
        
        // Check if passwords match
        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            return false;
        }
        
        return true;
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
    
    private void checkUsernameAndEmailAvailability(String username, String email, String password) {
        // Use LocalAuthManager for SQLite registration
        LocalAuthManager localAuthManager = new LocalAuthManager(this);
        
        // Attempt to register user
        LocalAuthManager.AuthResult result = localAuthManager.registerUser(username, password, email);
        
        if (result.isSuccess()) {
            // Registration successful
            registerButton.setEnabled(true);
            registerButton.setText("Register");
            Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else {
            // Registration failed
            registerButton.setEnabled(true);
            registerButton.setText("Register");
            
            // Show specific error messages
            if (result.getMessage().contains("Username đã tồn tại")) {
                usernameInput.setError("Username already exists");
            } else if (result.getMessage().contains("Email đã được sử dụng")) {
                emailInput.setError("Email already exists");
            } else {
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

}
