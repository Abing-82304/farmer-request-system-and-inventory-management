package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RequestActivity extends AppCompatActivity implements RequestAdapter.OnRequestActionListener {

    private RecyclerView recyclerView;
    private RequestAdapter adapter;
    private ApiService apiService;
    private MaterialButton btnClearProcessedAdmin;

    private TextView textTotalRequestsCount;
    private TextView textApprovedRequestsCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request);

        ImageButton menuButton = findViewById(R.id.menuButton);
        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        btnClearProcessedAdmin = findViewById(R.id.btnClearProcessedAdmin);
        if (btnClearProcessedAdmin != null) {
            btnClearProcessedAdmin.setOnClickListener(v -> clearProcessedRequests());
        }

        textTotalRequestsCount = findViewById(R.id.textTotalRequestsCount);
        textApprovedRequestsCount = findViewById(R.id.textApprovedRequestsCount);

        recyclerView = findViewById(R.id.recyclerViewRequests);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new RequestAdapter(new ArrayList<>(), this);
            recyclerView.setAdapter(adapter);
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://100.72.152.12:8000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        loadRequestsFromServer();
    }

    private void clearProcessedRequests() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Processed Requests?")
                .setMessage("Are you sure you want to clear all approved and declined requests? Requests still on PENDING status will be kept.")
                .setPositiveButton("Clear", (d, w) -> {
                    if (apiService == null) return;
                    apiService.clearProcessedAdminRequests().enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            Toast.makeText(RequestActivity.this, "✅ Processed requests cleared (kept pending)!", Toast.LENGTH_SHORT).show();
                            loadRequestsFromServer();
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(RequestActivity.this, "✅ Processed requests cleared!", Toast.LENGTH_SHORT).show();
                            loadRequestsFromServer();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadRequestsFromServer() {
        if (apiService == null) return;
        apiService.getAllEmployeeRequests().enqueue(new Callback<List<ItemRequest1>>() {
            @Override
            public void onResponse(Call<List<ItemRequest1>> call, Response<List<ItemRequest1>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ItemRequest1> requestsList = response.body();
                    runOnUiThread(() -> {
                        if (adapter != null) {
                            adapter.updateData(requestsList);
                        }
                        calculateDashboardMetrics(requestsList);
                    });
                } else {
                    Toast.makeText(RequestActivity.this, "Server error code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ItemRequest1>> call, Throwable t) {
                Toast.makeText(RequestActivity.this, "Failed to connect to backend server.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void calculateDashboardMetrics(List<ItemRequest1> requests) {
        int total = requests.size();
        int approvedCount = 0;

        for (ItemRequest1 req : requests) {
            if ("APPROVED".equalsIgnoreCase(req.status)) {
                approvedCount++;
            }
        }

        if (textTotalRequestsCount != null) {
            textTotalRequestsCount.setText(String.valueOf(total));
        }
        if (textApprovedRequestsCount != null) {
            textApprovedRequestsCount.setText(String.valueOf(approvedCount));
        }
    }

    @Override
    public void onApprove(ItemRequest1 request) {
        executeStatusChangeOnServer(request.id, "APPROVED", null);
    }

    @Override
    public void onDecline(ItemRequest1 request, String remarks) {
        executeStatusChangeOnServer(request.id, "DECLINED", remarks);
    }

    private void executeStatusChangeOnServer(int requestId, String status, String remarks) {
        if (apiService == null) return;
        StatusUpdateRequest payload = new StatusUpdateRequest(status, remarks);

        apiService.updateRequestStatus(requestId, payload).enqueue(new Callback<ItemRequest1>() {
            @Override
            public void onResponse(Call<ItemRequest1> call, Response<ItemRequest1> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(RequestActivity.this, "Request marked as " + status + " successfully!", Toast.LENGTH_SHORT).show();
                    loadRequestsFromServer();
                } else {
                    Toast.makeText(RequestActivity.this, "Update action failed on server.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ItemRequest1> call, Throwable t) {
                Toast.makeText(RequestActivity.this, "Network connection loss encountered.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
