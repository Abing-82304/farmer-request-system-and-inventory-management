package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Admin_dashboard extends AppCompatActivity implements RequestAdapter.OnRequestActionListener {

    MaterialCardView cardEmployees;
    MaterialCardView cardInventory;
    MaterialCardView cardActivities;
    MaterialCardView cardRequests;

    private RecyclerView recyclerView;
    private RequestAdapter adapter;
    private ApiService apiService;

    // Metric Summary Counters from your top layout cards
    private TextView textTotalRequestsCount;
    private TextView textApprovedRequestsCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        cardEmployees = findViewById(R.id.cardEmployees);
        cardInventory = findViewById(R.id.cardInventory);
        cardActivities = findViewById(R.id.cardActivities);
        cardRequests = findViewById(R.id.cardRequests);

        // 1. Hook up toolbar items and views
        ImageButton menuButton = findViewById(R.id.menuButton);
        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish()); // Closes screen and goes back on click
        }

        textTotalRequestsCount = findViewById(R.id.textTotalRequestsCount);
        textApprovedRequestsCount = findViewById(R.id.textApprovedRequestsCount);

        // 2. Set up the list manager and view attachments
        recyclerView = findViewById(R.id.recyclerViewRequests);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new RequestAdapter(new ArrayList<>(), this);
            recyclerView.setAdapter(adapter);
        }

        // 3. Initialize Retrofit.
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://100.72.152.12:8000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        // Load rows from server immediately on layout display
        loadRequestsFromServer();

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, windowInsets) -> {
                    Insets systemBars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return windowInsets;
                }
        );

        if (cardEmployees != null) {
            cardEmployees.setOnClickListener(v -> {
                Intent intent = new Intent(Admin_dashboard.this, Employees.class);
                startActivity(intent);
            });
        }

        if (cardInventory != null) {
            cardInventory.setOnClickListener(v -> {
                Intent intent = new Intent(Admin_dashboard.this, Inventory.class);
                startActivity(intent);
            });
        }

        if (cardActivities != null) {
            cardActivities.setOnClickListener(v -> {
                Intent intent = new Intent(Admin_dashboard.this, activities.class);
                startActivity(intent);
            });
        }

        if (cardRequests != null) {
            cardRequests.setOnClickListener(v -> {
                Intent intent = new Intent(Admin_dashboard.this, RequestActivity.class);
                startActivity(intent);
            });
        }
    }

    private void loadRequestsFromServer() {
        if (apiService == null) return;
        apiService.getAllEmployeeRequests().enqueue(new Callback<List<ItemRequest1>>() {
            @Override
            public void onResponse(Call<List<ItemRequest1>> call, Response<List<ItemRequest1>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ItemRequest1> requestsList = response.body();

                    // Run safely back inside the main Android display pipeline
                    runOnUiThread(() -> {
                        if (adapter != null) {
                            adapter.updateData(requestsList);
                        }
                        calculateDashboardMetrics(requestsList);
                    });
                } else {
                    Toast.makeText(Admin_dashboard.this, "Server error code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ItemRequest1>> call, Throwable t) {
                Toast.makeText(Admin_dashboard.this, "Failed to connect to backend server.", Toast.LENGTH_LONG).show();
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
                    Toast.makeText(Admin_dashboard.this, "Request marked as " + status + " successfully!", Toast.LENGTH_SHORT).show();
                    loadRequestsFromServer();
                } else {
                    Toast.makeText(Admin_dashboard.this, "Update action failed on server.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ItemRequest1> call, Throwable t) {
                Toast.makeText(Admin_dashboard.this, "Network connection loss encountered.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
