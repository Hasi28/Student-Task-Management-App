package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class TaskDetailsActivity extends AppCompatActivity {

    private String taskId;
    private Task task;
    private TextView tvTitle, tvDue, tvDesc, tvStatus;
    private ImageView ivStatus;
    private MaterialButton btnComplete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        taskId = getIntent().getStringExtra("task_id");
        tvTitle = findViewById(R.id.tvTitle);
        tvDue = findViewById(R.id.tvDue);
        tvDesc = findViewById(R.id.tvDesc);
        tvStatus = findViewById(R.id.tvStatus);
        ivStatus = findViewById(R.id.ivStatus);
        btnComplete = findViewById(R.id.btnComplete);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent i = new Intent(this, AddTaskActivity.class);
            i.putExtra("task_id", taskId);
            startActivity(i);
        });

        findViewById(R.id.btnDelete).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete Task")
                        .setMessage("Are you sure you want to delete this task?")
                        .setPositiveButton("Delete", (d, w) -> {
                            TaskStorage.delete(this, taskId);
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        btnComplete.setOnClickListener(v -> {
            if (task == null) return;
            task.completed = !task.completed;
            TaskStorage.save(this, task);
            bind();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        task = TaskStorage.getById(this, taskId);
        if (task == null) { finish(); return; }
        bind();
    }

    private void bind() {
        tvTitle.setText(task.name);
        tvDue.setText(Task.formatFull(task.dueDate));
        tvDesc.setText(task.description.isEmpty() ? "No description" : task.description);
        tvStatus.setText(task.completed ? "Completed" : "Pending");
        ivStatus.setImageResource(task.completed ? R.drawable.ic_check_circle : R.drawable.circle_outline);
        btnComplete.setText(task.completed ? "Mark as Pending" : "Mark as Completed");
    }
}
