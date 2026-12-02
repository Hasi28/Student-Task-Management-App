package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MyTasksActivity extends AppCompatActivity implements TaskAdapter.Listener {

    private TextView tabPending, tabCompleted, tvEmpty;
    private EditText etSearch;
    private TaskAdapter adapter;
    private boolean showCompleted = false;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tasks);

        tabPending = findViewById(R.id.tabPending);
        tabCompleted = findViewById(R.id.tabCompleted);
        tvEmpty = findViewById(R.id.tvEmpty);
        etSearch = findViewById(R.id.etSearch);

        RecyclerView rv = findViewById(R.id.rvTasks);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, true);
        rv.setAdapter(adapter);

        tabPending.setOnClickListener(v -> { showCompleted = false; refresh(); });
        tabCompleted.setOnClickListener(v -> { showCompleted = true; refresh(); });
        findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));

        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            if (etSearch.getVisibility() == View.VISIBLE) {
                etSearch.setText("");
                etSearch.setVisibility(View.GONE);
            } else {
                etSearch.setVisibility(View.VISIBLE);
                etSearch.requestFocus();
            }
        });
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                query = s.toString().trim().toLowerCase();
                refresh();
            }
        });

        BottomNavHelper.setup(this, R.id.nav_tasks);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Task> all = TaskStorage.getAll(this);
        List<Task> shown = new ArrayList<>();
        int pending = 0, done = 0;
        for (Task t : all) {
            if (t.completed) done++; else pending++;
            if (t.completed == showCompleted && t.name.toLowerCase().contains(query)) shown.add(t);
        }
        tabPending.setText("Pending (" + pending + ")");
        tabCompleted.setText("Completed (" + done + ")");

        tabPending.setBackgroundResource(showCompleted ? R.drawable.bg_chip : R.drawable.bg_chip_selected);
        tabPending.setTextColor(getResources().getColor(showCompleted ? R.color.text_dark : R.color.white));
        tabCompleted.setBackgroundResource(showCompleted ? R.drawable.bg_chip_selected : R.drawable.bg_chip);
        tabCompleted.setTextColor(getResources().getColor(showCompleted ? R.color.white : R.color.text_dark));

        adapter.setItems(shown);
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override public void onClick(Task task) {
        Intent i = new Intent(this, TaskDetailsActivity.class);
        i.putExtra("task_id", task.id);
        startActivity(i);
    }

    @Override public void onToggle(Task task) {
        task.completed = !task.completed;
        TaskStorage.save(this, task);
        refresh();
    }

    @Override public void onDelete(Task task) {
        TaskStorage.delete(this, task.id);
        refresh();
    }
}
