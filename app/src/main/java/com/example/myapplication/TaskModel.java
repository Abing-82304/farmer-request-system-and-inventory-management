package com.example.myapplication;

import java.io.Serializable;

public class TaskModel implements Serializable {
    private int id;
    private String title;
    private String assignedTo;
    private String farmArea;
    private String dueDate;
    private String priority; // "HIGH", "MEDIUM", "LOW"
    private String status;   // "PENDING", "IN PROGRESS", "COMPLETED"
    private String instructions;

    public TaskModel(int id, String title, String assignedTo, String farmArea, String dueDate, String priority, String status, String instructions) {
        this.id = id;
        this.title = title;
        this.assignedTo = assignedTo;
        this.farmArea = farmArea;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.instructions = instructions;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAssignedTo() { return assignedTo; }
    public String getFarmArea() { return farmArea; }
    public String getDueDate() { return dueDate; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public String getInstructions() { return instructions; }

    public void setStatus(String status) { this.status = status; }
}
