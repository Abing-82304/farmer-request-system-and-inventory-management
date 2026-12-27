package com.example.myapplication;

public class ReportModel {
    private String reportType;
    private String title;
    private String location;
    private String details;
    private String workerName;
    private String dateTime;
    private String imageUri;

    public ReportModel(String reportType, String title, String location, String details, String workerName, String dateTime) {
        this(reportType, title, location, details, workerName, dateTime, null);
    }

    public ReportModel(String reportType, String title, String location, String details, String workerName, String dateTime, String imageUri) {
        this.reportType = reportType;
        this.title = title;
        this.location = location;
        this.details = details;
        this.workerName = workerName;
        this.dateTime = dateTime;
        this.imageUri = imageUri;
    }

    public String getReportType() { return reportType; }
    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public String getDetails() { return details; }
    public String getWorkerName() { return workerName; }
    public String getDateTime() { return dateTime; }
    public String getImageUri() { return imageUri; }
}
