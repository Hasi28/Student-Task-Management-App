package com.example.studenttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.Listener {

    private TextView tvPending, tvCompleted, tvEmpty;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvPending = findViewById(R.id.tvPendingCount);
        tvCompleted = findViewById(R.id.tvCompletedCount);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView rv = findViewById(R.id.rvToday);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, false);
        rv.setAdapter(adapter);

        findViewById(R.id.btnAddTask).setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));
        findViewById(R.id.tvViewAll).setOnClickListener(v ->
                startActivity(new Intent(this, MyTasksActivity.class)));

        BottomNavHelper.setup(this, R.id.nav_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        ((com.google.android.material.bottomnavigation.BottomNavigationView)
                findViewById(R.id.bottomNav)).getMenu().findItem(R.id.nav_home).setChecked(true);
    }

    private void refresh() {
        List<Task> all = TaskStorage.getAll(this);
        int pending = 0, done = 0;
        List<Task> preview = new ArrayList<>();
        for (Task t : all) {
            if (t.completed) done++; else pending++;
        }
        // show pending tasks first, then completed, max 4
        for (Task t : all) if (!t.completed && preview.size() < 4) preview.add(t);
        for (Task t : all) if (t.completed && preview.size() < 4) preview.add(t);

        tvPending.setText(String.valueOf(pending));
        tvCompleted.setText(String.valueOf(done));
        adapter.setItems(preview);
        tvEmpty.setVisibility(preview.isEmpty() ? View.VISIBLE : View.GONE);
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
