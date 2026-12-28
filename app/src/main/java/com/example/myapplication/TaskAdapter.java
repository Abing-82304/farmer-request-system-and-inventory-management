package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<TaskModel> taskList;
    private List<TaskModel> fullList;
    private OnTaskActionListener listener;
    private boolean isWorkerMode;

    public interface OnTaskActionListener {
        void onToggleStatus(TaskModel task);
        void onDeleteTask(TaskModel task);
    }

    public TaskAdapter(List<TaskModel> taskList, OnTaskActionListener listener) {
        this(taskList, listener, false);
    }

    public TaskAdapter(List<TaskModel> taskList, OnTaskActionListener listener, boolean isWorkerMode) {
        this.taskList = taskList != null ? taskList : new ArrayList<>();
        this.fullList = new ArrayList<>(this.taskList);
        this.listener = listener;
        this.isWorkerMode = isWorkerMode;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task_card, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskModel task = taskList.get(position);

        holder.textTaskTitle.setText(task.getTitle() != null ? task.getTitle() : "Farm Task");
        holder.textPriority.setText(task.getPriority() != null ? task.getPriority() : "NORMAL");

        if ("HIGH".equalsIgnoreCase(task.getPriority())) {
            holder.textPriority.setTextColor(Color.parseColor("#DC2626"));
            holder.textPriority.setBackgroundColor(Color.parseColor("#FEE2E2"));
        } else if ("MEDIUM".equalsIgnoreCase(task.getPriority())) {
            holder.textPriority.setTextColor(Color.parseColor("#D97706"));
            holder.textPriority.setBackgroundColor(Color.parseColor("#FEF3C7"));
        } else {
            holder.textPriority.setTextColor(Color.parseColor("#16A34A"));
            holder.textPriority.setBackgroundColor(Color.parseColor("#DCFCE7"));
        }

        holder.textAssignedTo.setText("👤 Assigned: " + (task.getAssignedTo() != null ? task.getAssignedTo() : "Farmer") + "  •  🌱 " + (task.getFarmArea() != null ? task.getFarmArea() : "Crop Area"));

        if (task.getInstructions() != null && !task.getInstructions().trim().isEmpty()) {
            holder.textInstructions.setText("Instructions: " + task.getInstructions());
            holder.textInstructions.setVisibility(View.VISIBLE);
        } else {
            holder.textInstructions.setVisibility(View.GONE);
        }

        holder.textDueDate.setText("📅 Due: " + (task.getDueDate() != null ? task.getDueDate() : "No Due Date"));
        holder.textStatus.setText(task.getStatus() != null ? task.getStatus() : "PENDING");

        boolean isCompleted = "COMPLETED".equalsIgnoreCase(task.getStatus());

        if (isCompleted) {
            holder.textStatus.setTextColor(Color.parseColor("#16A34A"));
        } else if ("IN PROGRESS".equalsIgnoreCase(task.getStatus())) {
            holder.textStatus.setTextColor(Color.parseColor("#2563EB"));
        } else {
            holder.textStatus.setTextColor(Color.parseColor("#D97706"));
        }

        if (isWorkerMode) {
            if (holder.btnDeleteTask != null) holder.btnDeleteTask.setVisibility(View.GONE);

            if (holder.btnFinishTask != null) {
                holder.btnFinishTask.setVisibility(View.VISIBLE);
                if (isCompleted) {
                    holder.btnFinishTask.setText("✅ Completed");
                    holder.btnFinishTask.setBackgroundColor(Color.parseColor("#DCFCE7"));
                    holder.btnFinishTask.setTextColor(Color.parseColor("#16A34A"));
                } else {
                    holder.btnFinishTask.setText("Finish Task");
                    holder.btnFinishTask.setBackgroundColor(Color.parseColor("#2E7D32"));
                    holder.btnFinishTask.setTextColor(Color.WHITE);
                }

                holder.btnFinishTask.setOnClickListener(v -> {
                    if (isCompleted) {
                        Toast.makeText(v.getContext(), "Task is already completed!", Toast.LENGTH_SHORT).show();
                    } else {
                        task.setStatus("COMPLETED");
                        TaskRepository.getInstance().saveTasks();
                        notifyItemChanged(position);
                        Toast.makeText(v.getContext(), "✅ Task finished!", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onToggleStatus(task);
                    }
                });
            }

        } else {
            if (holder.btnFinishTask != null) holder.btnFinishTask.setVisibility(View.GONE);
            if (holder.btnDeleteTask != null) {
                holder.btnDeleteTask.setVisibility(View.VISIBLE);
                holder.btnDeleteTask.setOnClickListener(v -> {
                    if (listener != null) listener.onDeleteTask(task);
                });
            }
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateData(List<TaskModel> newList) {
        this.taskList = newList != null ? newList : new ArrayList<>();
        this.fullList = new ArrayList<>(this.taskList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        List<TaskModel> filtered = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            filtered.addAll(fullList);
        } else {
            String lower = query.toLowerCase().trim();
            for (TaskModel task : fullList) {
                if ((task.getTitle() != null && task.getTitle().toLowerCase().contains(lower)) ||
                    (task.getAssignedTo() != null && task.getAssignedTo().toLowerCase().contains(lower)) ||
                    (task.getFarmArea() != null && task.getFarmArea().toLowerCase().contains(lower))) {
                    filtered.add(task);
                }
            }
        }
        this.taskList = filtered;
        notifyDataSetChanged();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView textTaskTitle, textPriority, textAssignedTo, textInstructions, textDueDate, textStatus;
        MaterialButton btnDeleteTask, btnFinishTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textTaskTitle = itemView.findViewById(R.id.textTaskTitle);
            textPriority = itemView.findViewById(R.id.textPriority);
            textAssignedTo = itemView.findViewById(R.id.textAssignedTo);
            textInstructions = itemView.findViewById(R.id.textInstructions);
            textDueDate = itemView.findViewById(R.id.textDueDate);
            textStatus = itemView.findViewById(R.id.textStatus);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
            btnFinishTask = itemView.findViewById(R.id.btnFinishTask);
        }
    }
}
