package com.example.studenttaskmanager;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.UUID;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etName, etDesc;
    private TextView tvDate;
    private long dueDate = 0;
    private Task editing = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etName = findViewById(R.id.etName);
        etDesc = findViewById(R.id.etDesc);
        tvDate = findViewById(R.id.tvDate);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.dateBox).setOnClickListener(v -> pickDate());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveTask());

        // Edit mode
        String id = getIntent().getStringExtra("task_id");
        if (id != null) {
            editing = TaskStorage.getById(this, id);
            if (editing != null) {
                ((TextView) findViewById(R.id.tvScreenTitle)).setText("Edit Task");
                etName.setText(editing.name);
                etDesc.setText(editing.description);
                dueDate = editing.dueDate;
                showDate();
            }
        }
    }

    private void showDate() {
        if (dueDate > 0) {
            tvDate.setText(Task.formatFull(dueDate));
            tvDate.setTextColor(getResources().getColor(R.color.text_dark));
        }
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        if (dueDate > 0) c.setTimeInMillis(dueDate);
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(y, m, d, 0, 0, 0);
            dueDate = picked.getTimeInMillis();
            showDate();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTask() {
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Task name is required");
            return;
        }
        Task task;
        if (editing != null) {
            task = new Task(editing.id, name, desc, dueDate, editing.completed);
        } else {
            task = new Task(UUID.randomUUID().toString(), name, desc, dueDate, false);
        }
        TaskStorage.save(this, task);
        Toast.makeText(this, "Task saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
