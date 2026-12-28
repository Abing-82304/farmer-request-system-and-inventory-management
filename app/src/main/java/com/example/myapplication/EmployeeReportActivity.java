package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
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
    private ImageView imgReportPhotoPreview;
    private MaterialButton btnCaptureCamera, btnPickGallery;
    private ApiService apiService;

    private String capturedPhotoPath = null;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null && extras.get("data") instanceof Bitmap) {
                        Bitmap bitmap = (Bitmap) extras.get("data");
                        if (imgReportPhotoPreview != null) {
                            imgReportPhotoPreview.setImageBitmap(bitmap);
                            imgReportPhotoPreview.setVisibility(View.VISIBLE);
                        }
                        saveBitmapToCache(bitmap);
                        Toast.makeText(this, "📷 Camera photo captured!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        capturedPhotoPath = selectedImageUri.toString();
                        if (imgReportPhotoPreview != null) {
                            imgReportPhotoPreview.setImageURI(selectedImageUri);
                            imgReportPhotoPreview.setVisibility(View.VISIBLE);
                        }
                        Toast.makeText(this, "🖼️ Photo selected from gallery!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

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
        imgReportPhotoPreview = findViewById(R.id.imgReportPhotoPreview);
        btnCaptureCamera = findViewById(R.id.btnCaptureCamera);
        btnPickGallery = findViewById(R.id.btnPickGallery);
        MaterialButton btnSubmitReport = findViewById(R.id.btnSubmitReport);

        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://100.72.152.12:8000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        String[] reportTypes = new String[]{
                "Low Stock Report",
                "Incident Report",
                "Daily Work Activity Report"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, reportTypes);
        if (autoCompleteReportType != null) {
            autoCompleteReportType.setAdapter(adapter);
        }

        String currentDateTime = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());
        if (etReportDateTime != null) {
            etReportDateTime.setText(currentDateTime);
        }

        if (btnCaptureCamera != null) {
            btnCaptureCamera.setOnClickListener(v -> {
                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                cameraLauncher.launch(cameraIntent);
            });
        }

        if (btnPickGallery != null) {
            btnPickGallery.setOnClickListener(v -> {
                Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                galleryLauncher.launch(galleryIntent);
            });
        }

        if (btnSubmitReport != null) {
            btnSubmitReport.setOnClickListener(v -> submitReport());
        }
    }

    private void saveBitmapToCache(Bitmap bitmap) {
        try {
            File cacheDir = getCacheDir();
            File imageFile = new File(cacheDir, "report_photo_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
            fos.close();
            capturedPhotoPath = Uri.fromFile(imageFile).toString();
        } catch (Exception e) {
            e.printStackTrace();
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

        ReportModel newReport = new ReportModel(reportType, title, location, details, "Juan Dela Cruz", finalDateTime, capturedPhotoPath);

        ReportRepository.getInstance().addReport(newReport);

        if (apiService != null) {
            apiService.submitReport(newReport).enqueue(new Callback<ReportModel>() {
                @Override
                public void onResponse(Call<ReportModel> call, Response<ReportModel> response) {
                    Toast.makeText(EmployeeReportActivity.this, "✅ Report sent to server with photo proof!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onFailure(Call<ReportModel> call, Throwable t) {
                    Toast.makeText(EmployeeReportActivity.this, "✅ Report & photo saved locally!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            Toast.makeText(this, "✅ Report submitted with photo proof!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
