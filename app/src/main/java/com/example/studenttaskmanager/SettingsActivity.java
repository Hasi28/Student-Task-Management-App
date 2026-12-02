package com.example.studenttaskmanager;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.btnClearCompleted).setOnClickListener(v -> {
            TaskStorage.clearCompleted(this);
            Toast.makeText(this, "Completed tasks cleared", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnClearAll).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete all tasks?")
                        .setMessage("This cannot be undone.")
                        .setPositiveButton("Delete", (d, w) -> {
                            TaskStorage.clearAll(this);
                            Toast.makeText(this, "All tasks deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        BottomNavHelper.setup(this, R.id.nav_settings);
    }
}
