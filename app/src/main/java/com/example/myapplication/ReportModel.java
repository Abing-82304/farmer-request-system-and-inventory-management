package com.example.myapplication;

public class ReportModel {
    private String reportType; // "Low Stock Report", "Incident Report", "Daily Work Activity Report"
    private String title;
    private String location;
    private String details; // Explanation
    private String workerName;
    private String dateTime;

    public ReportModel(String reportType, String title, String location, String details, String workerName, String dateTime) {
        this.reportType = reportType;
        this.title = title;
        this.location = location;
        this.details = details;
        this.workerName = workerName;
        this.dateTime = dateTime;
    }

    public String getReportType() { return reportType; }
    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public String getDetails() { return details; }
    public String getWorkerName() { return workerName; }
    public String getDateTime() { return dateTime; }
}
