package com.example.nimaan;

public class HabitModal {
    private int id;         // habit ID
    private String name;    // habit name
    private String date;    // date for daily tracking
    private boolean done;   // completion status

    // Constructor for habits with date (daily tracking)
    public HabitModal(int id, String name, String date) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.done = false; // default
    }

    // Constructor for permanent habits (no date yet)
    public HabitModal(int id, String name) {
        this.id = id;
        this.name = name;
        this.date = "";
        this.done = false;
    }

    // ----------------- Getters / Setters -----------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
