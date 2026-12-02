package com.example.studenttaskmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {

    public interface Listener {
        void onClick(Task task);
        void onToggle(Task task);
        void onDelete(Task task);
    }

    private final List<Task> items = new ArrayList<>();
    private final Listener listener;
    private final boolean showMenu; // true = 3-dots menu, false = arrow

    public TaskAdapter(Listener listener, boolean showMenu) {
        this.listener = listener;
        this.showMenu = showMenu;
    }

    public void setItems(List<Task> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Task t = items.get(position);
        h.tvTitle.setText(t.name);
        h.tvSub.setText(t.completed ? "Completed" : "Due: " + Task.formatShort(t.dueDate));
        h.ivCheck.setImageResource(t.completed ? R.drawable.ic_check_circle : R.drawable.circle_outline);
        h.ivMore.setImageResource(showMenu ? R.drawable.ic_more : R.drawable.ic_arrow_right);

        h.itemView.setOnClickListener(v -> listener.onClick(t));
        h.ivCheck.setOnClickListener(v -> listener.onToggle(t));
        h.ivMore.setOnClickListener(v -> {
            if (!showMenu) {
                listener.onClick(t);
                return;
            }
            PopupMenu pm = new PopupMenu(v.getContext(), v);
            pm.getMenu().add("Delete");
            pm.setOnMenuItemClickListener(item -> {
                listener.onDelete(t);
                return true;
            });
            pm.show();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivCheck, ivMore;
        TextView tvTitle, tvSub;

        VH(@NonNull View v) {
            super(v);
            ivCheck = v.findViewById(R.id.ivCheck);
            ivMore = v.findViewById(R.id.ivMore);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSub = v.findViewById(R.id.tvSub);
        }
    }
}
