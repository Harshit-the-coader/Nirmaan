package com.example.nimaan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sahana.horizontalcalendar.HorizontalCalendar;
import com.sahana.horizontalcalendar.OnDateSelectListener;
import com.sahana.horizontalcalendar.model.DateModel;
import com.jakewharton.threetenabp.AndroidThreeTen;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class Home_Fragment extends Fragment {

    private RecyclerView recyclerhabit;
    private RecyclerHabitAdapter adapter;
    private ArrayList<HabitModal> arrHabits = new ArrayList<>();
    private HorizontalCalendar horizontalCalendar;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home_, container, false);

        // Initialize ThreeTenABP
        AndroidThreeTen.init(requireContext());

        // Setup RecyclerView
        recyclerhabit = view.findViewById(R.id.recyclerhabit);
        recyclerhabit.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecyclerHabitAdapter(getContext(), arrHabits);
        recyclerhabit.setAdapter(adapter);

        // Setup Horizontal Calendar
        horizontalCalendar = view.findViewById(R.id.horizontalCalendar);
        horizontalCalendar.setOnDateSelectListener(new OnDateSelectListener() {
            @Override
            public void onSelect(DateModel dateModel) {
                if (dateModel != null) {
                    try {
                        int day = dateModel.day;
                        int year = dateModel.year;

                        // Convert month string → index
                        String[] months = new DateFormatSymbols().getMonths();
                        int month = 0;
                        for (int i = 0; i < months.length; i++) {
                            if (months[i].equalsIgnoreCase(dateModel.month)) {
                                month = i;
                                break;
                            }
                        }

                        Date date = new Date(year - 1900, month, day);

                        String selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                .format(date);

                        loadHabitsForDate(selectedDate);

                        Toast.makeText(requireContext(),
                                "Selected: " + selectedDate, Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(requireContext(),
                                "Error parsing date", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Load today’s habits by default
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
        loadHabitsForDate(todayDate);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // Always reload today's habits when returning
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
        loadHabitsForDate(todayDate);

        // We can't programmatically scroll because the library doesn’t expose it
        // Instead, just notify the user
        Toast.makeText(requireContext(),
                "Reset to today: " + todayDate, Toast.LENGTH_SHORT).show();
    }

    public void loadHabitsForDate(String date) {
        arrHabits.clear();
        DBHelper dbHelper = new DBHelper(getContext());

        ArrayList<HabitModal> habitsForDate = dbHelper.getHabitsByDate(date);
        if (habitsForDate != null) {
            arrHabits.addAll(habitsForDate);
        }

        // Enable editing only for today
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());
        adapter.setEditable(todayDate.equals(date));

        adapter.notifyDataSetChanged();
    }

    public void updateHabitList(ArrayList<HabitModal> habits) {
        arrHabits.clear();
        if (habits != null) {
            arrHabits.addAll(habits);
        }
        adapter.notifyDataSetChanged();
    }
}
