package com.budgetwise.campusexpensemanager.firebase.repository;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.budgetwise.campusexpensemanager.firebase.models.FirebaseBudget;

/**
 * BudgetRepository - Repository quản lý tương tác với Firebase Database cho ngân sách
 * Chức năng chính:
 * - Thêm, sửa, xóa ngân sách trong Firebase
 * - Tìm kiếm ngân sách theo tài khoản, tháng/năm, danh mục
 * - Quản lý giới hạn chi tiêu cho từng danh mục
 */
public class BudgetRepository extends FirebaseRepository {
    // Tên collection chứa dữ liệu ngân sách trong Firebase
    private static final String COLLECTION_NAME = "budgets";
    
    /**
     * Thêm ngân sách mới vào Firebase Database
     * @param budget Ngân sách cần thêm
     * @return Task<Void> kết quả thêm ngân sách
     */
    public Task<Void> insert(FirebaseBudget budget) {
        android.util.Log.d("BudgetRepository", "insert() called for budget: " + budget.getCategory() + " - " + budget.getLimit());
        DatabaseReference newBudgetRef = getReference(COLLECTION_NAME).push();
        budget.setId(newBudgetRef.getKey());
        android.util.Log.d("BudgetRepository", "Generated ID: " + budget.getId());
        android.util.Log.d("BudgetRepository", "About to call setValue() with budget: " + budget.getAccountId() + ", " + budget.getCategory() + ", " + budget.getLimit());
        
        Task<Void> task = newBudgetRef.setValue(budget);
        android.util.Log.d("BudgetRepository", "setValue() task returned: " + task);
        return task;
    }
    
    /**
     * Tìm tất cả ngân sách của một tài khoản
     * @param accountId ID tài khoản
     * @return Query để thực hiện tìm kiếm
     */
    public Query getBudgetsByAccount(String accountId) {
        return getQuery(COLLECTION_NAME)
                .orderByChild("accountId")
                .equalTo(accountId);
    }
    
    /**
     * Tìm ngân sách theo tài khoản và tháng/năm
     * @param accountId ID tài khoản
     * @param month Tháng (1-12)
     * @param year Năm
     * @return Query để thực hiện tìm kiếm
     */
    public Query getBudgetByAccountAndMonth(String accountId, int month, int year) {
        return getQuery(COLLECTION_NAME)
                .orderByChild("accountId")
                .equalTo(accountId);
    }
    
    /**
     * Tìm ngân sách theo tài khoản và danh mục
     * @param accountId ID tài khoản
     * @param category Danh mục chi tiêu
     * @return Query để thực hiện tìm kiếm
     */
    public Query getBudgetByAccountAndCategory(String accountId, String category) {
        return getQuery(COLLECTION_NAME)
                .orderByChild("accountId")
                .equalTo(accountId);
    }
    
    /**
     * Xóa ngân sách khỏi Firebase Database
     * @param budget Ngân sách cần xóa
     * @return Task<Void> kết quả xóa ngân sách
     */
    public Task<Void> delete(FirebaseBudget budget) {
        return getChildReference(COLLECTION_NAME, budget.getId()).removeValue();
    }
    
    /**
     * Cập nhật thông tin ngân sách trong Firebase Database
     * @param budget Ngân sách cần cập nhật
     * @return Task<Void> kết quả cập nhật ngân sách
     */
    public Task<Void> update(FirebaseBudget budget) {
        return getChildReference(COLLECTION_NAME, budget.getId()).setValue(budget);
    }
    
    /**
     * Lấy DatabaseReference cho ngân sách theo ID
     * @param budgetId ID ngân sách
     * @return DatabaseReference cho ngân sách
     */
    public com.google.firebase.database.DatabaseReference getBudgetById(String budgetId) {
        return getChildReference(COLLECTION_NAME, budgetId);
    }
} 