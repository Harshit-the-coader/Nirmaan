package com.example.nimaan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RecyclerStreakAdapter extends RecyclerView.Adapter<RecyclerStreakAdapter.ViewHolder> {

    private Context context;
    private ArrayList<StreakModel> streakList;

    public RecyclerStreakAdapter(Context context, ArrayList<StreakModel> streakList) {
        this.context = context;
        this.streakList = streakList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_streak, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StreakModel model = streakList.get(position);
        holder.habitName.setText(model.getHabitName());
        holder.streakCount.setText("🔥 " + model.getStreakCount() + " days");
    }

    @Override
    public int getItemCount() {
        return streakList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView habitName, streakCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            habitName = itemView.findViewById(R.id.habitName);
            streakCount = itemView.findViewById(R.id.streakCount);
        }
    }
}
