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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EmployeeReportActivity extends AppCompatActivity {

    private ImageButton menuButton;
    private AutoCompleteTextView autoCompleteReportType;
    private TextInputEditText etReportTitle, etReportLocation, etReportDetails, etReportDateTime;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_report);

        menuButton = findViewById(R.id.menuButton);
        autoCompleteReportType = findViewById(R.id.autoCompleteReportType);
        etReportTitle = findViewById(R.id.etReportTitle);
        etReportLocation = findViewById(R.id.etReportLocation);
        etReportDetails = findViewById(R.id.etReportDetails);
        etReportDateTime = findViewById(R.id.etReportDateTime);
        MaterialButton btnSubmitReport = findViewById(R.id.btnSubmitReport);

        // Back button
        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        // Initialize Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://100.72.152.12:8000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        // Setup dropdown adapter for report types
        String[] reportTypes = new String[]{
                "Low Stock Report",
                "Incident Report",
                "Daily Work Activity Report"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, reportTypes);
        if (autoCompleteReportType != null) {
            autoCompleteReportType.setAdapter(adapter);
        }

        // Pre-fill optional date time input with current date & time
        String currentDateTime = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());
        if (etReportDateTime != null) {
            etReportDateTime.setText(currentDateTime);
        }

        // Submit button click listener
        if (btnSubmitReport != null) {
            btnSubmitReport.setOnClickListener(v -> submitReport());
        }
    }

    private void submitReport() {
        String reportType = autoCompleteReportType != null ? autoCompleteReportType.getText().toString().trim() : "Low Stock Report";
        String title = etReportTitle != null && etReportTitle.getText() != null ? etReportTitle.getText().toString().trim() : "";
        String location = etReportLocation != null && etReportLocation.getText() != null ? etReportLocation.getText().toString().trim() : "";
        String details = etReportDetails != null && etReportDetails.getText() != null ? etReportDetails.getText().toString().trim() : "";
        String customDateTime = etReportDateTime != null && etReportDateTime.getText() != null ? etReportDateTime.getText().toString().trim() : "";

        if (title.isEmpty()) {
            if (etReportTitle != null) {
                etReportTitle.setError("Please enter report title or item name");
                etReportTitle.requestFocus();
            }
            return;
        }

        if (location.isEmpty()) {
            if (etReportLocation != null) {
                etReportLocation.setError("Please enter farm location");
                etReportLocation.requestFocus();
            }
            return;
        }

        if (details.isEmpty()) {
            if (etReportDetails != null) {
                etReportDetails.setError("Please provide explanation / details");
                etReportDetails.requestFocus();
            }
            return;
        }

        String finalDateTime = !customDateTime.isEmpty() ? customDateTime : new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());

        // Create Report Model
        ReportModel newReport = new ReportModel(reportType, title, location, details, "Juan Dela Cruz", finalDateTime);

        // Save locally to repository as well for immediate offline/local fallback
        ReportRepository.getInstance().addReport(newReport);

        // Send to backend server via Retrofit API
        if (apiService != null) {
            apiService.submitReport(newReport).enqueue(new Callback<ReportModel>() {
                @Override
                public void onResponse(Call<ReportModel> call, Response<ReportModel> response) {
                    Toast.makeText(EmployeeReportActivity.this, "✅ Report sent to server successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onFailure(Call<ReportModel> call, Throwable t) {
                    // Even if network fails, saved locally
                    Toast.makeText(EmployeeReportActivity.this, "✅ Report saved locally!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            Toast.makeText(this, "✅ Report submitted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
