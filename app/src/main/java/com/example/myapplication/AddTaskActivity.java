package com.example.myapplication;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private TextInputEditText etTaskTitle, etTaskLocation, etDueDate, etInstructions;
    private AutoCompleteTextView autoCompleteWorker, autoCompletePriority;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_task);

        ImageButton menuButton = findViewById(R.id.menuButton);
        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskLocation = findViewById(R.id.etTaskLocation);
        etDueDate = findViewById(R.id.etDueDate);
        etInstructions = findViewById(R.id.etInstructions);
        autoCompleteWorker = findViewById(R.id.autoCompleteWorker);
        autoCompletePriority = findViewById(R.id.autoCompletePriority);
        MaterialButton btnSaveTask = findViewById(R.id.btnSaveTask);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        // Setup worker names dropdown from EmployeeRepository
        List<EmployeeModel> employees = EmployeeRepository.getInstance().getEmployees();
        List<String> workerNames = new ArrayList<>();
        for (EmployeeModel emp : employees) {
            workerNames.add(emp.getName());
        }
        if (workerNames.isEmpty()) {
            workerNames.add("Juan Dela Cruz");
            workerNames.add("Rimuru Tempest");
        }
        ArrayAdapter<String> workerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, workerNames);
        if (autoCompleteWorker != null) {
            autoCompleteWorker.setAdapter(workerAdapter);
            autoCompleteWorker.setText(workerNames.get(0), false);
        }

        // Setup Priority dropdown
        String[] priorities = new String[]{"HIGH", "MEDIUM", "LOW"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, priorities);
        if (autoCompletePriority != null) {
            autoCompletePriority.setAdapter(priorityAdapter);
        }

        // Due date picker
        String currentDate = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());
        if (etDueDate != null) {
            etDueDate.setText(currentDate);
            etDueDate.setOnClickListener(v -> showDatePicker());
        }

        if (btnSaveTask != null) {
            btnSaveTask.setOnClickListener(v -> saveTask());
        }
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            c.set(y, m, d);
            String formatted = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(c.getTime());
            if (etDueDate != null) etDueDate.setText(formatted);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTask() {
        String title = etTaskTitle != null && etTaskTitle.getText() != null ? etTaskTitle.getText().toString().trim() : "";
        String worker = autoCompleteWorker != null ? autoCompleteWorker.getText().toString().trim() : "Juan Dela Cruz";
        String location = etTaskLocation != null && etTaskLocation.getText() != null ? etTaskLocation.getText().toString().trim() : "";
        String priority = autoCompletePriority != null ? autoCompletePriority.getText().toString().trim() : "HIGH";
        String dueDate = etDueDate != null && etDueDate.getText() != null ? etDueDate.getText().toString().trim() : "";
        String instructions = etInstructions != null && etInstructions.getText() != null ? etInstructions.getText().toString().trim() : "";

        if (title.isEmpty()) {
            if (etTaskTitle != null) {
                etTaskTitle.setError("Please enter task title");
                etTaskTitle.requestFocus();
            }
            return;
        }

        if (location.isEmpty()) {
            if (etTaskLocation != null) {
                etTaskLocation.setError("Please enter farm location");
                etTaskLocation.requestFocus();
            }
            return;
        }

        int newId = (int) (System.currentTimeMillis() % 10000);
        TaskModel newTask = new TaskModel(newId, title, worker, location, dueDate, priority, "PENDING", instructions);
        TaskRepository.getInstance().addTask(newTask);

        Toast.makeText(this, "✅ Task assigned successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
