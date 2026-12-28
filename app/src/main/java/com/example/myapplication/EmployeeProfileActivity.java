package com.example.myapplication;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EmployeeProfileActivity extends AppCompatActivity {

    public static final String EXTRA_EMPLOYEE = "extra_employee";

    private ImageButton menuButton;
    private TextView tvProfileName, tvProfileRole;
    private TextView tvDetailUsername, tvDetailRole, tvDetailArea;

    // Attendance Clock In / Out
    private TextView tvClockStatus, tvClockTimeLog;
    private MaterialButton btnClockInOut;
    private boolean isClockedIn = false;

    // Absence Form
    private AutoCompleteTextView spinnerAbsenceType;
    private TextInputEditText etAbsenceDate, etAbsenceReason;
    private MaterialButton btnSubmitAbsence;
    private LinearLayout layoutFiledAbsencesContainer;

    private EmployeeModel employee;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee_profile);

        menuButton = findViewById(R.id.menuButton);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileRole = findViewById(R.id.tvProfileRole);
        tvDetailUsername = findViewById(R.id.tvDetailUsername);
        tvDetailRole = findViewById(R.id.tvDetailRole);
        tvDetailArea = findViewById(R.id.tvDetailArea);

        tvClockStatus = findViewById(R.id.tvClockStatus);
        tvClockTimeLog = findViewById(R.id.tvClockTimeLog);
        btnClockInOut = findViewById(R.id.btnClockInOut);

        spinnerAbsenceType = findViewById(R.id.spinnerAbsenceType);
        etAbsenceDate = findViewById(R.id.etAbsenceDate);
        etAbsenceReason = findViewById(R.id.etAbsenceReason);
        btnSubmitAbsence = findViewById(R.id.btnSubmitAbsence);
        layoutFiledAbsencesContainer = findViewById(R.id.layoutFiledAbsencesContainer);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        employee = (EmployeeModel) getIntent().getSerializableExtra(EXTRA_EMPLOYEE);
        if (employee != null) {
            displayProfile(employee);
        }

        // Setup Clock In / Clock Out
        if (btnClockInOut != null) {
            btnClockInOut.setOnClickListener(v -> handleClockInOut());
        }

        // Setup Absence Reason Dropdown
        if (spinnerAbsenceType != null) {
            String[] absenceTypes = {"Sick Leave", "Emergency Leave", "Personal Matter", "Medical Appointment", "Vacation Leave"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, absenceTypes);
            spinnerAbsenceType.setAdapter(adapter);
        }

        // Setup DatePicker for Absence Date
        if (etAbsenceDate != null) {
            etAbsenceDate.setOnClickListener(v -> showDatePicker());
        }

        // Setup Submit Absence Request
        if (btnSubmitAbsence != null) {
            btnSubmitAbsence.setOnClickListener(v -> submitAbsenceRequest());
        }

        renderFiledAbsences();
    }

    private void displayProfile(EmployeeModel emp) {
        if (tvProfileName != null) tvProfileName.setText(emp.getName());
        if (tvProfileRole != null) tvProfileRole.setText(emp.getRole() + "  •  " + emp.getFarmArea());

        if (tvDetailUsername != null) tvDetailUsername.setText("Username: " + emp.getUsername());
        if (tvDetailRole != null) tvDetailRole.setText("Role: " + emp.getRole());
        if (tvDetailArea != null) tvDetailArea.setText("Assigned Farm Area: " + emp.getFarmArea());
    }

    private void renderFiledAbsences() {
        if (layoutFiledAbsencesContainer == null) return;
        layoutFiledAbsencesContainer.removeAllViews();

        String name = employee != null ? employee.getName() : "Juan Dela Cruz";
        List<AbsenceModel> list = AbsenceRepository.getInstance().getAbsencesForWorker(name);

        if (list.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No absence requests filed yet.");
            tvEmpty.setTextColor(Color.parseColor("#9CA3AF"));
            tvEmpty.setPadding(16, 16, 16, 16);
            layoutFiledAbsencesContainer.addView(tvEmpty);
            return;
        }

        for (AbsenceModel abs : list) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 16);
            card.setLayoutParams(params);
            card.setRadius(28);
            card.setCardElevation(4);
            card.setStrokeColor(Color.parseColor("#E5E7EB"));
            card.setStrokeWidth(2);
            card.setCardBackgroundColor(Color.WHITE);

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setPadding(24, 24, 24, 24);

            TextView tvTitle = new TextView(this);
            tvTitle.setText("📋 " + abs.getAbsenceType() + "  •  " + abs.getAbsenceDate());
            tvTitle.setTextSize(15);
            tvTitle.setTypeface(null, Typeface.BOLD);
            tvTitle.setTextColor(Color.parseColor("#1F2937"));
            inner.addView(tvTitle);

            TextView tvReason = new TextView(this);
            tvReason.setText("Reason: " + abs.getReason());
            tvReason.setTextSize(13);
            tvReason.setTextColor(Color.parseColor("#4B5563"));
            tvReason.setPadding(0, 8, 0, 8);
            inner.addView(tvReason);

            TextView tvSub = new TextView(this);
            tvSub.setText("Submitted: " + abs.getSubmittedAt() + "  •  Status: " + abs.getStatus());
            tvSub.setTextSize(12);
            tvSub.setTextColor(Color.parseColor("#16A34A"));
            inner.addView(tvSub);

            card.addView(inner);
            layoutFiledAbsencesContainer.addView(card);
        }
    }

    private void handleClockInOut() {
        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        String currentDate = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());

        if (!isClockedIn) {
            isClockedIn = true;
            if (tvClockStatus != null) {
                tvClockStatus.setText("🟢 CLOCKED IN AT " + currentTime);
                tvClockStatus.setTextColor(Color.parseColor("#1B5E20"));
            }
            if (tvClockTimeLog != null) {
                tvClockTimeLog.setText("Shift Started: " + currentDate + " • " + currentTime);
            }
            if (btnClockInOut != null) {
                btnClockInOut.setText("🔴 CLOCK OUT");
                btnClockInOut.setBackgroundColor(Color.parseColor("#DC2626"));
            }
            Toast.makeText(this, "✅ Clocked In successfully at " + currentTime, Toast.LENGTH_SHORT).show();
        } else {
            isClockedIn = false;
            if (tvClockStatus != null) {
                tvClockStatus.setText("⏰ CLOCKED OUT AT " + currentTime);
                tvClockStatus.setTextColor(Color.parseColor("#6B7280"));
            }
            if (tvClockTimeLog != null) {
                tvClockTimeLog.setText("Shift Ended: " + currentDate + " • " + currentTime);
            }
            if (btnClockInOut != null) {
                btnClockInOut.setText("🟢 CLOCK IN");
                btnClockInOut.setBackgroundColor(Color.parseColor("#1B5E20"));
            }
            Toast.makeText(this, "✅ Clocked Out successfully at " + currentTime, Toast.LENGTH_SHORT).show();
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                    if (etAbsenceDate != null) etAbsenceDate.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void submitAbsenceRequest() {
        String type = spinnerAbsenceType != null ? spinnerAbsenceType.getText().toString() : "Sick Leave";
        String date = etAbsenceDate != null ? etAbsenceDate.getText().toString().trim() : "";
        String reason = etAbsenceReason != null ? etAbsenceReason.getText().toString().trim() : "";

        if (date.isEmpty()) {
            Toast.makeText(this, "Please select an absence date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (reason.isEmpty()) {
            Toast.makeText(this, "Please enter a reason for your absence", Toast.LENGTH_SHORT).show();
            return;
        }

        String workerName = employee != null ? employee.getName() : "Juan Dela Cruz";
        String currentDateTime = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());

        AbsenceModel absenceModel = new AbsenceModel(workerName, type, date, reason, currentDateTime);
        AbsenceRepository.getInstance().addAbsence(absenceModel);

        ReportModel absenceReport = new ReportModel("Incident Report", "Absence Request: " + type, "Date: " + date, "Reason: " + reason, workerName, currentDateTime);
        ReportRepository.getInstance().addReport(absenceReport);

        renderFiledAbsences();

        new AlertDialog.Builder(this)
                .setTitle("Absence Request Submitted")
                .setMessage("Your " + type + " for " + date + " has been submitted to farm management for approval.")
                .setPositiveButton("OK", (dialog, which) -> {
                    if (etAbsenceDate != null) etAbsenceDate.setText("");
                    if (etAbsenceReason != null) etAbsenceReason.setText("");
                })
                .show();
    }
}
