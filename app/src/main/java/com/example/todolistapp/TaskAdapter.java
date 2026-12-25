package com.example.todolistapp;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onToggleDone(TaskItem task);
        void onEdit(TaskItem task);
        void onDelete(TaskItem task);
    }

    private List<TaskItem> taskList;
    private OnTaskActionListener listener;

    public TaskAdapter(List<TaskItem> taskList, OnTaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    public void updateList(List<TaskItem> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskItem task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvCategory.setText(task.getCategory() != null ? task.getCategory() : "Personal");
        holder.tvDueDate.setText("Due: " + (task.getDueDate() != null ? task.getDueDate() : "No date"));

        // Priority Badge Colors
        holder.tvPriority.setText(task.getPriority());
        switch (task.getPriority()) {
            case "High":
                holder.tvPriority.setTextColor(Color.parseColor("#991B1B"));
                holder.tvPriority.setBackgroundColor(Color.parseColor("#FEE2E2"));
                break;
            case "Medium":
                holder.tvPriority.setTextColor(Color.parseColor("#92400E"));
                holder.tvPriority.setBackgroundColor(Color.parseColor("#FEF3C7"));
                break;
            default:
                holder.tvPriority.setTextColor(Color.parseColor("#065F46"));
                holder.tvPriority.setBackgroundColor(Color.parseColor("#D1FAE5"));
                break;
        }

        // Smooth fade/slide-in animation for task cards
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(24f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(260)
                .start();

        // Checkbox & Strikethrough
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.isDone());
        if (task.isDone()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setTextColor(Color.parseColor("#9CA3AF"));
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setTextColor(Color.parseColor("#0F2A22"));
        }

        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            animateBounce(buttonView);
            task.setDone(isChecked);
            listener.onToggleDone(task);
        });

        holder.btnEdit.setOnClickListener(v -> {
            animateBounce(v);
            listener.onEdit(task);
        });

        holder.btnDelete.setOnClickListener(v -> {
            animateBounce(v);
            listener.onDelete(task);
        });
    }

    private void animateBounce(View view) {
        view.animate()
                .scaleX(0.85f)
                .scaleY(0.85f)
                .setDuration(80)
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .start())
                .start();
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbDone;
        TextView tvTitle, tvPriority, tvCategory, tvDueDate;
        ImageButton btnEdit, btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbDone = itemView.findViewById(R.id.cbDone);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
