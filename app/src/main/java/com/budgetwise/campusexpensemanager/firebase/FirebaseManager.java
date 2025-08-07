package com.budgetwise.campusexpensemanager.firebase;

import com.budgetwise.campusexpensemanager.firebase.repository.AccountRepository;
import com.budgetwise.campusexpensemanager.firebase.BudgetRepository;
import com.budgetwise.campusexpensemanager.firebase.ExpenseRepository;

/**
 * FirebaseManager - Singleton class quản lý tất cả các repository Firebase
 * Chức năng chính:
 * - Cung cấp điểm truy cập duy nhất đến các repository
 * - Quản lý lifecycle của các repository
 * - Đảm bảo chỉ có một instance của mỗi repository
 */
public class FirebaseManager {
    // Instance duy nhất của FirebaseManager (Singleton pattern)
    private static FirebaseManager instance;
    // Repository quản lý tài khoản
    private final AccountRepository accountRepository;
    // Repository quản lý chi tiêu
    private final ExpenseRepository expenseRepository;
    // Repository quản lý ngân sách
    private final BudgetRepository budgetRepository;
    
    /**
     * Constructor private để đảm bảo Singleton pattern
     * Khởi tạo tất cả các repository cần thiết
     */
    private FirebaseManager() {
        // Khởi tạo các Firebase repositories
        accountRepository = new AccountRepository();
        expenseRepository = new ExpenseRepository();
        budgetRepository = new BudgetRepository();
    }
    

    /**
     * Lấy instance duy nhất của FirebaseManager
     * Sử dụng synchronized để đảm bảo thread-safe
     * @return Instance của FirebaseManager
     */
    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }
    
    /**
     * Lấy repository quản lý tài khoản
     * @return AccountRepository
     */
    public AccountRepository getAccountRepository() {
        return accountRepository;
    }
    
    /**
     * Lấy repository quản lý chi tiêu
     * @return ExpenseRepository
     */
    public ExpenseRepository getExpenseRepository() {
        return expenseRepository;
    }
    
    /**
     * Lấy repository quản lý ngân sách
     * @return BudgetRepository
     */
    public BudgetRepository getBudgetRepository() {
        return budgetRepository;
    }
    

} 