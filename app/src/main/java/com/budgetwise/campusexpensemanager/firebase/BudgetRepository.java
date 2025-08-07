package com.budgetwise.campusexpensemanager.firebase;

import com.budgetwise.campusexpensemanager.models.Budget;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * BudgetRepository - Repository quản lý tương tác với Firebase Database cho ngân sách
 * Chức năng chính:
 * - Lấy danh sách ngân sách của user từ Firebase
 * - Xử lý real-time updates từ Firebase
 * - Chuyển đổi dữ liệu Firebase sang model Budget
 */
public class BudgetRepository {
    // Reference đến node "budgets" trong Firebase Database
    private final DatabaseReference budgetsRef;

    /**
     * Constructor khởi tạo kết nối đến Firebase Database
     * Sử dụng region Singapore để tối ưu tốc độ
     */
    public BudgetRepository() {
        this.budgetsRef = FirebaseDatabase.getInstance("https://campus-expense-manager-c16e3-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("budgets");
    }

    /**
     * Lấy danh sách ngân sách của user từ Firebase
     * Sử dụng ValueEventListener để nhận real-time updates
     * @param userId ID của user cần lấy ngân sách
     * @param callback Callback để trả về kết quả
     */
    public void getBudgetsByUser(String userId, BudgetCallback callback) {
        budgetsRef.orderByChild("accountId").equalTo(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<Budget> budgets = new ArrayList<>();
                        try {
                            // Duyệt qua tất cả ngân sách của user
                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                try {
                                    Budget budget = snapshot.getValue(Budget.class);
                                    if (budget != null) {
                                        // Thiết lập Firebase key làm ID
                                        budget.id = snapshot.getKey();
                                        budgets.add(budget);
                                    }
                                } catch (Exception e) {
                                    android.util.Log.e("BudgetRepository", "Error parsing budget: " + e.getMessage());
                                    // Tiếp tục với ngân sách tiếp theo
                                }
                            }
                            callback.onSuccess(budgets);
                        } catch (Exception e) {
                            android.util.Log.e("BudgetRepository", "Error in onDataChange: " + e.getMessage());
                            callback.onError(e);
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        callback.onError(databaseError.toException());
                    }
                });
    }

    /**
     * Interface định nghĩa callback cho các thao tác với ngân sách
     */
    public interface BudgetCallback {
        /**
         * Callback khi lấy dữ liệu thành công
         * @param budgets Danh sách ngân sách
         */
        void onSuccess(List<Budget> budgets);
        
        /**
         * Callback khi có lỗi xảy ra
         * @param e Exception chứa thông tin lỗi
         */
        void onError(Exception e);
    }
} 