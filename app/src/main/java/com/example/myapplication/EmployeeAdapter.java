package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private List<EmployeeModel> employeeList;
    private List<EmployeeModel> fullList;
    private OnEmployeeClickListener listener;

    public interface OnEmployeeClickListener {
        void onEmployeeClick(EmployeeModel employee);
    }

    public EmployeeAdapter(List<EmployeeModel> employeeList, OnEmployeeClickListener listener) {
        this.employeeList = employeeList != null ? employeeList : new ArrayList<>();
        this.fullList = new ArrayList<>(this.employeeList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_employee_card, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        EmployeeModel employee = employeeList.get(position);

        holder.textEmployeeName.setText("👤 " + (employee.getName() != null ? employee.getName() : "Unknown"));
        holder.textEmployeeRole.setText(employee.getRole() != null ? employee.getRole() : "Farmer");
        holder.textFarmArea.setText("🌱 " + (employee.getFarmArea() != null ? employee.getFarmArea() : "No Location"));

        String status = employee.getStatus() != null ? employee.getStatus() : "Inactive";
        holder.textEmployeeStatus.setText(status);

        if ("Active".equalsIgnoreCase(status)) {
            holder.textEmployeeStatus.setTextColor(Color.parseColor("#1A8A29"));
        } else {
            holder.textEmployeeStatus.setTextColor(Color.parseColor("#F59E0B"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEmployeeClick(employee);
            }
        });
    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }

    public void updateData(List<EmployeeModel> newList) {
        this.employeeList = newList != null ? newList : new ArrayList<>();
        this.fullList = new ArrayList<>(this.employeeList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        List<EmployeeModel> filtered = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            filtered.addAll(fullList);
        } else {
            String lower = query.toLowerCase().trim();
            for (EmployeeModel emp : fullList) {
                if ((emp.getName() != null && emp.getName().toLowerCase().contains(lower)) ||
                    (emp.getRole() != null && emp.getRole().toLowerCase().contains(lower)) ||
                    (emp.getFarmArea() != null && emp.getFarmArea().toLowerCase().contains(lower))) {
                    filtered.add(emp);
                }
            }
        }
        this.employeeList = filtered;
        notifyDataSetChanged();
    }

    static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView textEmployeeName, textEmployeeStatus, textEmployeeRole, textFarmArea;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            textEmployeeName = itemView.findViewById(R.id.textEmployeeName);
            textEmployeeStatus = itemView.findViewById(R.id.textEmployeeStatus);
            textEmployeeRole = itemView.findViewById(R.id.textEmployeeRole);
            textFarmArea = itemView.findViewById(R.id.textFarmArea);
        }
    }
}
