package com.example.nimaan;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {

    private final ArrayList<Calendar> dates;
    private int selectedPosition = -1;
    private final Context context;
    private OnDateClickListener listener;

    // Interface for date click callback
    public interface OnDateClickListener {
        void onDateClick(String date);
    }

    // Setter for listener
    public void setOnDateClickListener(OnDateClickListener listener) {
        this.listener = listener;
    }

    public CalendarAdapter(Context context, ArrayList<Calendar> dates) {
        this.context = context;
        this.dates = dates;
    }

    @Override
    public CalendarViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        return new CalendarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CalendarViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Calendar date = dates.get(position);

        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("d", Locale.getDefault());

        holder.dayOfWeek.setText(dayFormat.format(date.getTime()));
        holder.dayOfMonth.setText(dateFormat.format(date.getTime()));

        // Highlight selected date
        holder.dayOfMonth.setSelected(position == selectedPosition);

        holder.itemView.setOnClickListener(v -> {
            int previous = selectedPosition;
            selectedPosition = position;
            notifyItemChanged(previous);
            notifyItemChanged(position);

            // Format selected date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String selectedDate = sdf.format(date.getTime());

            // Call listener if set
            if (listener != null) {
                listener.onDateClick(selectedDate);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dates.size();
    }

    static class CalendarViewHolder extends RecyclerView.ViewHolder {
        TextView dayOfWeek, dayOfMonth;

        CalendarViewHolder(View itemView) {
            super(itemView);
            dayOfWeek = itemView.findViewById(R.id.dayOfWeek);
            dayOfMonth = itemView.findViewById(R.id.dayOfMonth);
        }
    }
}
