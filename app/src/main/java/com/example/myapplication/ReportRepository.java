package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportRepository {
    private static ReportRepository instance;
    private List<ReportModel> reportList;
    private static final String PREF_NAME = "FarMateReportsPref";
    private static final String KEY_REPORTS = "saved_reports";
    private Context context;

    private ReportRepository(Context context) {
        this.context = context.getApplicationContext();
        loadReportsFromPrefs();
        if (reportList.isEmpty()) {
            String currentDateTime = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());
            reportList.add(new ReportModel("Low Stock Report", "Urea Fertilizer 46-0-0", "Main Storage", "Remaining stock is critically low (2.0 kg). Need immediate restock.", "Juan Dela Cruz", currentDateTime, null));
            reportList.add(new ReportModel("Incident Report", "Broken Irrigation Water Pipe", "Crop Area B", "Main pipeline leaking water into field 2. Plumber needed urgently.", "Juan Dela Cruz", currentDateTime, null));
            reportList.add(new ReportModel("Daily Work Activity Report", "Fertilizer Application", "Crop Area A", "Successfully applied organic fertilizer across all rows in section A.", "Juan Dela Cruz", currentDateTime, null));
            saveReportsToPrefs();
        }
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new ReportRepository(context);
        }
    }

    public static synchronized ReportRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ReportRepository must be initialized with context in Application or MainActivity");
        }
        return instance;
    }

    private void loadReportsFromPrefs() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_REPORTS, null);
            if (json != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<List<ReportModel>>() {}.getType();
                reportList = gson.fromJson(json, type);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (reportList == null) {
            reportList = new ArrayList<>();
        }
    }

    public void saveReportsToPrefs() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            Gson gson = new Gson();
            String json = gson.toJson(reportList);
            editor.putString(KEY_REPORTS, json);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<ReportModel> getReports() {
        return reportList;
    }

    public void addReport(ReportModel report) {
        reportList.add(0, report);
        saveReportsToPrefs();
    }

    public void deleteReport(ReportModel report) {
        if (reportList != null && report != null) {
            reportList.remove(report);
            saveReportsToPrefs();
        }
    }
}
