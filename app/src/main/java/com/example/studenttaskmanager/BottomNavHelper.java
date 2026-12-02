package com.example.studenttaskmanager;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavHelper {
    public static void setup(final Activity activity, final int selectedId) {
        BottomNavigationView nav = activity.findViewById(R.id.bottomNav);
        nav.setSelectedItemId(selectedId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) return true;
            Class<?> target;
            if (id == R.id.nav_home) target = MainActivity.class;
            else if (id == R.id.nav_tasks) target = MyTasksActivity.class;
            else target = SettingsActivity.class;

            Intent i = new Intent(activity, target);
            if (target == MainActivity.class) {
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            }
            activity.startActivity(i);
            activity.overridePendingTransition(0, 0);
            if (!(activity instanceof MainActivity)) activity.finish();
            return true;
        });
    }
}
