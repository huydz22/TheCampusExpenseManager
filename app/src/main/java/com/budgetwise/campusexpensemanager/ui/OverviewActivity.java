package com.budgetwise.campusexpensemanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.firebase.BudgetRepository;
import com.budgetwise.campusexpensemanager.firebase.FirebaseManager;
import com.budgetwise.campusexpensemanager.firebase.ExpenseRepository;
import com.budgetwise.campusexpensemanager.models.Budget;
import com.budgetwise.campusexpensemanager.utils.SessionManager;
import com.budgetwise.campusexpensemanager.utils.AppConstants;
import com.budgetwise.campusexpensemanager.utils.UIUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.view.LayoutInflater;
import android.widget.Spinner;
import android.app.AlertDialog;
import android.widget.ArrayAdapter;
import com.google.android.material.button.MaterialButton;
import com.budgetwise.campusexpensemanager.models.Expense;

/**
 * OverviewActivity - Màn hình tổng quan chính của ứng dụng
 * Chức năng:
 * - Hiển thị tổng kết chi tiêu theo tháng
 * - Hiển thị hiệu suất ngân sách
 * - Cho phép chọn tháng/năm để xem dữ liệu
 * - Load dữ liệu real-time từ Firebase
 */
public class OverviewActivity extends BaseActivity {

    // ===== UI ELEMENTS =====
    // TextView hiển thị tổng chi tiêu
    private TextView totalSpentText;
    // TextView hiển thị tổng ngân sách
    private TextView totalBudgetText;
    // TextView hiển thị ngân sách còn lại
    private TextView remainingBudgetText;
    // TextView hiển thị % sử dụng ngân sách
    private TextView budgetUtilizationText;
    // TextView hiển thị tóm tắt tháng
    private TextView monthlySummaryText;
    // TextView hiển thị quick actions
    private TextView quickActionsText;
    // TextView hiển thị số lượng chi tiêu
    private TextView expensesCountText;
    // TextView hiển thị số lượng ngân sách
    private TextView budgetsCountText;
    // Card hiển thị tóm tắt chi tiêu
    private CardView spendingSummaryCard;
    // Card hiển thị hiệu suất ngân sách
    private CardView budgetPerformanceCard;
    // Card hiển thị thống kê nhanh
    private CardView quickStatsCard;
    // TextView hiển thị khi không có dữ liệu
    private TextView emptyStateText;
    // Dynamic gradient background
    private DynamicGradientView dynamicGradientView;

    // ===== DATA MANAGERS =====
    // Repository quản lý ngân sách
    private BudgetRepository budgetRepository;
    // Repository quản lý chi tiêu
    private ExpenseRepository expenseRepository;
    // Manager quản lý Firebase
    private FirebaseManager firebaseManager;
    // Ngày hiện tại được chọn
    private Calendar currentDate;
    // Format cho hiển thị tháng/năm
    private SimpleDateFormat monthFormat;
    
