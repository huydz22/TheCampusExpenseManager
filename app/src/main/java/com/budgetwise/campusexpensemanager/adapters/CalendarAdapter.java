package com.budgetwise.campusexpensemanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.models.CalendarDay;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * CalendarAdapter - Adapter cho RecyclerView hiển thị lịch
 * Chức năng chính:
 * - Hiển thị các ngày trong tháng dưới dạng grid
 * - Xử lý sự kiện click vào ngày
 * - Hiển thị trạng thái ngày (hôm nay, được chọn, có chi tiêu)
 * - Phân biệt ngày trong tháng và ngoài tháng
 */
public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {

    // Danh sách các ngày trong lịch
    private List<CalendarDay> calendarDays = new ArrayList<>();
    // Listener để xử lý sự kiện click vào ngày
    private OnDayClickListener onDayClickListener;

    /**
     * Interface định nghĩa callback khi click vào ngày
     */
    public interface OnDayClickListener {
        void onDayClick(CalendarDay day);
    }

    /**
     * Thiết lập listener cho sự kiện click ngày
     * @param listener Listener để xử lý sự kiện click
     */
    public void setOnDayClickListener(OnDayClickListener listener) {
        this.onDayClickListener = listener;
    }

    /**
     * Cập nhật danh sách ngày trong lịch
     * @param days Danh sách ngày mới
     */
    public void setCalendarDays(List<CalendarDay> days) {
        this.calendarDays = days;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Tạo view cho mỗi item ngày trong lịch
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        return new CalendarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        // Bind dữ liệu ngày vào view holder
        CalendarDay day = calendarDays.get(position);
        holder.bind(day);
    }

    @Override
    public int getItemCount() {
        return calendarDays.size();
    }

    /**
     * ViewHolder cho mỗi item ngày trong lịch
     * Chứa TextView hiển thị số ngày và xử lý sự kiện click
     */
    class CalendarViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị số ngày
        private TextView tvDay;
        // Root view của item
        private View rootView;

        CalendarViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tv_day);
            rootView = itemView;

            // Thiết lập sự kiện click cho item
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onDayClickListener != null) {
                    onDayClickListener.onDayClick(calendarDays.get(position));
                }
            });
        }

        /**
         * Bind dữ liệu ngày vào view
         * Xử lý hiển thị trạng thái ngày (hôm nay, được chọn, có chi tiêu)
         * @param day Dữ liệu ngày cần hiển thị
         */
        void bind(CalendarDay day) {
            if (day.isCurrentMonth()) {
                // Ngày trong tháng hiện tại
                tvDay.setText(String.valueOf(day.getDay()));
                tvDay.setVisibility(View.VISIBLE);
                
                // Xử lý hiển thị trạng thái ngày
                if (day.isSelected()) {
                    // Ngày được chọn - hiển thị nền xanh
                    tvDay.setBackgroundResource(R.drawable.calendar_selected_background);
                    tvDay.setTextColor(itemView.getContext().getColor(android.R.color.white));
                } else if (day.isToday()) {
                    // Hôm nay - hiển thị nền đặc biệt
                    tvDay.setBackgroundResource(R.drawable.calendar_today_background);
                    tvDay.setTextColor(itemView.getContext().getColor(android.R.color.white));
                } else if (day.hasExpenses()) {
                    // Có chi tiêu - hiển thị nền cam
                    tvDay.setBackgroundResource(R.drawable.calendar_expense_background);
                    tvDay.setTextColor(itemView.getContext().getColor(android.R.color.white));
                } else {
                    // Ngày bình thường - không có nền
                    tvDay.setBackgroundResource(0);
                    tvDay.setTextColor(itemView.getContext().getColor(android.R.color.black));
                }
                
                rootView.setEnabled(true);
            } else {
                // Ngày ngoài tháng hiện tại - hiển thị mờ và không click được
                tvDay.setText(String.valueOf(day.getDay()));
                tvDay.setVisibility(View.VISIBLE);
                tvDay.setTextColor(itemView.getContext().getColor(android.R.color.darker_gray));
                tvDay.setBackgroundResource(0);
                rootView.setEnabled(false);
            }
        }
    }
} 