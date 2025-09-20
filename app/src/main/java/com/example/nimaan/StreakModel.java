package com.example.nimaan;

public class StreakModel {
    private String habitName;
    private int streakCount;

    public StreakModel(String habitName, int streakCount) {
        this.habitName = habitName;
        this.streakCount = streakCount;
    }

    public String getHabitName() {
        return habitName;
    }

    public int getStreakCount() {
        return streakCount;
    }
}
