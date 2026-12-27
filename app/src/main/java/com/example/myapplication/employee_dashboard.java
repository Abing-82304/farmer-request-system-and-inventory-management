package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

public class employee_dashboard extends AppCompatActivity {

    MaterialCardView cardResourceRequest;
    MaterialCardView cardRecordActivity;
    MaterialCardView cardMyProfile;
    MaterialCardView cardMyTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_dashboard);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        cardResourceRequest = findViewById(R.id.cardResourceRequest);
        cardRecordActivity = findViewById(R.id.cardRecordActivity);
        cardMyProfile = findViewById(R.id.cardMyProfile);
        cardMyTasks = findViewById(R.id.cardMyTasks);

        cardResourceRequest.setOnClickListener(v -> {
            Intent intent = new Intent(employee_dashboard.this, Employee_Request.class);
            startActivity(intent);
        });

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

        // Handle system bars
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
}
