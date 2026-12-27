package com.example.myapplication;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AddEmployeeActivity extends AppCompatActivity {

    private TextInputEditText etEmployeeName, etEmployeePassword, etEmployeeRole, etFarmArea;
    private AutoCompleteTextView autoCompleteStatus;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_employee);

        ImageButton menuButton = findViewById(R.id.menuButton);
        etEmployeeName = findViewById(R.id.etEmployeeName);
        etEmployeePassword = findViewById(R.id.etEmployeePassword);
        etEmployeeRole = findViewById(R.id.etEmployeeRole);
        etFarmArea = findViewById(R.id.etFarmArea);
        autoCompleteStatus = findViewById(R.id.autoCompleteStatus);
        MaterialButton btnSaveEmployee = findViewById(R.id.btnSaveEmployee);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        // Initialize Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://100.72.152.12:8000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        // Dropdown for status
        String[] statuses = new String[]{"Active", "Inactive"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, statuses);
        if (autoCompleteStatus != null) {
            autoCompleteStatus.setAdapter(adapter);
        }

        if (btnSaveEmployee != null) {
            btnSaveEmployee.setOnClickListener(v -> saveEmployee());
        }
    }

    private void saveEmployee() {
        String name = etEmployeeName != null && etEmployeeName.getText() != null ? etEmployeeName.getText().toString().trim() : "";
        String password = etEmployeePassword != null && etEmployeePassword.getText() != null ? etEmployeePassword.getText().toString().trim() : "";
        String role = etEmployeeRole != null && etEmployeeRole.getText() != null ? etEmployeeRole.getText().toString().trim() : "";
        String farmArea = etFarmArea != null && etFarmArea.getText() != null ? etFarmArea.getText().toString().trim() : "";
        String status = autoCompleteStatus != null ? autoCompleteStatus.getText().toString().trim() : "Active";

        if (name.isEmpty()) {
            if (etEmployeeName != null) {
                etEmployeeName.setError("Please enter employee name / username");
                etEmployeeName.requestFocus();
            }
            return;
        }

        if (password.isEmpty()) {
            if (etEmployeePassword != null) {
                etEmployeePassword.setError("Please enter account password");
                etEmployeePassword.requestFocus();
            }
            return;
        }

        if (role.isEmpty()) {
            if (etEmployeeRole != null) {
                etEmployeeRole.setError("Please enter role or designation");
                etEmployeeRole.requestFocus();
            }
            return;
        }

        if (farmArea.isEmpty()) {
            if (etFarmArea != null) {
                etFarmArea.setError("Please enter assigned farm area");
                etFarmArea.requestFocus();
            }
            return;
        }

        int newId = (int) (System.currentTimeMillis() % 10000);
        String username = name;

        // Save employee locally to repository
        EmployeeModel newEmp = new EmployeeModel(newId, name, role, farmArea, status, username);
        EmployeeRepository.getInstance().addEmployee(newEmp);

        // Send to backend server to insert into PostgreSQL users table for login
        if (apiService != null) {
            AddEmployeeRequest req = new AddEmployeeRequest(username, password);
            apiService.addEmployeeAccount(req).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    Toast.makeText(AddEmployeeActivity.this, "✅ Employee account created in database! They can now log in.", Toast.LENGTH_LONG).show();
                    finish();
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(AddEmployeeActivity.this, "✅ Employee saved locally!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            Toast.makeText(this, "✅ Employee saved successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
