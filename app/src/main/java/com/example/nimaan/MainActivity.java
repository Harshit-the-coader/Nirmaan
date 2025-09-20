package com.example.nimaan;

import android.app.Dialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private RecyclerView recyclerHabit;
    private RecyclerHabitAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        recyclerHabit = findViewById(R.id.recyclerhabit);

        // Set LayoutManager
        recyclerHabit.setLayoutManager(new LinearLayoutManager(this));

        // Today's date
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Load habits
        adapter = new RecyclerHabitAdapter(this, dbHelper.getHabitsByDate(today));
        recyclerHabit.setAdapter(adapter);

        // FAB click
        findViewById(R.id.btnOpenDialog).setOnClickListener(v -> openAddHabitDialog());
    }

    private void openAddHabitDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.add_update);

        EditText editHabit = dialog.findViewById(R.id.edit_habit);
        Button save = dialog.findViewById(R.id.save);

        save.setOnClickListener(view -> {
            String habitName = editHabit.getText().toString().trim();
            if (!habitName.isEmpty()) {

                // Today's date
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                // Insert habit with name + date
                boolean inserted = dbHelper.insertHabit(habitName, today);

                if (inserted) {
                    Toast.makeText(this, "Habit added successfully", Toast.LENGTH_SHORT).show();

                    // Refresh RecyclerView
                    adapter.getHabitList().clear();
                    adapter.getHabitList().addAll(dbHelper.getHabitsByDate(today));
                    adapter.notifyDataSetChanged();

                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Error adding habit", Toast.LENGTH_SHORT).show();
                }

            } else {
                Toast.makeText(this, "Please enter a habit name", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }
}
