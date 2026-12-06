package com.example.myapplication;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportRepository {
    private static ReportRepository instance;
    private List<ReportModel> reportList;

    private ReportRepository() {
        reportList = new ArrayList<>();
        String currentDateTime = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());
        reportList.add(new ReportModel("Low Stock Report", "Urea Fertilizer 46-0-0", "Main Storage", "Remaining stock is critically low (2.0 kg). Need immediate restock.", "Juan Dela Cruz", currentDateTime));
        reportList.add(new ReportModel("Incident Report", "Broken Irrigation Water Pipe", "Crop Area B", "Main pipeline leaking water into field 2. Plumber needed urgently.", "Juan Dela Cruz", currentDateTime));
        reportList.add(new ReportModel("Daily Work Activity Report", "Fertilizer Application", "Crop Area A", "Successfully applied organic fertilizer across all rows in section A.", "Juan Dela Cruz", currentDateTime));
    }

    public static synchronized ReportRepository getInstance() {
        if (instance == null) {
            instance = new ReportRepository();
        }
        return instance;
    }

    public List<ReportModel> getReports() {
        return reportList;
    }

    public void addReport(ReportModel report) {
        reportList.add(0, report); // Add to top so latest appears first
    }
}
