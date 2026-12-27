package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class TaskManagerActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private RecyclerView recyclerViewTasks;
    private TaskAdapter adapter;
    private MaterialButton btnAssignTask;
    private ImageButton menuButton;
    private TextInputEditText etSearchTask;
    private TextView textTotalTasksCount, textPendingTasksCount, textCompletedTasksCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_task_manager);

        menuButton = findViewById(R.id.menuButton);
        btnAssignTask = findViewById(R.id.btnAssignTask);
        etSearchTask = findViewById(R.id.etSearchTask);
        textTotalTasksCount = findViewById(R.id.textTotalTasksCount);
        textPendingTasksCount = findViewById(R.id.textPendingTasksCount);
        textCompletedTasksCount = findViewById(R.id.textCompletedTasksCount);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        if (btnAssignTask != null) {
            btnAssignTask.setOnClickListener(v -> {
                Intent intent = new Intent(TaskManagerActivity.this, AddTaskActivity.class);
                startActivity(intent);
            });
        }

        if (recyclerViewTasks != null) {
            recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
            adapter = new TaskAdapter(TaskRepository.getInstance().getTasks(), this);
            recyclerViewTasks.setAdapter(adapter);
        }

        if (etSearchTask != null) {
            etSearchTask.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (adapter != null) {
                        adapter.filter(s.toString());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        loadTasksData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasksData();
    }

    private void loadTasksData() {
        List<TaskModel> tasks = TaskRepository.getInstance().getTasks();
        if (adapter != null) {
            adapter.updateData(tasks);
        }

        int total = tasks.size();
        int pending = 0;
        int completed = 0;

        for (TaskModel task : tasks) {
            if ("COMPLETED".equalsIgnoreCase(task.getStatus())) {
                completed++;
            } else {
                pending++;
            }
        }

        if (textTotalTasksCount != null) textTotalTasksCount.setText(String.valueOf(total));
        if (textPendingTasksCount != null) textPendingTasksCount.setText(String.valueOf(pending));
        if (textCompletedTasksCount != null) textCompletedTasksCount.setText(String.valueOf(completed));
    }

    @Override
    public void onToggleStatus(TaskModel task) {
        if ("COMPLETED".equalsIgnoreCase(task.getStatus())) {
            task.setStatus("PENDING");
        } else if ("PENDING".equalsIgnoreCase(task.getStatus())) {
            task.setStatus("IN PROGRESS");
        } else {
            task.setStatus("COMPLETED");
        }
        TaskRepository.getInstance().saveTasks();
        loadTasksData();
        Toast.makeText(this, "Task status set to: " + task.getStatus(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteTask(TaskModel task) {
        TaskRepository.getInstance().deleteTask(task);
        loadTasksData();
        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
    }
}
