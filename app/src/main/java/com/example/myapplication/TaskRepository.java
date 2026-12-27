package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {
    private static TaskRepository instance;
    private List<TaskModel> taskList;
    private static final String PREF_NAME = "FarMateTasksPref";
    private static final String KEY_TASKS = "saved_tasks";
    private Context context;

    private TaskRepository(Context context) {
        this.context = context.getApplicationContext();
        loadTasks();
        if (taskList.isEmpty()) {
            taskList.add(new TaskModel(1, "Apply Fertilizer 46-0-0", "Juan Dela Cruz", "Crop Area A", "Feb 24, 2025", "HIGH", "PENDING", "Apply 2.5 kg of urea fertilizer evenly across section A. Wear protective gloves."));
            taskList.add(new TaskModel(2, "Seedling Inspection & Watering", "Rimuru Tempest", "Greenhouse 2", "Feb 24, 2025", "MEDIUM", "COMPLETED", "Inspect all tomato seedlings for leaf yellowing and water thoroughly."));
            taskList.add(new TaskModel(3, "Repair Pipe Leak", "Eric Choa", "Crop Area B", "Feb 25, 2025", "HIGH", "IN PROGRESS", "Fix water leakage near main valve #3 in crop area B. Replacement pipe ready."));
            saveTasks();
        }
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new TaskRepository(context);
        }
    }

    public static synchronized TaskRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("TaskRepository must be initialized");
        }
        return instance;
    }

    private void loadTasks() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_TASKS, null);
            if (json != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<List<TaskModel>>() {}.getType();
                taskList = gson.fromJson(json, type);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (taskList == null) {
            taskList = new ArrayList<>();
        }
    }

    public void saveTasks() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            Gson gson = new Gson();
            String json = gson.toJson(taskList);
            editor.putString(KEY_TASKS, json);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<TaskModel> getTasks() {
        return taskList;
    }

    public void addTask(TaskModel task) {
        taskList.add(0, task);
        saveTasks();
    }

    public void deleteTask(TaskModel task) {
        taskList.remove(task);
        saveTasks();
    }
}
