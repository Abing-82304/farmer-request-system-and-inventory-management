package com.example.myapplication;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class activities extends AppCompatActivity {

    private ImageButton menuButton;
    private TextInputEditText etSearchEmployee;
    private ChipGroup chipGroupFilters;

    private LinearLayout sectionLowStock, sectionDailyActivity, sectionIncidents;
    private LinearLayout containerLowStockCards, containerDailyCards, containerIncidentCards;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activities);

        menuButton = findViewById(R.id.menuButton);
        etSearchEmployee = findViewById(R.id.etSearchEmployee);
        chipGroupFilters = findViewById(R.id.chipGroupFilters);

        sectionLowStock = findViewById(R.id.sectionLowStock);
        sectionDailyActivity = findViewById(R.id.sectionDailyActivity);
        sectionIncidents = findViewById(R.id.sectionIncidents);

        containerLowStockCards = findViewById(R.id.containerLowStockCards);
        containerDailyCards = findViewById(R.id.containerDailyCards);
        containerIncidentCards = findViewById(R.id.containerIncidentCards);

        // Back navigation
        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        // Load reports from repository
        loadReports();

        // Chip Filter listeners
        if (chipGroupFilters != null) {
            chipGroupFilters.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.chipAll) {
                    showAllSections(true, true, true);
                } else if (checkedId == R.id.chipLowStock) {
                    showAllSections(true, false, false);
                } else if (checkedId == R.id.chipDaily) {
                    showAllSections(false, true, false);
                } else if (checkedId == R.id.chipIncidents) {
                    showAllSections(false, false, true);
                }
            });
        }

        // Search filter
        if (etSearchEmployee != null) {
            etSearchEmployee.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterReports(s.toString().trim().toLowerCase());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh reports whenever coming back to this screen
        loadReports();
    }

    private void showAllSections(boolean lowStock, boolean daily, boolean incidents) {
        if (sectionLowStock != null) sectionLowStock.setVisibility(lowStock ? View.VISIBLE : View.GONE);
        if (sectionDailyActivity != null) sectionDailyActivity.setVisibility(daily ? View.VISIBLE : View.GONE);
        if (sectionIncidents != null) sectionIncidents.setVisibility(incidents ? View.VISIBLE : View.GONE);
    }

    private void loadReports() {
        List<ReportModel> reports = ReportRepository.getInstance().getReports();

        if (containerLowStockCards != null) containerLowStockCards.removeAllViews();
        if (containerDailyCards != null) containerDailyCards.removeAllViews();
        if (containerIncidentCards != null) containerIncidentCards.removeAllViews();

        boolean hasLowStock = false;
        boolean hasDaily = false;
        boolean hasIncidents = false;

        for (ReportModel report : reports) {
            String type = report.getReportType() != null ? report.getReportType() : "";
            if (type.contains("Low Stock")) {
                hasLowStock = true;
                addLowStockCard(report.getTitle(), report.getLocation(), report.getDetails(), report.getWorkerName(), report.getDateTime());
            } else if (type.contains("Daily") || type.contains("Activity")) {
                hasDaily = true;
                addDailyActivityCard(report.getWorkerName(), report.getTitle(), report.getLocation(), report.getDetails(), report.getDateTime());
            } else if (type.contains("Incident")) {
                hasIncidents = true;
                addIncidentCard(report.getTitle(), report.getWorkerName(), report.getLocation(), report.getDetails(), report.getDateTime());
            }
        }

        if (!hasLowStock && containerLowStockCards != null) {
            addEmptyStateCard(containerLowStockCards, "No low stock reports submitted.");
        }
        if (!hasDaily && containerDailyCards != null) {
            addEmptyStateCard(containerDailyCards, "No daily work activity reports submitted.");
        }
        if (!hasIncidents && containerIncidentCards != null) {
            addEmptyStateCard(containerIncidentCards, "No incident reports submitted.");
        }
    }

    private void addLowStockCard(String itemName, String location, String details, String worker, String dateTime) {
        if (containerLowStockCards == null) return;
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 12);
        card.setLayoutParams(params);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(12 * getResources().getDisplayMetrics().density);
        card.setElevation(2 * getResources().getDisplayMetrics().density);
        card.setStrokeWidth((int)(1 * getResources().getDisplayMetrics().density));
        card.setStrokeColor(Color.parseColor("#FCA5A5"));

        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.VERTICAL);
        innerLayout.setPadding(16, 16, 16, 16);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvName = new TextView(this);
        tvName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvName.setText(itemName);
        tvName.setTextColor(Color.parseColor("#1F2937"));
        tvName.setTextSize(16);
        tvName.setTypeface(null, Typeface.BOLD);

        TextView tvStatus = new TextView(this);
        tvStatus.setText("LOW STOCK");
        tvStatus.setTextColor(Color.parseColor("#DC2626"));
        tvStatus.setTextSize(12);
        tvStatus.setTypeface(null, Typeface.BOLD);

        topRow.addView(tvName);
        topRow.addView(tvStatus);
        innerLayout.addView(topRow);

        TextView tvReporter = new TextView(this);
        tvReporter.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvReporter.setPadding(0, 6, 0, 0);
        tvReporter.setText("Submitted by: " + worker + "  •  Location: " + location);
        tvReporter.setTextColor(Color.parseColor("#4B5563"));
        tvReporter.setTextSize(13);
        innerLayout.addView(tvReporter);

        TextView tvDetails = new TextView(this);
        tvDetails.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvDetails.setPadding(0, 4, 0, 0);
        tvDetails.setText("Explanation: " + details);
        tvDetails.setTextColor(Color.parseColor("#374151"));
        tvDetails.setTextSize(13);
        tvDetails.setTypeface(null, Typeface.ITALIC);
        innerLayout.addView(tvDetails);

        TextView tvDate = new TextView(this);
        tvDate.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvDate.setPadding(0, 4, 0, 0);
        tvDate.setText("📅 " + dateTime);
        tvDate.setTextColor(Color.parseColor("#9CA3AF"));
        tvDate.setTextSize(12);
        innerLayout.addView(tvDate);

        card.addView(innerLayout);
        containerLowStockCards.addView(card);
    }

    private void addDailyActivityCard(String worker, String activity, String location, String details, String dateTime) {
        if (containerDailyCards == null) return;
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 12);
        card.setLayoutParams(params);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(12 * getResources().getDisplayMetrics().density);
        card.setElevation(2 * getResources().getDisplayMetrics().density);

        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.VERTICAL);
        innerLayout.setPadding(16, 16, 16, 16);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvWorker = new TextView(this);
        tvWorker.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvWorker.setText("👤 " + worker);
        tvWorker.setTextColor(Color.parseColor("#1F2937"));
        tvWorker.setTextSize(16);
        tvWorker.setTypeface(null, Typeface.BOLD);

        TextView tvStatus = new TextView(this);
        tvStatus.setText("COMPLETED");
        tvStatus.setTextColor(Color.parseColor("#1A8A29"));
        tvStatus.setTextSize(12);
        tvStatus.setTypeface(null, Typeface.BOLD);

        topRow.addView(tvWorker);
        topRow.addView(tvStatus);
        innerLayout.addView(topRow);

        TextView tvActivity = new TextView(this);
        tvActivity.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvActivity.setPadding(0, 6, 0, 0);
        tvActivity.setText("Activity: " + activity + "  •  Location: " + location);
        tvActivity.setTextColor(Color.parseColor("#4B5563"));
        tvActivity.setTextSize(13);
        innerLayout.addView(tvActivity);

        TextView tvDetails = new TextView(this);
        tvDetails.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvDetails.setPadding(0, 4, 0, 0);
        tvDetails.setText("Explanation: " + details);
        tvDetails.setTextColor(Color.parseColor("#374151"));
        tvDetails.setTextSize(13);
        tvDetails.setTypeface(null, Typeface.ITALIC);
        innerLayout.addView(tvDetails);

        TextView tvDate = new TextView(this);
        tvDate.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvDate.setPadding(0, 4, 0, 0);
        tvDate.setText("📅 " + dateTime);
        tvDate.setTextColor(Color.parseColor("#9CA3AF"));
        tvDate.setTextSize(12);
        innerLayout.addView(tvDate);

        card.addView(innerLayout);
        containerDailyCards.addView(card);
    }

    private void addIncidentCard(String title, String reporter, String location, String details, String dateTime) {
        if (containerIncidentCards == null) return;
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 12);
        card.setLayoutParams(params);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(12 * getResources().getDisplayMetrics().density);
        card.setElevation(2 * getResources().getDisplayMetrics().density);
        card.setStrokeWidth((int)(1 * getResources().getDisplayMetrics().density));
        card.setStrokeColor(Color.parseColor("#FDE68A"));

        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.VERTICAL);
        innerLayout.setPadding(16, 16, 16, 16);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvTitle.setText(title);
        tvTitle.setTextColor(Color.parseColor("#1F2937"));
        tvTitle.setTextSize(16);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvUrgency = new TextView(this);
        tvUrgency.setText("INCIDENT");
        tvUrgency.setTextColor(Color.parseColor("#D97706"));
        tvUrgency.setTextSize(12);
        tvUrgency.setTypeface(null, Typeface.BOLD);

        topRow.addView(tvTitle);
        topRow.addView(tvUrgency);
        innerLayout.addView(topRow);

        TextView tvReporter = new TextView(this);
        tvReporter.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvReporter.setPadding(0, 6, 0, 0);
        tvReporter.setText("Reported by: " + reporter + "  •  Location: " + location);
        tvReporter.setTextColor(Color.parseColor("#4B5563"));
        tvReporter.setTextSize(13);
        innerLayout.addView(tvReporter);

        TextView tvDetails = new TextView(this);
        tvDetails.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvDetails.setPadding(0, 4, 0, 0);
        tvDetails.setText("Explanation: " + details);
        tvDetails.setTextColor(Color.parseColor("#374151"));
        tvDetails.setTextSize(13);
        tvDetails.setTypeface(null, Typeface.ITALIC);
        innerLayout.addView(tvDetails);

        TextView tvDate = new TextView(this);
        tvDate.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvDate.setPadding(0, 4, 0, 0);
        tvDate.setText("📅 " + dateTime);
        tvDate.setTextColor(Color.parseColor("#9CA3AF"));
        tvDate.setTextSize(12);
        innerLayout.addView(tvDate);

        card.addView(innerLayout);
        containerIncidentCards.addView(card);
    }

    private void addEmptyStateCard(LinearLayout container, String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(Color.parseColor("#6B7280"));
        tv.setTextSize(14);
        tv.setPadding(16, 16, 16, 16);
        container.addView(tv);
    }

    private void filterReports(String query) {
        // Filter logic can be added if needed
    }
}
