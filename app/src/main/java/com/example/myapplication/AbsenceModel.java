package com.example.myapplication;

import java.io.Serializable;

public class AbsenceModel implements Serializable {
    private String workerName;
    private String absenceType;
    private String absenceDate;
    private String reason;
    private String submittedAt;
    private String status;

    public AbsenceModel(String workerName, String absenceType, String absenceDate, String reason, String submittedAt) {
        this.workerName = workerName;
        this.absenceType = absenceType;
        this.absenceDate = absenceDate;
        this.reason = reason;
        this.submittedAt = submittedAt;
        this.status = "PENDING";
    }

    public String getWorkerName() { return workerName; }
    public String getAbsenceType() { return absenceType; }
    public String getAbsenceDate() { return absenceDate; }
    public String getReason() { return reason; }
    public String getSubmittedAt() { return submittedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
