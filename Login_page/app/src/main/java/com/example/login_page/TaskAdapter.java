package com.example.login_page;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public TaskAdapter(List<Task> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    public void updateList(List<Task> newList) {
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
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.title);
        holder.tvCategory.setText(task.category);
        holder.tvDueDate.setText("Due " + task.dueDate);
        holder.tvCommentCount.setText(String.valueOf(task.commentCount));
        holder.tvChecklistInfo.setText("✓ " + task.checklistCount + " checklist items");

        holder.assigneesContainer.removeAllViews();
        if (task.assignees != null) {
            for (String assignee : task.assignees) {
                TextView tv = new TextView(holder.itemView.getContext());
                tv.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(32), dpToPx(32)));
                tv.setBackgroundResource(R.drawable.stat_bg_yellow);
                tv.setGravity(android.view.Gravity.CENTER);
                tv.setText(assignee);
                tv.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.black));
                tv.setTypeface(null, android.graphics.Typeface.BOLD);
                tv.setTextSize(12);
                
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) tv.getLayoutParams();
                params.setMargins(0, 0, dpToPx(-8), 0);
                tv.setLayoutParams(params);
                
                holder.assigneesContainer.addView(tv);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * android.content.res.Resources.getSystem().getDisplayMetrics().density);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDueDate, tvCommentCount, tvChecklistInfo;
        LinearLayout assigneesContainer;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvCategory = itemView.findViewById(R.id.tvTaskCategory);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvCommentCount = itemView.findViewById(R.id.tvCommentCount);
            tvChecklistInfo = itemView.findViewById(R.id.tvChecklistInfo);
            assigneesContainer = itemView.findViewById(R.id.assigneesContainer);
        }
    }
}
