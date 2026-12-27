package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRepository {
    private static EmployeeRepository instance;
    private List<EmployeeModel> employeeList;
    private static final String PREF_NAME = "FarMateEmployeesPref";
    private static final String KEY_EMPLOYEES = "saved_employees";
    private Context context;

    private EmployeeRepository(Context context) {
        this.context = context.getApplicationContext();
        loadEmployees();
        if (employeeList.isEmpty()) {
            employeeList.add(new EmployeeModel(1, "Eric Choa", "Farmer01", "Crop Area A", "Inactive", "eric_choa"));
            employeeList.add(new EmployeeModel(2, "Rimuru Tempest", "Demon Lord", "Crop Area B", "Active", "rimuru"));
            employeeList.add(new EmployeeModel(3, "Eric Naatchal", "Poultry Specialist", "Poultry Area", "Inactive", "eric_n"));
            employeeList.add(new EmployeeModel(4, "Jun Jun", "Senior Farmer", "Crop Set AB", "Active", "junjun"));
            saveEmployees();
        }
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new EmployeeRepository(context);
        }
    }

    public static synchronized EmployeeRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("EmployeeRepository must be initialized");
        }
        return instance;
    }

    private void loadEmployees() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_EMPLOYEES, null);
            if (json != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<List<EmployeeModel>>() {}.getType();
                employeeList = gson.fromJson(json, type);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (employeeList == null) {
            employeeList = new ArrayList<>();
        }
    }

    public void saveEmployees() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            Gson gson = new Gson();
            String json = gson.toJson(employeeList);
            editor.putString(KEY_EMPLOYEES, json);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<EmployeeModel> getEmployees() {
        return employeeList;
    }

    public void addEmployee(EmployeeModel employee) {
        employeeList.add(0, employee);
        saveEmployees();
    }

    public void deleteEmployee(EmployeeModel employee) {
        if (employeeList != null && employee != null) {
            for (int i = 0; i < employeeList.size(); i++) {
                if (employeeList.get(i).getId() == employee.getId() ||
                    (employeeList.get(i).getName() != null && employeeList.get(i).getName().equalsIgnoreCase(employee.getName()))) {
                    employeeList.remove(i);
                    break;
                }
            }
            saveEmployees();
        }
    }
}
