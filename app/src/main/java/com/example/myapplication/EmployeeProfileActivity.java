package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class EmployeeProfileActivity extends AppCompatActivity {

    public static final String EXTRA_EMPLOYEE = "extra_employee";

    private ImageButton menuButton;
    private TextView tvProfileName, tvProfileRole, tvProfileStatus;
    private TextView tvDetailUsername, tvDetailRole, tvDetailArea, tvDetailStatus;
    private MaterialButton btnToggleStatus;
    private MaterialButton btnDeleteEmployee;

    private EmployeeModel employee;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_profile);

        menuButton = findViewById(R.id.menuButton);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileRole = findViewById(R.id.tvProfileRole);
        tvProfileStatus = findViewById(R.id.tvProfileStatus);
        tvDetailUsername = findViewById(R.id.tvDetailUsername);
        tvDetailRole = findViewById(R.id.tvDetailRole);
        tvDetailArea = findViewById(R.id.tvDetailArea);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        btnToggleStatus = findViewById(R.id.btnToggleStatus);
        btnDeleteEmployee = findViewById(R.id.btnDeleteEmployee);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        employee = (EmployeeModel) getIntent().getSerializableExtra(EXTRA_EMPLOYEE);
        if (employee != null) {
            displayProfile(employee);
        }

        if (btnToggleStatus != null) {
            btnToggleStatus.setOnClickListener(v -> toggleStatus());
        }

        if (btnDeleteEmployee != null) {
            btnDeleteEmployee.setOnClickListener(v -> deleteEmployeeAccount());
        }
    }

    private void displayProfile(EmployeeModel emp) {
        if (tvProfileName != null) tvProfileName.setText(emp.getName());
        if (tvProfileRole != null) tvProfileRole.setText(emp.getRole() + "  •  " + emp.getFarmArea());
        if (tvProfileStatus != null) {
            tvProfileStatus.setText(emp.getStatus().toUpperCase());
            if ("Active".equalsIgnoreCase(emp.getStatus())) {
                tvProfileStatus.setTextColor(Color.parseColor("#1A8A29"));
            } else {
                tvProfileStatus.setTextColor(Color.parseColor("#F59E0B"));
            }
        }

        if (tvDetailUsername != null) tvDetailUsername.setText("Username: " + emp.getUsername());
        if (tvDetailRole != null) tvDetailRole.setText("Role: " + emp.getRole());
        if (tvDetailArea != null) tvDetailArea.setText("Assigned Farm Area: " + emp.getFarmArea());
        if (tvDetailStatus != null) tvDetailStatus.setText("Status: " + emp.getStatus());
    }

    private void toggleStatus() {
        if (employee == null) return;
        String newStatus = "Active".equalsIgnoreCase(employee.getStatus()) ? "Inactive" : "Active";
        employee.setStatus(newStatus);
        EmployeeRepository.getInstance().saveEmployees();
        displayProfile(employee);
        Toast.makeText(this, "✅ Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
    }

    private void deleteEmployeeAccount() {
        if (employee == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Delete Employee Account?")
                .setMessage("Are you sure you want to permanently delete " + employee.getName() + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    EmployeeRepository.getInstance().deleteEmployee(employee);
                    Toast.makeText(this, "✅ Employee account deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
