package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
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
    private TextInputEditText etSearchEmployee;
    private TextView textTotalEmployeesCount, textActiveEmployeesCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employees);

        menuButton = findViewById(R.id.menuButton);
        btnAddEmployee = findViewById(R.id.btnAddEmployee);
        etSearchEmployee = findViewById(R.id.etSearchEmployee);
        textTotalEmployeesCount = findViewById(R.id.textTotalEmployeesCount);
        textActiveEmployeesCount = findViewById(R.id.textActiveEmployeesCount);
        recyclerViewEmployees = findViewById(R.id.recyclerViewEmployees);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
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