    // ===== CURRENT DATA =====
    // Danh sách chi tiêu hiện tại cho Quick Stats
    private List<Expense> currentExpenses;
    // Danh sách ngân sách hiện tại cho Quick Stats
    private List<Budget> currentBudgets;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_overview;
    }

    @Override
    protected void setupActivity() {
        try {
            initializeData();
            initializeViews();
            setupToolbar("Expense Overview");
            setupDrawer();
            loadDataIfLoggedIn();
        } catch (Exception e) {
            android.util.Log.e("OverviewActivity", "Error in setupActivity: " + e.getMessage());
            e.printStackTrace();
            handleSetupError(e);
        }
    }

    /**
     * Khởi tạo các data managers và repositories
     * Thiết lập kết nối Firebase và khởi tạo các biến cần thiết
     */
    private void initializeData() {
        firebaseManager = FirebaseManager.getInstance();
        budgetRepository = firebaseManager.getBudgetRepository();
        expenseRepository = firebaseManager.getExpenseRepository();
        currentDate = Calendar.getInstance();
        monthFormat = AppConstants.getDateFormat(AppConstants.MONTH_YEAR_FORMAT);
        currentExpenses = new ArrayList<>();
        currentBudgets = new ArrayList<>();
    }

    /**
     * Load data if user is logged in
     */
    private void loadDataIfLoggedIn() {
        if (!sessionManager.isLoggedIn()) {
            // Không hiển thị lỗi, chỉ ẩn view
            UIUtils.hideView(emptyStateText);
            UIUtils.showErrorToast(this, "Please log in to view overview");
        } else {
            loadMonthlySummary();
        }
    }

    /**
     * Handle setup error
     */
    private void handleSetupError(Exception e) {
        UIUtils.showErrorToast(this, "Error setting up overview: " + e.getMessage());
        finish();
    }

    /**
     * Initialize all UI views
     */
    private void initializeViews() {
        initializeTextViews();
        initializeCards();
        setupMonthlyOverviewClickListener();
        
        // Initialize dynamic gradient background
        dynamicGradientView = findViewById(R.id.dynamic_gradient_background);
        if (dynamicGradientView != null) {
            dynamicGradientView.startAnimation();
        }
    }

    /**
     * Initialize text views
     */
    private void initializeTextViews() {
        totalSpentText = findViewById(R.id.total_spent_text);
        totalBudgetText = findViewById(R.id.total_budget_text);
        remainingBudgetText = findViewById(R.id.remaining_budget_text);
        budgetUtilizationText = findViewById(R.id.budget_utilization_text);
        monthlySummaryText = findViewById(R.id.monthly_summary_text);
        quickActionsText = findViewById(R.id.quick_actions_text);
        expensesCountText = findViewById(R.id.expenses_count_text);
        budgetsCountText = findViewById(R.id.budgets_count_text);
        emptyStateText = findViewById(R.id.empty_state_text);
    }

    /**
     * Initialize card views
     */
    private void initializeCards() {
        spendingSummaryCard = findViewById(R.id.spending_summary_card);
        budgetPerformanceCard = findViewById(R.id.budget_performance_card);
        quickStatsCard = findViewById(R.id.quick_stats_card);
    }

    /**
     * Setup click listener for monthly overview card
     */
    private void setupMonthlyOverviewClickListener() {
        CardView monthlyOverviewCard = findViewById(R.id.monthly_overview_card);
        if (monthlyOverviewCard != null) {
            monthlyOverviewCard.setOnClickListener(v -> showMonthYearPicker());
        }
    }

    /**
     * Load monthly summary data
     */
    private void loadMonthlySummary() {
        try {
            String accountId = sessionManager.getAccountId();
            if (accountId == null) {
                // Không hiển thị lỗi trên UI, chỉ ẩn view
                UIUtils.hideView(emptyStateText);
                UIUtils.showErrorToast(this, "Please log in to view overview");
                return;
            }

            showLoadingState();
            loadExpensesForSelectedMonth();
            
        } catch (Exception e) {
            handleLoadError(e);
        }
    }

    /**
     * Handle load error
     */
    private void handleLoadError(Exception e) {
        // Không hiển thị lỗi trên UI, chỉ log và toast
        UIUtils.hideView(emptyStateText);
        UIUtils.showErrorToast(this, "Error loading overview: " + e.getMessage());
    }

    /**
     * Show basic overview with default values
     */
    private void showBasicOverview() {
        resetAllTextViews();
        updateMonthlySummaryText();
        hideUnnecessaryViews();
        resetCurrentData();
    }

    /**
     * Reset all text views to default values
     */
    private void resetAllTextViews() {
        UIUtils.setTextViewText(totalSpentText, AppConstants.DEFAULT_CURRENCY);
        UIUtils.setTextViewText(totalBudgetText, AppConstants.DEFAULT_CURRENCY);
        UIUtils.setTextViewText(remainingBudgetText, AppConstants.DEFAULT_CURRENCY);
        UIUtils.setTextViewText(budgetUtilizationText, AppConstants.DEFAULT_PERCENTAGE);
        UIUtils.setTextViewText(expensesCountText, "0");
        UIUtils.setTextViewText(budgetsCountText, "0");
    }

    /**
     * Update monthly summary text
     */
    private void updateMonthlySummaryText() {
        if (monthlySummaryText != null) {
            String monthYear = monthFormat.format(currentDate.getTime());
            monthlySummaryText.setText(String.format("Welcome to %s!", monthYear));
        }
        
        loadExpensesForSelectedMonth();
    }

    /**
     * Hide unnecessary views
     */
    private void hideUnnecessaryViews() {
        UIUtils.hideView(quickActionsText);
        UIUtils.hideView(emptyStateText);
    }

    /**
     * Reset current data lists
     */
    private void resetCurrentData() {
        currentExpenses = new ArrayList<>();
        currentBudgets = new ArrayList<>();
    }

    /**
     * Show loading state
     */
    private void showLoadingState() {
        // Don't show loading text - just hide the empty state
        UIUtils.hideView(emptyStateText);
    }

    /**
     * Show error state
     */
    private void showErrorState() {
        // Không hiển thị gì cả - để trống
        UIUtils.hideView(emptyStateText);
    }

    /**
     * Show month year picker dialog
     */
    private void showMonthYearPicker() {
        AlertDialog dialog = createMonthYearPickerDialog();
        dialog.show();
    }

    /**
     * Create month year picker dialog
     */
    private AlertDialog createMonthYearPickerDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_month_year_picker, null);
        
        Spinner monthSpinner = dialogView.findViewById(R.id.month_spinner);
        Spinner yearSpinner = dialogView.findViewById(R.id.year_spinner);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);
        MaterialButton btnOK = dialogView.findViewById(R.id.btn_ok);
        
        setupMonthSpinner(monthSpinner);
        setupYearSpinner(yearSpinner);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create();
        
        setupDialogButtons(btnCancel, btnOK, dialog, monthSpinner, yearSpinner);
        
        return dialog;
    }

    /**
     * Setup month spinner
     */
    private void setupMonthSpinner(Spinner monthSpinner) {
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, AppConstants.MONTH_NAMES);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(monthAdapter);
        monthSpinner.setSelection(currentDate.get(Calendar.MONTH));
    }

    /**
     * Setup year spinner
     */
    private void setupYearSpinner(Spinner yearSpinner) {
        List<String> years = generateYearList();
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearSpinner.setAdapter(yearAdapter);
        yearSpinner.setSelection(years.indexOf(String.valueOf(currentDate.get(Calendar.YEAR))));
    }

    /**
     * Generate list of years for spinner
     */
    private List<String> generateYearList() {
        List<String> years = new ArrayList<>();
        int currentYear = currentDate.get(Calendar.YEAR);
        for (int i = currentYear - 2; i <= currentYear + 1; i++) {
            years.add(String.valueOf(i));
        }
        return years;
    }

    /**
     * Setup dialog buttons
     */
    private void setupDialogButtons(MaterialButton btnCancel, MaterialButton btnOK, 
                                  AlertDialog dialog, Spinner monthSpinner, Spinner yearSpinner) {
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        btnOK.setOnClickListener(v -> {
            int selectedMonth = monthSpinner.getSelectedItemPosition();
            int selectedYear = Integer.parseInt(yearSpinner.getSelectedItem().toString());
            
            updateCurrentDate(selectedMonth, selectedYear);
            updateMonthlySummaryText();
            dialog.dismiss();
        });
    }

    /**
     * Update current date
     */
    private void updateCurrentDate(int selectedMonth, int selectedYear) {
        currentDate.set(Calendar.MONTH, selectedMonth);
        currentDate.set(Calendar.YEAR, selectedYear);
    }


    
    // Step 1: Load expenses for selected month/year
    private void loadExpensesForSelectedMonth() {
        try {
            String accountId = sessionManager.getAccountId();
            if (accountId == null) {
                showBasicOverview();
                return;
            }
            
            UIUtils.setTextViewText(totalSpentText, AppConstants.LOADING_TEXT);
            
            expenseRepository.getExpensesByUser(accountId, new ExpenseRepository.ExpenseCallback() {
                @Override
                public void onSuccess(List<Expense> expenses) {
                    processExpensesData(expenses);
                }
                
                @Override
                public void onError(Exception e) {
                    handleExpensesError(e);
                }
            });
            
        } catch (Exception e) {
            handleExpensesError(e);
        }
    }

    private void processExpensesData(List<Expense> expenses) {
        List<Expense> filteredExpenses = filterExpensesByMonth(expenses);
        double totalSpent = calculateTotalSpent(filteredExpenses);
        
        runOnUiThread(() -> {
            UIUtils.setTextViewText(totalSpentText, String.format(AppConstants.CURRENCY_FORMAT, totalSpent));
            logExpensesData(expenses, filteredExpenses, totalSpent);
            updateCurrentExpensesAndStats(filteredExpenses);
            loadBudgetsForSelectedMonth();
        });
    }

    private void handleExpensesError(Exception e) {
        runOnUiThread(() -> {
            UIUtils.setTextViewText(totalSpentText, AppConstants.DEFAULT_CURRENCY);
            Toast.makeText(OverviewActivity.this, "Error loading expenses", Toast.LENGTH_SHORT).show();
            loadBudgetsForSelectedMonth();
        });
    }

    private void logExpensesData(List<Expense> expenses, List<Expense> filteredExpenses, double totalSpent) {
        System.out.println("Expenses Loaded:");
        System.out.println("  - Total Expenses: " + expenses.size());
        System.out.println("  - Filtered Expenses: " + filteredExpenses.size());
        System.out.println("  - Total Spent: " + totalSpent);
    }

    private void updateCurrentExpensesAndStats(List<Expense> filteredExpenses) {
        currentExpenses = filteredExpenses;
        updateQuickStats(currentExpenses, currentBudgets != null ? currentBudgets : new ArrayList<>());
    }
    
    // Filter expenses by selected month/year
    private List<Expense> filterExpensesByMonth(List<Expense> expenses) {
        List<Expense> filteredExpenses = new ArrayList<>();
        int selectedMonth = getSelectedMonth();
        int selectedYear = getSelectedYear();
        
        logFilteringInfo(expenses.size(), selectedMonth, selectedYear);
        
        for (Expense expense : expenses) {
            if (isExpenseInSelectedMonth(expense, selectedMonth, selectedYear)) {
                filteredExpenses.add(expense);
                logAddedExpense(expense);
            }
        }
        
        System.out.println("Filtered expenses count: " + filteredExpenses.size());
        return filteredExpenses;
    }

    private int getSelectedMonth() {
        return currentDate.get(Calendar.MONTH) + 1; // Calendar.MONTH is 0-based
    }

    private int getSelectedYear() {
        return currentDate.get(Calendar.YEAR);
    }

    private void logFilteringInfo(int totalExpenses, int selectedMonth, int selectedYear) {
        System.out.println("Filtering expenses for month: " + selectedMonth + ", year: " + selectedYear);
        System.out.println("Total expenses to filter: " + totalExpenses);
    }

    private boolean isExpenseInSelectedMonth(Expense expense, int selectedMonth, int selectedYear) {
        try {
            Date expenseDate = expense.getDate();
            if (expenseDate != null) {
                Calendar expenseCalendar = Calendar.getInstance();
                expenseCalendar.setTime(expenseDate);
                
                int expenseMonth = expenseCalendar.get(Calendar.MONTH) + 1;
                int expenseYear = expenseCalendar.get(Calendar.YEAR);
                
                return expenseMonth == selectedMonth && expenseYear == selectedYear;
            }
        } catch (Exception e) {
            System.out.println("Skipped expense due to invalid date: " + e.getMessage());
        }
        return false;
    }

    private void logAddedExpense(Expense expense) {
        System.out.println("Added expense: " + expense.getDescription() + " - " + expense.getAmount());
    }
    
    // Calculate total spent from expenses
    private double calculateTotalSpent(List<Expense> expenses) {
        return expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }
    
    // Step 2: Load budgets for selected month/year
    private void loadBudgetsForSelectedMonth() {
        try {
            String accountId = sessionManager.getAccountId();
            if (accountId == null) {
                showBasicOverview();
                return;
            }
            
            UIUtils.setTextViewText(totalBudgetText, AppConstants.LOADING_TEXT);
            
            budgetRepository.getBudgetsByUser(accountId, new BudgetRepository.BudgetCallback() {
                @Override
                public void onSuccess(List<Budget> budgets) {
                    processBudgetsData(budgets);
                }
                
                @Override
                public void onError(Exception e) {
                    handleBudgetsError(e);
                }
            });
            
        } catch (Exception e) {
            handleBudgetsError(e);
        }
    }

    private void processBudgetsData(List<Budget> budgets) {
        List<Budget> filteredBudgets = filterBudgetsByMonth(budgets);
        double totalBudget = calculateTotalBudget(filteredBudgets);
        
        runOnUiThread(() -> {
            UIUtils.setTextViewText(totalBudgetText, String.format(AppConstants.CURRENCY_FORMAT, totalBudget));
            logBudgetsData(budgets, filteredBudgets, totalBudget);
            updateCurrentBudgetsAndStats(filteredBudgets);
            updateBudgetPerformance();
        });
    }

    private void handleBudgetsError(Exception e) {
        runOnUiThread(() -> {
            UIUtils.setTextViewText(totalBudgetText, AppConstants.DEFAULT_CURRENCY);
            Toast.makeText(OverviewActivity.this, "Error loading budgets", Toast.LENGTH_SHORT).show();
            updateBudgetPerformance();
        });
    }

    private void logBudgetsData(List<Budget> budgets, List<Budget> filteredBudgets, double totalBudget) {
        System.out.println("Budgets Loaded:");
        System.out.println("  - Total Budgets: " + budgets.size());
        System.out.println("  - Filtered Budgets: " + filteredBudgets.size());
        System.out.println("  - Total Budget: " + totalBudget);
    }

    private void updateCurrentBudgetsAndStats(List<Budget> filteredBudgets) {
        currentBudgets = filteredBudgets;
        updateQuickStats(currentExpenses != null ? currentExpenses : new ArrayList<>(), currentBudgets);
    }
    
    // Filter budgets by selected month/year
    private List<Budget> filterBudgetsByMonth(List<Budget> budgets) {
        List<Budget> filteredBudgets = new ArrayList<>();
        int selectedMonth = getSelectedMonth();
        int selectedYear = getSelectedYear();
        
        for (Budget budget : budgets) {
            if (isBudgetInSelectedMonth(budget, selectedMonth, selectedYear)) {
                filteredBudgets.add(budget);
            }
        }
        
        return filteredBudgets;
    }

    private boolean isBudgetInSelectedMonth(Budget budget, int selectedMonth, int selectedYear) {
        try {
            return budget.month == selectedMonth && budget.year == selectedYear;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Calculate total budget from budgets
    private double calculateTotalBudget(List<Budget> budgets) {
        return budgets.stream()
                .mapToDouble(budget -> budget.limit)
                .sum();
    }
    
    // Update budget performance (remaining budget and utilization)
    private void updateBudgetPerformance() {
        try {
            BudgetPerformanceData data = getBudgetPerformanceData();
            BudgetPerformanceResult result = calculateBudgetPerformance(data);
            updateBudgetPerformanceUI(result);
            showBudgetWarningIfNeeded(data);
            
        } catch (Exception e) {
            handleBudgetPerformanceError(e);
        }
    }

    private BudgetPerformanceData getBudgetPerformanceData() {
        String spentText = totalSpentText != null ? totalSpentText.getText().toString() : AppConstants.DEFAULT_CURRENCY;
        String budgetText = totalBudgetText != null ? totalBudgetText.getText().toString() : AppConstants.DEFAULT_CURRENCY;
        
        double totalSpent = parseCurrencyValue(spentText);
        double totalBudget = parseCurrencyValue(budgetText);
        
        logBudgetPerformanceDebug(spentText, budgetText, totalSpent, totalBudget);
        
        return new BudgetPerformanceData(totalSpent, totalBudget);
    }

    private void logBudgetPerformanceDebug(String spentText, String budgetText, double totalSpent, double totalBudget) {
        System.out.println("Budget Performance Debug:");
        System.out.println("  - Spent Text: " + spentText);
        System.out.println("  - Budget Text: " + budgetText);
        System.out.println("  - Total Spent: " + totalSpent);
        System.out.println("  - Total Budget: " + totalBudget);
    }

    private BudgetPerformanceResult calculateBudgetPerformance(BudgetPerformanceData data) {
        double remaining = data.totalBudget - data.totalSpent;
        double utilization = data.totalBudget > 0 ? (data.totalSpent / data.totalBudget) * 100 : 0;
        
        // Handle extreme cases
        if (data.totalBudget > 0 && data.totalSpent > data.totalBudget * AppConstants.EXTREME_OVERSPENDING_MULTIPLIER) {
            utilization = AppConstants.MAX_UTILIZATION_PERCENTAGE;
            System.out.println("  - Utilization capped at 1000% due to extreme overspending");
        }
        
        System.out.println("  - Remaining: " + remaining);
        System.out.println("  - Utilization: " + utilization + "%");
        
        return new BudgetPerformanceResult(remaining, utilization);
    }

    private void updateBudgetPerformanceUI(BudgetPerformanceResult result) {
        UIUtils.setTextViewText(remainingBudgetText, String.format(AppConstants.CURRENCY_FORMAT, result.remaining));
        UIUtils.setTextViewText(budgetUtilizationText, String.format(AppConstants.PERCENTAGE_FORMAT, result.utilization));
    }

    private void showBudgetWarningIfNeeded(BudgetPerformanceData data) {
        if (data.totalBudget > 0 && data.totalSpent > data.totalBudget * AppConstants.WARNING_THRESHOLD_MULTIPLIER) {
            Toast.makeText(this, "Warning: Spending is much higher than budget!", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleBudgetPerformanceError(Exception e) {
        UIUtils.setTextViewText(remainingBudgetText, AppConstants.DEFAULT_CURRENCY);
        UIUtils.setTextViewText(budgetUtilizationText, AppConstants.DEFAULT_PERCENTAGE);
        System.out.println("Budget Performance Error: " + e.getMessage());
    }
    
    // Parse currency value from string
    private double parseCurrencyValue(String value) {
        try {
            String cleanValue = value.replace("$", "").replace(",", "");
            
            if (cleanValue.equals(AppConstants.LOADING_TEXT)) {
                return 0.0;
            }
            
            double result = Double.parseDouble(cleanValue);
            System.out.println("Parse Currency: '" + value + "' -> " + result);
            return result;
        } catch (NumberFormatException e) {
            System.out.println("Parse Currency Error: '" + value + "' -> 0.0");
            return 0.0;
        }
    }
    
    // Update Quick Stats (expenses count and budgets count)
    private void updateQuickStats(List<Expense> expenses, List<Budget> budgets) {
        try {
            UIUtils.setTextViewText(expensesCountText, String.valueOf(expenses.size()));
            UIUtils.setTextViewText(budgetsCountText, String.valueOf(budgets.size()));
            
            logQuickStats(expenses.size(), budgets.size());
        } catch (Exception e) {
            handleQuickStatsError(e);
        }
    }

    private void logQuickStats(int expensesCount, int budgetsCount) {
        System.out.println("Quick Stats - Expenses Count: " + expensesCount);
        System.out.println("Quick Stats - Budgets Count: " + budgetsCount);
    }

    private void handleQuickStatsError(Exception e) {
        UIUtils.setTextViewText(expensesCountText, "0");
        UIUtils.setTextViewText(budgetsCountText, "0");
        System.out.println("Quick Stats - Error: " + e.getMessage());
    }

    // Data classes for better organization
    private static class BudgetPerformanceData {
        final double totalSpent;
        final double totalBudget;

        BudgetPerformanceData(double totalSpent, double totalBudget) {
            this.totalSpent = totalSpent;
            this.totalBudget = totalBudget;
        }
    }

    private static class BudgetPerformanceResult {
        final double remaining;
        final double utilization;

        BudgetPerformanceResult(double remaining, double utilization) {
            this.remaining = remaining;
            this.utilization = utilization;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isLoggedIn()) {
            loadMonthlySummary();
        }
    }
} 