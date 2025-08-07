package com.budgetwise.campusexpensemanager.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.firebase.models.FirebaseBudget;
import com.budgetwise.campusexpensemanager.firebase.ExpenseRepository;
import com.budgetwise.campusexpensemanager.utils.CategoryColorUtil;
import com.budgetwise.campusexpensemanager.utils.CategoryIconUtil;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Calendar;
import java.util.List;
import com.budgetwise.campusexpensemanager.models.Expense;

/**
 * BudgetAdapter - Adapter cho RecyclerView hiển thị danh sách ngân sách
 * Chức năng chính:
 * - Hiển thị thông tin ngân sách theo từng danh mục
 * - Tính toán và hiển thị số tiền đã chi tiêu
 * - Hiển thị thanh tiến độ chi tiêu
 * - Màu sắc cảnh báo khi vượt ngân sách
 */
public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    // Danh sách ngân sách cần hiển thị
    private List<FirebaseBudget> budgets;
    // Context của activity
    private Context context;
    // Repository để lấy dữ liệu chi tiêu từ Firebase
    private ExpenseRepository expenseRepository;

    /**
     * Constructor khởi tạo adapter
     * @param context Context của activity
     * @param budgets Danh sách ngân sách cần hiển thị
     */
    public BudgetAdapter(Context context, List<FirebaseBudget> budgets) {
        this.context = context;
        this.budgets = budgets;
        this.expenseRepository = new ExpenseRepository();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        FirebaseBudget budget = budgets.get(position);
        holder.bind(budget);
    }

    @Override
    public int getItemCount() {
        return budgets.size();
    }

    /**
     * Cập nhật danh sách ngân sách mới và refresh giao diện
     * @param newBudgets Danh sách ngân sách mới
     */
    public void updateBudgets(List<FirebaseBudget> newBudgets) {
        this.budgets = newBudgets;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder chứa các view hiển thị thông tin ngân sách
     * Bao gồm: tên danh mục, số tiền ngân sách, số tiền đã chi, số tiền còn lại, thanh tiến độ
     */
    class BudgetViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị tên danh mục chi tiêu
        private TextView categoryTextView;
        // TextView hiển thị số tiền ngân sách
        private TextView budgetAmountTextView;
        // TextView hiển thị số tiền đã chi tiêu
        private TextView spentAmountTextView;
        // TextView hiển thị số tiền còn lại
        private TextView remainingAmountTextView;
        // Thanh tiến độ hiển thị % chi tiêu
        private LinearProgressIndicator progressIndicator;
        // Icon của danh mục chi tiêu
        private android.widget.ImageView categoryIconView;

        /**
         * Constructor khởi tạo ViewHolder và bind các view
         * @param itemView View chứa layout của item
         */
        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            // Bind các view từ layout
            categoryTextView = itemView.findViewById(R.id.budget_category);
            budgetAmountTextView = itemView.findViewById(R.id.budget_amount);
            spentAmountTextView = itemView.findViewById(R.id.spent_amount);
            remainingAmountTextView = itemView.findViewById(R.id.remaining_amount);
            progressIndicator = itemView.findViewById(R.id.budget_progress);
            categoryIconView = itemView.findViewById(R.id.budget_category_icon);

            // Thiết lập click listener cho toàn bộ card
            // Khi click vào card sẽ mở màn hình chỉnh sửa ngân sách
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    FirebaseBudget budget = budgets.get(position);
                    Intent intent = new Intent(context, AddEditBudgetActivity.class);
                    intent.putExtra("budget_id", budget.getId());
                    context.startActivity(intent);
                }
            });
        }

        /**
         * Bind dữ liệu ngân sách vào các view
         * @param budget Đối tượng ngân sách cần hiển thị
         */
        public void bind(FirebaseBudget budget) {
            // Thiết lập tên danh mục với màu sắc và icon
            categoryTextView.setText(budget.getCategory());
            int categoryColor = CategoryColorUtil.getCategoryColor(context, budget.getCategory());
            int categoryIcon = CategoryIconUtil.getCategoryIcon(context, budget.getCategory());
            
            // Thiết lập màu nền cho container danh mục
            android.view.View categoryContainer = itemView.findViewById(R.id.budget_category_container);
            if (categoryContainer != null) {
                categoryContainer.setBackgroundColor(categoryColor);
            }
            
            // Thiết lập icon cho danh mục
            if (categoryIconView != null) {
                categoryIconView.setImageResource(categoryIcon);
            }
            
            // Thiết lập số tiền ngân sách
            budgetAmountTextView.setText(String.format("$%.2f", budget.getLimit()));
            
            // Tính toán và hiển thị số tiền đã chi tiêu
            calculateSpentAmount(budget, categoryColor);
        }

        /**
         * Tính toán số tiền đã chi tiêu cho ngân sách này
         * Lấy tất cả chi tiêu từ Firebase và lọc theo danh mục và tháng
         * @param budget Ngân sách cần tính toán
         * @param categoryColor Màu sắc danh mục để hiển thị
         */
        private void calculateSpentAmount(FirebaseBudget budget, int categoryColor) {
            expenseRepository.getExpensesByUser(budget.getAccountId(), new ExpenseRepository.ExpenseCallback() {
                @Override
                public void onSuccess(List<Expense> expenses) {
                    double spentAmount = 0.0;
                    
                    // Lọc chi tiêu theo danh mục và tháng của ngân sách
                    for (Expense expense : expenses) {
                        if (expense.getCategory().equals(budget.getCategory()) && 
                            isExpenseInMonth(expense, budget.getMonth(), budget.getYear())) {
                            spentAmount += expense.getAmount();
                        }
                    }
                    
                    updateSpentAmountDisplay(spentAmount, budget.getLimit(), categoryColor);
                }
                
                @Override
                public void onError(Exception e) {
                    // Nếu lỗi thì hiển thị 0
                    updateSpentAmountDisplay(0.0, budget.getLimit(), categoryColor);
                }
            });
        }
        
        /**
         * Kiểm tra xem chi tiêu có thuộc tháng/năm được chỉ định không
         * @param expense Chi tiêu cần kiểm tra
         * @param month Tháng cần kiểm tra
         * @param year Năm cần kiểm tra
         * @return true nếu chi tiêu thuộc tháng/năm đó
         */
        private boolean isExpenseInMonth(Expense expense, int month, int year) {
            if (expense.getDate() == null) return false;
            
            Calendar expenseCal = Calendar.getInstance();
            expenseCal.setTime(expense.getDate());
            
            // Calendar.MONTH bắt đầu từ 0, nên cần +1 để so sánh
            return expenseCal.get(Calendar.MONTH) + 1 == month && expenseCal.get(Calendar.YEAR) == year;
        }

        /**
         * Cập nhật hiển thị số tiền đã chi và còn lại
         * @param spentAmount Số tiền đã chi tiêu
         * @param budgetLimit Giới hạn ngân sách
         * @param categoryColor Màu sắc danh mục
         */
        private void updateSpentAmountDisplay(double spentAmount, double budgetLimit, int categoryColor) {
            double remainingAmount = budgetLimit - spentAmount;
            double progressPercentage = budgetLimit > 0 ? (spentAmount / budgetLimit) * 100 : 0;
            
            // Cập nhật UI trên main thread để tránh crash
            ((android.app.Activity) context).runOnUiThread(() -> {
                spentAmountTextView.setText(String.format("$%.2f", spentAmount));
                remainingAmountTextView.setText(String.format("$%.2f", remainingAmount));
                
                // Thiết lập thanh tiến độ (tối đa 100%)
                progressIndicator.setProgress((int) Math.min(progressPercentage, 100));
                
                // Áp dụng màu sắc cảnh báo dựa trên % chi tiêu
                applyCardVisualIndicators((int) progressPercentage);
            });
        }

        /**
         * Áp dụng màu sắc cảnh báo cho thanh tiến độ dựa trên % chi tiêu
         * @param progress Phần trăm chi tiêu (0-100)
         */
        private void applyCardVisualIndicators(int progress) {
            // Áp dụng màu sắc cảnh báo dựa trên mức độ sử dụng ngân sách
            if (progress >= 90) {
                // Vượt ngân sách - màu đỏ cảnh báo
                progressIndicator.setIndicatorColor(context.getResources().getColor(android.R.color.holo_red_dark));
            } else if (progress >= 75) {
                // Cảnh báo - màu cam
                progressIndicator.setIndicatorColor(context.getResources().getColor(android.R.color.holo_orange_dark));
            } else {
                // Tốt - màu xanh
                progressIndicator.setIndicatorColor(context.getResources().getColor(android.R.color.holo_green_dark));
            }
        }
    }
} 