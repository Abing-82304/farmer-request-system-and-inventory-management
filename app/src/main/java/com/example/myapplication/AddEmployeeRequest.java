package com.example.myapplication;

public class AddEmployeeRequest {
    private String username;
    private String password;

    public AddEmployeeRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}
