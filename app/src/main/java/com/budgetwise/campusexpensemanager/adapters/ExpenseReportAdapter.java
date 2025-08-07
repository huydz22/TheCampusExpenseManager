package com.budgetwise.campusexpensemanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.models.Expense;
import com.budgetwise.campusexpensemanager.models.Budget;
import com.budgetwise.campusexpensemanager.utils.CategoryColorUtil;
import com.budgetwise.campusexpensemanager.utils.CategoryIconUtil;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * ExpenseReportAdapter - Adapter cho RecyclerView hiển thị báo cáo chi tiêu
 * Chức năng chính:
 * - Hiển thị danh sách chi tiêu với thông tin chi tiết
 * - Tính toán và hiển thị phần trăm so với ngân sách
 * - Màu sắc cảnh báo khi vượt ngân sách
 * - Hiển thị icon và màu sắc theo danh mục
 */
public class ExpenseReportAdapter extends RecyclerView.Adapter<ExpenseReportAdapter.ExpenseViewHolder> {

    // Danh sách chi tiêu cần hiển thị
    private List<Expense> expenses = new ArrayList<>();
    // Danh sách ngân sách để tính toán phần trăm
    private List<Budget> budgets = new ArrayList<>();

    /**
     * Cập nhật danh sách chi tiêu
     * @param expenses Danh sách chi tiêu mới
     */
    public void setExpenses(List<Expense> expenses) {
        this.expenses = expenses;
        notifyDataSetChanged();
    }

    /**
     * Cập nhật danh sách ngân sách
     * @param budgets Danh sách ngân sách mới
     */
    public void setBudgets(List<Budget> budgets) {
        this.budgets = budgets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Tạo view cho mỗi item báo cáo chi tiêu
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense_report, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        // Bind dữ liệu chi tiêu vào view holder
        Expense expense = expenses.get(position);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    /**
     * ViewHolder cho mỗi item báo cáo chi tiêu
     * Chứa các view hiển thị thông tin chi tiêu và phần trăm ngân sách
     */
    class ExpenseViewHolder extends RecyclerView.ViewHolder {
        // Icon danh mục chi tiêu
        private ImageView ivCategoryIcon;
        // Tên danh mục
        private TextView tvCategory;
        // Mô tả chi tiêu
        private TextView tvDescription;
        // Số tiền chi tiêu
        private TextView tvAmount;
        // Phần trăm so với ngân sách
        private TextView tvBudgetPercentage;

        ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvBudgetPercentage = itemView.findViewById(R.id.tv_budget_percentage);
        }

        /**
         * Bind dữ liệu chi tiêu vào view
         * Hiển thị thông tin chi tiêu và tính toán phần trăm ngân sách
         * @param expense Chi tiêu cần hiển thị
         */
        void bind(Expense expense) {
            // Thiết lập icon và màu sắc danh mục
            int iconRes = CategoryIconUtil.getCategoryIcon(itemView.getContext(), expense.getCategory());
            int colorRes = CategoryColorUtil.getCategoryColor(itemView.getContext(), expense.getCategory());
            
            ivCategoryIcon.setImageResource(iconRes);
            ivCategoryIcon.setColorFilter(colorRes);

            // Hiển thị tên danh mục
            tvCategory.setText(expense.getCategory());

            // Hiển thị mô tả chi tiêu
            tvDescription.setText(expense.getDescription());

            // Hiển thị số tiền với định dạng
            DecimalFormat df = new DecimalFormat("#,##0.00");
            tvAmount.setText("$" + df.format(expense.getAmount()));

            // Tính toán và hiển thị phần trăm so với ngân sách
            double budgetPercentage = calculateBudgetPercentage(expense);
            if (budgetPercentage > 0) {
                tvBudgetPercentage.setText(String.format("%.1f%% of budget", budgetPercentage));
                
                // Màu sắc cảnh báo dựa trên phần trăm
                if (budgetPercentage >= 100) {
                    // Vượt ngân sách - màu đỏ
                    tvBudgetPercentage.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                } else if (budgetPercentage >= 80) {
                    // Gần vượt ngân sách - màu cam
                    tvBudgetPercentage.setTextColor(itemView.getContext().getColor(android.R.color.holo_orange_dark));
                } else {
                    // Trong ngân sách - màu xanh
                    tvBudgetPercentage.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                }
            } else {
                // Không có ngân sách được thiết lập
                tvBudgetPercentage.setText("No budget set");
                tvBudgetPercentage.setTextColor(itemView.getContext().getColor(android.R.color.darker_gray));
            }
        }

        /**
         * Tính toán phần trăm chi tiêu so với ngân sách
         * Tìm ngân sách tương ứng với danh mục chi tiêu
         * @param expense Chi tiêu cần tính toán
         * @return Phần trăm chi tiêu so với ngân sách (0 nếu không tìm thấy ngân sách)
         */
        private double calculateBudgetPercentage(Expense expense) {
            // Tìm ngân sách cho danh mục này
            if (budgets.isEmpty()) {
                return 0;
            }
            
            String expenseCategory = expense.getCategory();
            if (expenseCategory == null) {
                return 0;
            }
            
            // Thử tìm chính xác trước
            for (Budget budget : budgets) {
                if (budget.category != null && budget.category.equals(expenseCategory)) {
                    if (budget.limit > 0) {
                        return (expense.getAmount() / budget.limit) * 100;
                    }
                    break;
                }
            }
            
            // Thử tìm không phân biệt hoa thường
            for (Budget budget : budgets) {
                if (budget.category != null && budget.category.equalsIgnoreCase(expenseCategory)) {
                    if (budget.limit > 0) {
                        return (expense.getAmount() / budget.limit) * 100;
                    }
                    break;
                }
            }
            
            // Thử tìm sau khi loại bỏ khoảng trắng
            String trimmedExpenseCategory = expenseCategory.trim();
            for (Budget budget : budgets) {
                if (budget.category != null && budget.category.trim().equalsIgnoreCase(trimmedExpenseCategory)) {
                    if (budget.limit > 0) {
                        return (expense.getAmount() / budget.limit) * 100;
                    }
                    break;
                }
            }
            
            return 0;
        }
    }
} 