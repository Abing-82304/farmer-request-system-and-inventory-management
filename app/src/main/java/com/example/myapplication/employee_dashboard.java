package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

public class employee_dashboard extends AppCompatActivity {

    private MaterialCardView cardResourceRequest;
    private MaterialCardView cardRecordActivity;
    private MaterialCardView cardMyProfile;
    private MaterialCardView cardMyTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_dashboard);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        ImageButton menuButton = findViewById(R.id.menuButton);
        if (menuButton != null) {
            menuButton.setOnClickListener(this::showSideNavigationMenu);
        }

        cardResourceRequest = findViewById(R.id.cardResourceRequest);
        cardRecordActivity = findViewById(R.id.cardRecordActivity);
        cardMyProfile = findViewById(R.id.cardMyProfile);
        cardMyTasks = findViewById(R.id.cardMyTasks);

        if (cardResourceRequest != null) {
            cardResourceRequest.setOnClickListener(v -> {
                Intent intent = new Intent(employee_dashboard.this, Employee_Request.class);
                startActivity(intent);
            });
        }

        if (cardRecordActivity != null) {
            cardRecordActivity.setOnClickListener(v -> {
                Intent intent = new Intent(employee_dashboard.this, EmployeeReportActivity.class);
                startActivity(intent);
            });
        }

        if (cardMyProfile != null) {
            cardMyProfile.setOnClickListener(v -> {
                EmployeeModel currentEmp = new EmployeeModel(101, "Juan Dela Cruz", "Senior Farmer", "Crop Area A", "Active", "juan_dela_cruz");
                Intent intent = new Intent(employee_dashboard.this, EmployeeProfileActivity.class);
                intent.putExtra(EmployeeProfileActivity.EXTRA_EMPLOYEE, currentEmp);
                startActivity(intent);
            });
        }

        if (cardMyTasks != null) {
            cardMyTasks.setOnClickListener(v -> {
                Intent intent = new Intent(employee_dashboard.this, EmployeeTasksActivity.class);
                startActivity(intent);
            });
        }

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, windowInsets) -> {
                    Insets systemBars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return windowInsets;
                }
        );
    }

    private void showSideNavigationMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenu().add(0, 1, 0, "👨‍🌾 Farmer Dashboard");
        popup.getMenu().add(0, 2, 1, "👤 My Profile & Attendance");
        popup.getMenu().add(0, 3, 2, "📋 My Tasks");
        popup.getMenu().add(0, 4, 3, "📦 Resource Requests");
        popup.getMenu().add(0, 5, 4, "🌱 Report Activity");
        popup.getMenu().add(0, 6, 5, "🚪 Logout Farmer");

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == 1) {
                // Already on Farmer Dashboard
            } else if (id == 2) {
                EmployeeModel currentEmp = new EmployeeModel(101, "Juan Dela Cruz", "Senior Farmer", "Crop Area A", "Active", "juan_dela_cruz");
                Intent intent = new Intent(this, EmployeeProfileActivity.class);
                intent.putExtra(EmployeeProfileActivity.EXTRA_EMPLOYEE, currentEmp);
                startActivity(intent);
            } else if (id == 3) {
                startActivity(new Intent(this, EmployeeTasksActivity.class));
            } else if (id == 4) {
                startActivity(new Intent(this, Employee_Request.class));
            } else if (id == 5) {
                startActivity(new Intent(this, EmployeeReportActivity.class));
            } else if (id == 6) {
                showLogoutConfirmationDialog();
            }
            return true;
        });
        popup.show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out of Farmer Account?")
                .setMessage("Are you sure you want to log out of FarMate?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    getSharedPreferences("farmate", MODE_PRIVATE).edit().clear().apply();
                    Intent intent = new Intent(employee_dashboard.this, main_ui.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
