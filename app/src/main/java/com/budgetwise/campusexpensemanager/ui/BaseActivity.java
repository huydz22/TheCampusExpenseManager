package com.budgetwise.campusexpensemanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.widget.EditText;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.utils.SessionManager;
import com.budgetwise.campusexpensemanager.utils.AppConstants;
import com.budgetwise.campusexpensemanager.utils.UIUtils;
import com.budgetwise.campusexpensemanager.utils.ValidationUtils;
import com.budgetwise.campusexpensemanager.utils.PasswordHasher;
import com.budgetwise.campusexpensemanager.firebase.repository.AccountRepository;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

/**
 * Base activity class that provides common functionality for all activities.
 * Implements navigation drawer, bottom navigation, and common UI operations.
 */
public abstract class BaseActivity extends AppCompatActivity {

    // UI Components
    protected BottomNavigationView bottomNavigationView;
    protected DrawerLayout drawerLayout;
    protected NavigationView navigationView;
    protected Toolbar toolbar;
    
    // Managers and Repositories
    protected SessionManager sessionManager;
    protected AccountRepository accountRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutResourceId());
        
        try {
            initializeManagers();
            initializeViews();
            setupBottomNavigation();
            setupActivity();
            loadEmailFromFirebaseAndSetupDrawer();
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error in onCreate: " + e.getMessage());
            e.printStackTrace();
            // Show error toast to user
            Toast.makeText(this, "Error initializing app: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Initialize managers and repositories
     */
    private void initializeManagers() {
        sessionManager = new SessionManager(this);
        accountRepository = new AccountRepository();
    }

    /**
     * Initialize common views
     */
    private void initializeViews() {
        bottomNavigationView = findViewById(R.id.bottom_nav);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);
        
        // Add null checks to prevent crashes
        if (drawerLayout == null) {
            android.util.Log.e("BaseActivity", "DrawerLayout not found");
        }
        if (navigationView == null) {
            android.util.Log.e("BaseActivity", "NavigationView not found");
        }
        if (toolbar == null) {
            android.util.Log.e("BaseActivity", "Toolbar not found");
        }
    }

    protected abstract int getLayoutResourceId();
    protected abstract void setupActivity();

    /**
     * Setup toolbar with title
     */
    protected void setupToolbar(String title) {
        try {
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(title);
                    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                    getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
                    android.util.Log.d("BaseActivity", "Toolbar setup completed successfully");
                } else {
                    android.util.Log.e("BaseActivity", "SupportActionBar is null");
                }
            } else {
                android.util.Log.e("BaseActivity", "Toolbar is null");
            }
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error setting up toolbar: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Setup navigation drawer
     */
    protected void setupDrawer() {
        if (drawerLayout != null) {
            setupDrawerContent();
            
            // Add drawer listener to handle drawer state changes
            drawerLayout.addDrawerListener(new androidx.drawerlayout.widget.DrawerLayout.DrawerListener() {
                @Override
                public void onDrawerSlide(@androidx.annotation.NonNull View drawerView, float slideOffset) {
                    // Optional: Handle drawer slide
                }

                @Override
                public void onDrawerOpened(@androidx.annotation.NonNull View drawerView) {
                    // Refresh drawer content when opened
                    refreshDrawerHeader();
                }

                @Override
                public void onDrawerClosed(@androidx.annotation.NonNull View drawerView) {
                    // Optional: Handle drawer close
                }

                @Override
                public void onDrawerStateChanged(int newState) {
                    // Optional: Handle state changes
                }
            });
        }
    }
    
    /**
     * Setup drawer content with user information
     */
    private void setupDrawerContent() {
        View drawerContent = findViewById(R.id.right_drawer);
        if (drawerContent == null) {
            android.util.Log.e("BaseActivity", "Right drawer content not found");
            return;
        }
        
        try {
            // Initialize dynamic gradient background
            DynamicGradientView drawerGradientView = drawerContent.findViewById(R.id.drawer_gradient_background);
            if (drawerGradientView != null) {
                drawerGradientView.startAnimation();
            }
            
            setupDrawerHeader(drawerContent);
            setupDrawerButtons(drawerContent);
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error setting up drawer content: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Setup drawer header with user info
     */
    private void setupDrawerHeader(View drawerContent) {
        try {
            // Set personalized greeting
            TextView greetingText = drawerContent.findViewById(R.id.header_greeting);
            if (greetingText != null) {
                String username = sessionManager.getUsername();
                String greeting = username != null && !username.isEmpty() 
                    ? "Hello " + username + "!" 
                    : "Hello User!";
                UIUtils.setTextViewText(greetingText, greeting);
            } else {
                android.util.Log.w("BaseActivity", "Greeting text view not found");
            }
            
            // Set email display
            TextView emailText = drawerContent.findViewById(R.id.header_email);
            if (emailText != null) {
                String userEmail = sessionManager.getUserEmail();
                String emailDisplay = userEmail != null && !userEmail.isEmpty() 
                    ? userEmail 
                    : "You haven't added email yet";
                UIUtils.setTextViewText(emailText, emailDisplay);
                UIUtils.showView(emailText);
            } else {
                android.util.Log.w("BaseActivity", "Email text view not found");
            }
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error setting up drawer header: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Setup drawer buttons
     */
    private void setupDrawerButtons(View drawerContent) {
        try {
            // Setup logout button
            MaterialButton logoutButton = drawerContent.findViewById(R.id.logout_button);
            if (logoutButton != null) {
                logoutButton.setOnClickListener(v -> handleLogout());
            } else {
                android.util.Log.w("BaseActivity", "Logout button not found");
            }
            
            // Setup change email button
            MaterialButton changeEmailButton = drawerContent.findViewById(R.id.change_email_button);
            if (changeEmailButton != null) {
                updateEmailButtonText(changeEmailButton);
                changeEmailButton.setOnClickListener(v -> showAddEmailDialog());
            } else {
                android.util.Log.w("BaseActivity", "Change email button not found");
            }
            
            // Setup reset password button
            MaterialButton resetPasswordButton = drawerContent.findViewById(R.id.reset_password_button);
            if (resetPasswordButton != null) {
                resetPasswordButton.setOnClickListener(v -> showPasswordResetDialog());
            } else {
                android.util.Log.w("BaseActivity", "Reset password button not found");
            }
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error setting up drawer buttons: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Update email button text based on whether user has email
     */
    private void updateEmailButtonText(MaterialButton changeEmailButton) {
        String userEmail = sessionManager.getUserEmail();
        String buttonText = userEmail != null && !userEmail.isEmpty() 
            ? "Change Email" 
            : "Add Email";
        UIUtils.setButtonText(changeEmailButton, buttonText);
    }

    /**
     * Handle logout process
     */
    private void handleLogout() {
        try {
            UIUtils.showConfirmationDialog(
                this,
                "Logout",
                "Are you sure you want to logout?",
                () -> {
                    try {
                        sessionManager.logout();
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } catch (Exception e) {
                        android.util.Log.e("BaseActivity", "Error during logout: " + e.getMessage());
                        e.printStackTrace();
                        Toast.makeText(this, "Error during logout", Toast.LENGTH_SHORT).show();
                    }
                }
            );
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error showing logout dialog: " + e.getMessage());
            e.printStackTrace();
            // Fallback logout
            sessionManager.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            try {
                if (drawerLayout != null) {
                    // Open drawer from the right side since that's where it's positioned
                    android.util.Log.d("BaseActivity", "Opening drawer from right side");
                    drawerLayout.openDrawer(GravityCompat.END);
                } else {
                    android.util.Log.e("BaseActivity", "DrawerLayout is null");
                    Toast.makeText(this, "Navigation drawer not available", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                android.util.Log.e("BaseActivity", "Error opening drawer: " + e.getMessage());
                e.printStackTrace();
                Toast.makeText(this, "Error opening navigation menu", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Setup bottom navigation
     */
    private void setupBottomNavigation() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                
                if (itemId == R.id.nav_overview) {
                    if (!(this instanceof OverviewActivity)) {
                        startActivity(new Intent(this, OverviewActivity.class));
                    }
                    return true;
                } else if (itemId == R.id.nav_expenses) {
                    if (!(this instanceof ExpenseActivity)) {
                        startActivity(new Intent(this, ExpenseActivity.class));
                    }
                    return true;
                } else if (itemId == R.id.nav_budget) {
                    if (!(this instanceof BudgetActivity)) {
                        startActivity(new Intent(this, BudgetActivity.class));
                    }
                    return true;
                }
                
                return false;
            });
            
            setSelectedNavigationItem();
        }
    }

    /**
     * Set the selected navigation item based on current activity
     */
    private void setSelectedNavigationItem() {
        if (bottomNavigationView != null) {
            if (this instanceof OverviewActivity) {
                bottomNavigationView.setSelectedItemId(R.id.nav_overview);
            } else if (this instanceof ExpenseActivity) {
                bottomNavigationView.setSelectedItemId(R.id.nav_expenses);
            } else if (this instanceof BudgetActivity) {
                bottomNavigationView.setSelectedItemId(R.id.nav_budget);
            }
        }
    }

    /**
     * Show dialog to add/change email
     */
    private void showAddEmailDialog() {
        try {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_email_input, null);
            EditText emailInput = dialogView.findViewById(R.id.email_input);
            MaterialButton btnSave = dialogView.findViewById(R.id.btn_save);
            MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);
            
            // Validate that all views were found
            if (emailInput == null || btnSave == null || btnCancel == null) {
                UIUtils.showErrorToast(this, "Error creating email dialog");
                return;
            }
            
            // Pre-fill with current email if exists
            String currentEmail = sessionManager.getUserEmail();
            if (currentEmail != null && !currentEmail.isEmpty()) {
                emailInput.setText(currentEmail);
            }
            
            AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();
            
            btnCancel.setOnClickListener(v -> dialog.dismiss());
            
            btnSave.setOnClickListener(v -> {
                try {
                    String email = emailInput.getText().toString().trim();
                    
                    // Validate email
                    if (!ValidationUtils.isValidEmail(email)) {
                        UIUtils.showErrorToast(this, AppConstants.ERROR_INVALID_EMAIL);
                        return;
                    }
                    
                    // Save email
                    boolean hasEmail = currentEmail != null && !currentEmail.isEmpty();
                    saveEmailToFirebase(email, hasEmail, dialog);
                } catch (Exception e) {
                    android.util.Log.e("BaseActivity", "Error in email save click: " + e.getMessage());
                    UIUtils.showErrorToast(this, "Error processing email");
                }
            });
            
            dialog.show();
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error showing email dialog: " + e.getMessage());
            e.printStackTrace();
            UIUtils.showErrorToast(this, "Error creating email dialog");
        }
    }

    /**
     * Save email to Firebase
     */
    private void saveEmailToFirebase(String email, boolean hasEmail, AlertDialog dialog) {
        try {
            String accountId = sessionManager.getAccountId();
            if (accountId == null) {
                UIUtils.showErrorToast(this, "Account not found");
                return;
            }
            
            accountRepository.updateEmail(accountId, email)
                .addOnSuccessListener(aVoid -> {
                    try {
                        sessionManager.saveUserEmail(email);
                        refreshDrawerHeader();
                        UIUtils.showSuccessToast(BaseActivity.this, 
                            hasEmail ? "Email updated successfully" : "Email added successfully");
                        dialog.dismiss();
                    } catch (Exception e) {
                        android.util.Log.e("BaseActivity", "Error after email update success: " + e.getMessage());
                        UIUtils.showErrorToast(BaseActivity.this, "Error saving email locally");
                    }
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("BaseActivity", "Error updating email in Firebase: " + e.getMessage());
                    UIUtils.showErrorToast(BaseActivity.this, "Failed to save email: " + e.getMessage());
                });
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error in saveEmailToFirebase: " + e.getMessage());
            e.printStackTrace();
            UIUtils.showErrorToast(BaseActivity.this, "Error saving email");
        }
    }

    /**
     * Refresh drawer header with updated user info
     */
    private void refreshDrawerHeader() {
        View drawerContent = findViewById(R.id.right_drawer);
        if (drawerContent != null) {
            setupDrawerHeader(drawerContent);
            
            MaterialButton changeEmailButton = drawerContent.findViewById(R.id.change_email_button);
            if (changeEmailButton != null) {
                updateEmailButtonText(changeEmailButton);
            }
        }
    }

    /**
     * Load email from Firebase and setup drawer
     */
    private void loadEmailFromFirebaseAndSetupDrawer() {
        String accountId = sessionManager.getAccountId();
        if (accountId == null) {
            setupDrawer();
            return;
        }
        
        accountRepository.getAccountById(accountId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        try {
                            com.budgetwise.campusexpensemanager.firebase.models.FirebaseAccount account = 
                                snapshot.getValue(com.budgetwise.campusexpensemanager.firebase.models.FirebaseAccount.class);
                            if (account != null && account.getEmail() != null && !account.getEmail().isEmpty()) {
                                sessionManager.saveUserEmail(account.getEmail());
                            }
                            break;
                        } catch (Exception e) {
                            continue;
                        }
                    }
                }
                setupDrawer();
            }
            
            @Override
            public void onCancelled(DatabaseError databaseError) {
                setupDrawer();
            }
        });
    }

    /**
     * Load email from Firebase
     */
    private void loadEmailFromFirebase() {
        String accountId = sessionManager.getAccountId();
        if (accountId == null) return;
        
        accountRepository.getAccountById(accountId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        try {
                            com.budgetwise.campusexpensemanager.firebase.models.FirebaseAccount account = 
                                snapshot.getValue(com.budgetwise.campusexpensemanager.firebase.models.FirebaseAccount.class);
                            if (account != null && account.getEmail() != null && !account.getEmail().isEmpty()) {
                                sessionManager.saveUserEmail(account.getEmail());
                                refreshDrawerHeader();
                            }
                        } catch (Exception e) {
                            // Handle error silently
                        }
                    }
                }
            }
            
            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle error silently
            }
        });
    }

    // Password reset functionality
    private String generatedResetCode = null;

    /**
     * Show password reset dialog
     */
    private void showPasswordResetDialog() {
        try {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_password_reset_simple, null);
            
            EditText currentPasswordInput = dialogView.findViewById(R.id.current_password_input);
            EditText newPasswordInput = dialogView.findViewById(R.id.new_password_input);
            EditText confirmPasswordInput = dialogView.findViewById(R.id.confirm_password_input);
            MaterialButton btnSave = dialogView.findViewById(R.id.btn_save);
            MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);
            
            // Validate that all views were found
            if (currentPasswordInput == null || newPasswordInput == null || 
                confirmPasswordInput == null || btnSave == null || btnCancel == null) {
                UIUtils.showErrorToast(this, "Error creating password dialog");
                return;
            }
            
            AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();
            
            btnCancel.setOnClickListener(v -> dialog.dismiss());
            
            btnSave.setOnClickListener(v -> {
                String currentPassword = currentPasswordInput.getText().toString();
                String newPassword = newPasswordInput.getText().toString();
                String confirmPassword = confirmPasswordInput.getText().toString();
                
                updatePasswordSimple(currentPassword, newPassword, confirmPassword, dialog, btnSave);
            });
            
            dialog.show();
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error showing password reset dialog: " + e.getMessage());
            e.printStackTrace();
            UIUtils.showErrorToast(this, "Error creating password dialog");
        }
    }

    /**
     * Update password with simple validation
     */
    private void updatePasswordSimple(String currentPassword, String newPassword, String confirmPassword,
                                    AlertDialog dialog, MaterialButton btnSave) {
        try {
            // Validate inputs
            if (TextUtils.isEmpty(currentPassword)) {
                UIUtils.showErrorToast(this, "Please enter current password");
                return;
            }
            
            if (!ValidationUtils.isValidPassword(newPassword)) {
                UIUtils.showErrorToast(this, AppConstants.ERROR_INVALID_PASSWORD);
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                UIUtils.showErrorToast(this, "Passwords do not match");
                return;
            }
            
            // Disable button during update
            UIUtils.setButtonEnabled(btnSave, false);
            UIUtils.setButtonText(btnSave, "Updating...");
            
            // Verify current password first, then update
            verifyCurrentPasswordAndUpdate(currentPassword, newPassword, dialog, btnSave);
            
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error in updatePasswordSimple: " + e.getMessage());
            e.printStackTrace();
            UIUtils.setButtonEnabled(btnSave, true);
            UIUtils.setButtonText(btnSave, "Update Password");
            UIUtils.showErrorToast(this, "Error updating password");
        }
    }

    /**
     * Verify current password and then update to new password
     */
    private void verifyCurrentPasswordAndUpdate(String currentPassword, String newPassword, 
                                              AlertDialog dialog, MaterialButton btnSave) {
        String accountId = sessionManager.getAccountId();
        if (accountId == null) {
            UIUtils.showErrorToast(this, "Account not found");
            UIUtils.setButtonEnabled(btnSave, true);
            UIUtils.setButtonText(btnSave, "Update Password");
            return;
        }
        
        // Use the correct Firebase URL from LoginActivity
        com.google.firebase.database.FirebaseDatabase database = 
            com.google.firebase.database.FirebaseDatabase.getInstance("https://campus-expense-manager-c16e3-default-rtdb.asia-southeast1.firebasedatabase.app");
        
        // First, verify the current password
        database.getReference("accounts").child(accountId).child("password").get()
            .addOnSuccessListener(dataSnapshot -> {
                if (dataSnapshot.exists()) {
                    String storedPassword = dataSnapshot.getValue(String.class);
                    if (storedPassword != null && PasswordHasher.verifyPassword(currentPassword, storedPassword)) {
                        // Current password is correct, proceed with update
                        performPasswordUpdate(newPassword, dialog, btnSave);
                    } else {
                        // Current password is incorrect
                        UIUtils.showErrorToast(BaseActivity.this, "Current password is incorrect");
                        UIUtils.setButtonEnabled(btnSave, true);
                        UIUtils.setButtonText(btnSave, "Update Password");
                    }
                } else {
                    UIUtils.showErrorToast(BaseActivity.this, "Account not found");
                    UIUtils.setButtonEnabled(btnSave, true);
                    UIUtils.setButtonText(btnSave, "Update Password");
                }
            })
            .addOnFailureListener(e -> {
                android.util.Log.e("BaseActivity", "Error verifying current password: " + e.getMessage());
                UIUtils.showErrorToast(BaseActivity.this, "Error verifying current password");
                UIUtils.setButtonEnabled(btnSave, true);
                UIUtils.setButtonText(btnSave, "Update Password");
            });
    }

    /**
     * Perform the actual password update
     */
    private void performPasswordUpdate(String newPassword, AlertDialog dialog, MaterialButton btnSave) {
        try {
            String accountId = sessionManager.getAccountId();
            if (accountId == null) {
                UIUtils.showErrorToast(this, "Account not found");
                UIUtils.setButtonEnabled(btnSave, true);
                UIUtils.setButtonText(btnSave, "Update Password");
                return;
            }
            
            // Hash the new password
            String hashedPassword = PasswordHasher.hashPassword(newPassword);
            
            // Update password in Firebase using the correct URL
            com.google.firebase.database.FirebaseDatabase database = 
                com.google.firebase.database.FirebaseDatabase.getInstance("https://campus-expense-manager-c16e3-default-rtdb.asia-southeast1.firebasedatabase.app");
            
            database.getReference("accounts").child(accountId).child("password").setValue(hashedPassword)
                .addOnSuccessListener(aVoid -> {
                    UIUtils.showSuccessToast(BaseActivity.this, "Password updated successfully");
                    dialog.dismiss();
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("BaseActivity", "Error updating password: " + e.getMessage());
                    UIUtils.showErrorToast(BaseActivity.this, "Failed to update password: " + e.getMessage());
                    UIUtils.setButtonEnabled(btnSave, true);
                    UIUtils.setButtonText(btnSave, "Update Password");
                });
        } catch (Exception e) {
            android.util.Log.e("BaseActivity", "Error in performPasswordUpdate: " + e.getMessage());
            e.printStackTrace();
            UIUtils.showErrorToast(BaseActivity.this, "Error updating password");
            UIUtils.setButtonEnabled(btnSave, true);
            UIUtils.setButtonText(btnSave, "Update Password");
        }
    }
} 