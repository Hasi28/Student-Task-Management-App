package com.example.studenttaskmanager;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Saves tasks as JSON inside SharedPreferences (no extra libraries needed). */
public class TaskStorage {
    private static final String PREFS = "tasks_prefs";
    private static final String KEY = "tasks";

    public static List<Task> getAll(Context c) {
        List<Task> list = new ArrayList<>();
        String json = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]");
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Task(o.getString("id"), o.getString("name"),
                        o.optString("description", ""), o.optLong("dueDate", 0),
                        o.optBoolean("completed", false)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveAll(Context c, List<Task> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Task t : list) {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("name", t.name);
                o.put("description", t.description);
                o.put("dueDate", t.dueDate);
                o.put("completed", t.completed);
                arr.put(o);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply();
    }

    public static Task getById(Context c, String id) {
        for (Task t : getAll(c)) if (t.id.equals(id)) return t;
        return null;
    }

    /** Adds the task, or replaces it if one with the same id already exists. */
    public static void save(Context c, Task task) {
        List<Task> list = getAll(c);
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(task.id)) {
                list.set(i, task);
                found = true;
                break;
            }
        }
        if (!found) list.add(task);
        saveAll(c, list);
    }

    public static void delete(Context c, String id) {
        List<Task> list = getAll(c);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(id)) {
                list.remove(i);
                break;
            }
        }
        saveAll(c, list);
    }

    public static void clearCompleted(Context c) {
        List<Task> list = getAll(c);
        List<Task> keep = new ArrayList<>();
        for (Task t : list) if (!t.completed) keep.add(t);
        saveAll(c, keep);
    }

    public static void clearAll(Context c) {
        saveAll(c, new ArrayList<Task>());
    }
}
