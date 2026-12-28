package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AbsenceRepository {
    private static AbsenceRepository instance;
    private List<AbsenceModel> absenceList;
    private static final String PREF_NAME = "FarMateAbsencePref";
    private static final String KEY_ABSENCE = "saved_absences";
    private Context context;

    private AbsenceRepository(Context context) {
        this.context = context.getApplicationContext();
        loadAbsencesFromPrefs();
        if (absenceList.isEmpty()) {
            absenceList.add(new AbsenceModel("Juan Dela Cruz", "Sick Leave", "2025-02-28", "High fever and medical rest advised.", "Feb 24, 2025 • 09:00 AM"));
            saveAbsencesToPrefs();
        }
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new AbsenceRepository(context);
        }
    }

    public static synchronized AbsenceRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AbsenceRepository must be initialized in main_ui");
        }
        return instance;
    }

    private void loadAbsencesFromPrefs() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String json = prefs.getString(KEY_ABSENCE, null);
            if (json != null) {
                Gson gson = new Gson();
                Type type = new TypeToken<List<AbsenceModel>>() {}.getType();
                absenceList = gson.fromJson(json, type);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (absenceList == null) {
            absenceList = new ArrayList<>();
        }
    }

    public void saveAbsencesToPrefs() {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            Gson gson = new Gson();
            String json = gson.toJson(absenceList);
            editor.putString(KEY_ABSENCE, json);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<AbsenceModel> getAbsences() {
        return absenceList;
    }

    public List<AbsenceModel> getAbsencesForWorker(String workerName) {
        List<AbsenceModel> filtered = new ArrayList<>();
        if (workerName == null) return filtered;
        for (AbsenceModel item : absenceList) {
            if (workerName.equalsIgnoreCase(item.getWorkerName())) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    public void addAbsence(AbsenceModel absence) {
        absenceList.add(0, absence);
        saveAbsencesToPrefs();
    }
}
