package com.example.nimaan;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class RecyclerHabitAdapter extends RecyclerView.Adapter<RecyclerHabitAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<HabitModal> habitList;
    private boolean isEditable = true;

    public RecyclerHabitAdapter(Context context, ArrayList<HabitModal> habitList) {
        this.context = context;
        this.habitList = habitList;
    }

    public void setEditable(boolean editable) {
        this.isEditable = editable;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.habit_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HabitModal habit = habitList.get(position);
        holder.txtHabit.setText(habit.getName());

        // Get today's date
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Setup checkbox
        holder.checkHabit.setOnCheckedChangeListener(null); // remove old listener
        holder.checkHabit.setChecked(habit.isDone());
        holder.checkHabit.setEnabled(isEditable);

        holder.checkHabit.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isEditable) return;
            habit.setDone(isChecked);

            DBHelper dbHelper = new DBHelper(context);
            dbHelper.updateHabitDone(habit.getId(), todayDate, isChecked);
        });

        // Row click toggles checkbox
        holder.llRow.setOnClickListener(v -> {
            if (!isEditable) return;
            boolean newState = !habit.isDone();
            habit.setDone(newState);
            holder.checkHabit.setChecked(newState);

            DBHelper dbHelper = new DBHelper(context);
            dbHelper.updateHabitDone(habit.getId(), todayDate, newState);
        });

        // 3-dot menu
        holder.btnMore.setOnClickListener(v -> {
            if (!isEditable) {
                Toast.makeText(context, "You cannot edit past habits", Toast.LENGTH_SHORT).show();
                return;
            }

            PopupMenu popupMenu = new PopupMenu(context, holder.btnMore);
            popupMenu.inflate(R.menu.habit_item_menu);

            popupMenu.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();

                if (id == R.id.action_update) {
                    Dialog dialog = new Dialog(context);
                    dialog.setContentView(R.layout.add_update);

                    EditText editHabit = dialog.findViewById(R.id.edit_habit);
                    Button save = dialog.findViewById(R.id.save);
                    TextView txtTitle = dialog.findViewById(R.id.txtTitle);

                    txtTitle.setText("Update Habit");
                    save.setText("Update");
                    editHabit.setText(habit.getName());

                    save.setOnClickListener(view -> {
                        String newName = editHabit.getText().toString().trim();
                        if (!newName.isEmpty()) {
                            int adapterPos = holder.getAdapterPosition();
                            if (adapterPos != RecyclerView.NO_POSITION) {
                                DBHelper dbHelper = new DBHelper(context);
                                boolean updated = dbHelper.updateHabit(habit.getId(), newName);

                                if (updated) {
                                    habit.setName(newName);
                                    notifyItemChanged(adapterPos);
                                    Toast.makeText(context, "Habit updated", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(context, "Error updating habit", Toast.LENGTH_SHORT).show();
                                }
                            }
                            dialog.dismiss();
                        } else {
                            Toast.makeText(context, "Enter valid input", Toast.LENGTH_SHORT).show();
                        }
                    });

                    dialog.show();
                    return true;

                } else if (id == R.id.action_delete) {
                    int adapterPos = holder.getAdapterPosition();
                    if (adapterPos != RecyclerView.NO_POSITION) {
                        DBHelper dbHelper = new DBHelper(context);
                        dbHelper.deleteHabit(habit.getId());
                        habitList.remove(adapterPos);
                        notifyItemRemoved(adapterPos);
                        Toast.makeText(context, "Habit deleted", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }

                return false;
            });

            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return habitList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtHabit;
        LinearLayout llRow;
        ImageView btnMore;
        CheckBox checkHabit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtHabit = itemView.findViewById(R.id.txtHabit);
            llRow = itemView.findViewById(R.id.llrow);
            btnMore = itemView.findViewById(R.id.btnMore);
            checkHabit = itemView.findViewById(R.id.checkHabit);
        }
    }
}
