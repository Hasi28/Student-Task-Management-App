package com.example.studenttaskmanager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Task {
    public String id;
    public String name;
    public String description;
    public long dueDate;      // millis, 0 = no date
    public boolean completed;

    public Task(String id, String name, String description, long dueDate, boolean completed) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public static String formatShort(long millis) {
        if (millis <= 0) return "No due date";
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(millis));
    }

    public static String formatFull(long millis) {
        if (millis <= 0) return "No due date";
        return new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(millis));
    }
}
