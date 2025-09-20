package com.example.nimaan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.Date;

public class Statics_Fragment extends Fragment {

    private BarChart barChart;
    private DBHelper dbHelper;
    private RecyclerView recyclerStreaks;
    private RecyclerStreakAdapter streakAdapter;
    private ArrayList<StreakModel> streakList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statics_, container, false);

        barChart = view.findViewById(R.id.barChart);
        recyclerStreaks = view.findViewById(R.id.recyclerStreaks);

        dbHelper = new DBHelper(requireContext());

        // Setup chart
        setupBarChart();

        // Setup streaks
        recyclerStreaks.setLayoutManager(new LinearLayoutManager(getContext()));
        streakAdapter = new RecyclerStreakAdapter(getContext(), streakList);
        recyclerStreaks.setAdapter(streakAdapter);

        loadStreaks();

        return view;
    }

    private void setupBarChart() {
        if (barChart == null || dbHelper == null) return;

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        Calendar today = Calendar.getInstance();
        Calendar startDate = (Calendar) today.clone();
        startDate.add(Calendar.DAY_OF_MONTH, -6); // last 7 days

        int totalHabits = dbHelper.getTotalHabits();
        if (totalHabits == 0) totalHabits = 1; // avoid division by zero

        for (int i = 0; i < 7; i++) {
            Calendar date = (Calendar) startDate.clone();
            date.add(Calendar.DAY_OF_MONTH, i);

            String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date.getTime());
            int completedCount = dbHelper.getCompletedCountByDate(dateStr);

            float percentage = (completedCount * 100f) / totalHabits;

            entries.add(new BarEntry(i, percentage));
            labels.add(new SimpleDateFormat("dd MMM", Locale.getDefault()).format(date.getTime()));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Habit Completion %");
        dataSet.setColor(ContextCompat.getColor(requireContext(), android.R.color.holo_blue_dark));

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.setFitBars(true);
        barChart.animateY(1000); // smooth animation
        barChart.invalidate();

        // X Axis
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        // Y Axis (0–100%)
        barChart.getAxisLeft().setGranularity(10f);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setAxisMaximum(100f);
        barChart.getAxisRight().setEnabled(false);
    }

    private void loadStreaks() {
        streakList.clear();

        // Assuming your DBHelper has these methods
        ArrayList<HabitModal> allHabits = dbHelper.getAllHabits();

        for (HabitModal habit : allHabits) {
            ArrayList<String> dates = dbHelper.getHabitDates(habit.getId());
            int streak = calculateStreak(dates);
            streakList.add(new StreakModel(habit.getName(), streak));
        }

        streakAdapter.notifyDataSetChanged();
    }

    private int calculateStreak(ArrayList<String> dates) {
        if (dates == null || dates.isEmpty()) return 0;

        Set<String> dateSet = new HashSet<>(dates);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        int streak = 0;

        Date today = new Date();
        String checkDate = sdf.format(today);

        try {
            while (dateSet.contains(checkDate)) {
                streak++;
                Date prev = new Date(sdf.parse(checkDate).getTime() - 24 * 60 * 60 * 1000);
                checkDate = sdf.format(prev);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return streak;
    }
}
