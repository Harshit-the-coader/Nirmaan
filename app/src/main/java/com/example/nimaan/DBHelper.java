package com.example.nimaan;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HabitTracker.db";
    private static final int DATABASE_VERSION = 3;

    // Habits table (permanent habit list)
    private static final String TABLE_HABITS = "habits";
    private static final String COLUMN_HABIT_ID = "id";
    private static final String COLUMN_HABIT_NAME = "habit_name";

    // HabitCompletion table (daily tracking)
    private static final String TABLE_COMPLETION = "habit_completion";
    private static final String COLUMN_COMPLETION_ID = "id";
    private static final String COLUMN_COMPLETION_HABIT_ID = "habit_id";
    private static final String COLUMN_COMPLETION_DATE = "date";
    private static final String COLUMN_COMPLETION_DONE = "done";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Habits table
        String createHabits = "CREATE TABLE " + TABLE_HABITS + " ("
                + COLUMN_HABIT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_HABIT_NAME + " TEXT)";
        db.execSQL(createHabits);

        // Create HabitCompletion table
        String createCompletion = "CREATE TABLE " + TABLE_COMPLETION + " ("
                + COLUMN_COMPLETION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_COMPLETION_HABIT_ID + " INTEGER, "
                + COLUMN_COMPLETION_DATE + " TEXT, "
                + COLUMN_COMPLETION_DONE + " INTEGER DEFAULT 0, "
                + "FOREIGN KEY(" + COLUMN_COMPLETION_HABIT_ID + ") REFERENCES "
                + TABLE_HABITS + "(" + COLUMN_HABIT_ID + "))";
        db.execSQL(createCompletion);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLETION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HABITS);
        onCreate(db);
    }

    // ---------------- HABITS ----------------

    // Insert new habit (permanent)
    public boolean insertHabit(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HABIT_NAME, name);
        long result = db.insert(TABLE_HABITS, null, values);
        db.close();
        return result != -1;
    }

    // Update habit name
    public boolean updateHabit(int id, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HABIT_NAME, newName);

        int rows = db.update(TABLE_HABITS, values, COLUMN_HABIT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // Delete habit
    public boolean deleteHabit(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_HABITS, COLUMN_HABIT_ID + "=?", new String[]{String.valueOf(id)});
        db.delete(TABLE_COMPLETION, COLUMN_COMPLETION_HABIT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // Get all permanent habits
    public ArrayList<HabitModal> getAllHabits() {
        ArrayList<HabitModal> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HABITS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HABIT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HABIT_NAME));
                list.add(new HabitModal(id, name)); // permanent habit
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ---------------- COMPLETIONS ----------------

    // Ensure a completion entry exists for a habit on a specific date
    public void ensureHabitForDate(int habitId, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_COMPLETION, null,
                COLUMN_COMPLETION_HABIT_ID + "=? AND " + COLUMN_COMPLETION_DATE + "=?",
                new String[]{String.valueOf(habitId), date},
                null, null, null);

        if (cursor == null || !cursor.moveToFirst()) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_COMPLETION_HABIT_ID, habitId);
            values.put(COLUMN_COMPLETION_DATE, date);
            values.put(COLUMN_COMPLETION_DONE, 0);
            db.insert(TABLE_COMPLETION, null, values);
        }
        if (cursor != null) cursor.close();
        db.close();
    }

    // Update completion status
    public boolean updateHabitDone(int habitId, String date, boolean done) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMPLETION_DONE, done ? 1 : 0);
        int rows = db.update(TABLE_COMPLETION, values,
                COLUMN_COMPLETION_HABIT_ID + "=? AND " + COLUMN_COMPLETION_DATE + "=?",
                new String[]{String.valueOf(habitId), date});
        db.close();
        return rows > 0;
    }

    // Get habits with completion status for a specific date
    public ArrayList<HabitModal> getHabitsByDate(String date) {
        ArrayList<HabitModal> habitList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor habitsCursor = db.rawQuery("SELECT * FROM " + TABLE_HABITS, null);
        if (habitsCursor.moveToFirst()) {
            do {
                int habitId = habitsCursor.getInt(habitsCursor.getColumnIndexOrThrow(COLUMN_HABIT_ID));
                String name = habitsCursor.getString(habitsCursor.getColumnIndexOrThrow(COLUMN_HABIT_NAME));

                // Ensure today's completion exists
                ensureHabitForDate(habitId, date);

                // Get completion status
                Cursor compCursor = db.query(TABLE_COMPLETION,
                        new String[]{COLUMN_COMPLETION_DONE},
                        COLUMN_COMPLETION_HABIT_ID + "=? AND " + COLUMN_COMPLETION_DATE + "=?",
                        new String[]{String.valueOf(habitId), date},
                        null, null, null);

                boolean done = false;
                if (compCursor != null && compCursor.moveToFirst()) {
                    done = compCursor.getInt(0) == 1;
                    compCursor.close();
                }

                HabitModal habit = new HabitModal(habitId, name, date);
                habit.setDone(done);
                habitList.add(habit);

            } while (habitsCursor.moveToNext());
        }
        habitsCursor.close();
        db.close();
        return habitList;
    }

    // Get dates of completed habit (streak)
    public ArrayList<String> getHabitDates(int habitId) {
        ArrayList<String> dates = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_COMPLETION_DATE + " FROM " + TABLE_COMPLETION +
                        " WHERE " + COLUMN_COMPLETION_HABIT_ID + "=? AND " + COLUMN_COMPLETION_DONE + "=1 ORDER BY " + COLUMN_COMPLETION_DATE + " DESC",
                new String[]{String.valueOf(habitId)}
        );

        if (cursor.moveToFirst()) {
            do {
                dates.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return dates;
    }

    // ---------------- STATS ----------------

    // Get total number of permanent habits
    public int getTotalHabits() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_HABITS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Get completed habits count for a specific date
    public int getCompletedCountByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLETION +
                        " WHERE " + COLUMN_COMPLETION_DATE + "=? AND " + COLUMN_COMPLETION_DONE + "=1",
                new String[]{date});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    // Get total tracked habits count for a specific date
    public int getTotalCountByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_COMPLETION +
                        " WHERE " + COLUMN_COMPLETION_DATE + "=?",
                new String[]{date});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }
}
