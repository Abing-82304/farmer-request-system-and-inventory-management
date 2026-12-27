package com.example.myapplication;

import java.io.Serializable;

public class EmployeeModel implements Serializable {
    private int id;
    private String name;
    private String role;
    private String farmArea;
    private String status; // "Active" or "Inactive"
    private String username;

    public EmployeeModel(int id, String name, String role, String farmArea, String status, String username) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.farmArea = farmArea;
        this.status = status;
        this.username = username;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getFarmArea() { return farmArea; }
    public String getStatus() { return status; }
    public String getUsername() { return username; }

    public void setStatus(String status) { this.status = status; }
}
