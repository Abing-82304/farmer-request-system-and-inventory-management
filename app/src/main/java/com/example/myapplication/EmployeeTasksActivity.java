package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
            adapter = new TaskAdapter(TaskRepository.getInstance().getTasks(), this, true);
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
        if (adapter != null) {
            adapter.updateData(TaskRepository.getInstance().getTasks());
        }
    }

    @Override
    public void onDeleteTask(TaskModel task) {
        // Deleting tasks is restricted to Admin
    }
}
