package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EmployeeTasksActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private RecyclerView recyclerViewEmployeeTasks;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_tasks);

        ImageButton menuButton = findViewById(R.id.menuButton);
        recyclerViewEmployeeTasks = findViewById(R.id.recyclerViewEmployeeTasks);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        if (recyclerViewEmployeeTasks != null) {
            recyclerViewEmployeeTasks.setLayoutManager(new LinearLayoutManager(this));
            adapter = new TaskAdapter(TaskRepository.getInstance().getTasks(), this);
            recyclerViewEmployeeTasks.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.updateData(TaskRepository.getInstance().getTasks());
        }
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
        if (adapter != null) {
            adapter.updateData(TaskRepository.getInstance().getTasks());
        }
        Toast.makeText(this, "Task status set to: " + task.getStatus(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteTask(TaskModel task) {
        TaskRepository.getInstance().deleteTask(task);
        if (adapter != null) {
            adapter.updateData(TaskRepository.getInstance().getTasks());
        }
        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
    }
}
