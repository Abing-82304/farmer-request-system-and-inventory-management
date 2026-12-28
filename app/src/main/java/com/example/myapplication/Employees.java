package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class Employees extends AppCompatActivity {

    private RecyclerView recyclerViewEmployees;
    private EmployeeAdapter adapter;
    private MaterialButton btnAddEmployee;
    private ImageButton menuButton;
    private ImageButton btnNotificationBell;
    private TextInputEditText etSearchEmployee;
    private TextView textTotalEmployeesCount, textActiveEmployeesCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employees);

        menuButton = findViewById(R.id.menuButton);
        btnNotificationBell = findViewById(R.id.btnNotificationBell);
        btnAddEmployee = findViewById(R.id.btnAddEmployee);
        etSearchEmployee = findViewById(R.id.etSearchEmployee);
        textTotalEmployeesCount = findViewById(R.id.textTotalEmployeesCount);
        textActiveEmployeesCount = findViewById(R.id.textActiveEmployeesCount);
        recyclerViewEmployees = findViewById(R.id.recyclerViewEmployees);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        if (btnNotificationBell != null) {
            btnNotificationBell.setOnClickListener(v -> showAbsenceNotificationsDialog());
        }

        if (btnAddEmployee != null) {
            btnAddEmployee.setOnClickListener(v -> {
                Intent intent = new Intent(Employees.this, AddEmployeeActivity.class);
                startActivity(intent);
            });
        }

        if (recyclerViewEmployees != null) {
            recyclerViewEmployees.setLayoutManager(new LinearLayoutManager(this));
            adapter = new EmployeeAdapter(EmployeeRepository.getInstance().getEmployees(), employee -> {
                Intent intent = new Intent(Employees.this, EmployeeProfileActivity.class);
                intent.putExtra(EmployeeProfileActivity.EXTRA_EMPLOYEE, employee);
                startActivity(intent);
            });
            recyclerViewEmployees.setAdapter(adapter);
        }

        if (etSearchEmployee != null) {
            etSearchEmployee.addTextChangedListener(new TextWatcher() {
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

        loadEmployeesData();
    }

    private void showAbsenceNotificationsDialog() {
        List<AbsenceModel> absences = AbsenceRepository.getInstance().getAbsences();
        if (absences.isEmpty()) {
            Toast.makeText(this, "🔔 No filed absence requests found", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < absences.size(); i++) {
            AbsenceModel abs = absences.get(i);
            sb.append(i + 1).append(". ").append(abs.getWorkerName()).append("\n")
              .append("   Type: ").append(abs.getAbsenceType()).append("\n")
              .append("   Date: ").append(abs.getAbsenceDate()).append("\n")
              .append("   Reason: ").append(abs.getReason()).append("\n")
              .append("   Submitted: ").append(abs.getSubmittedAt()).append("\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("🔔 Employee Absence Notifications (" + absences.size() + ")")
                .setMessage(sb.toString().trim())
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEmployeesData();
    }

    private void loadEmployeesData() {
        List<EmployeeModel> employees = EmployeeRepository.getInstance().getEmployees();
        if (adapter != null) {
            adapter.updateData(employees);
        }

        int total = employees.size();
        int active = 0;
        for (EmployeeModel emp : employees) {
            if ("Active".equalsIgnoreCase(emp.getStatus())) {
                active++;
            }
        }

        if (textTotalEmployeesCount != null) textTotalEmployeesCount.setText(String.valueOf(total));
        if (textActiveEmployeesCount != null) textActiveEmployeesCount.setText(String.valueOf(active));
    }
}
