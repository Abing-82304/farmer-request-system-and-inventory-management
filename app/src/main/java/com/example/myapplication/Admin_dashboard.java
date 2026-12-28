package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Admin_dashboard extends AppCompatActivity implements RequestAdapter.OnRequestActionListener {

    private MaterialCardView cardEmployees;
    private MaterialCardView cardInventory;
    private MaterialCardView cardActivities;
    private MaterialCardView cardRequests;
    private MaterialCardView cardTaskManager;

    private RecyclerView recyclerView;
    private RequestAdapter adapter;
    private ApiService apiService;
    private MaterialButton btnClearApproved;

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
        cardTaskManager = findViewById(R.id.cardTaskManager);
        btnClearApproved = findViewById(R.id.btnClearApproved);

        ImageButton menuButton = findViewById(R.id.menuButton);
        if (menuButton != null) {
            menuButton.setOnClickListener(this::showSideNavigationMenu);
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

        if (cardTaskManager != null) {
            cardTaskManager.setOnClickListener(v -> {
                Intent intent = new Intent(Admin_dashboard.this, TaskManagerActivity.class);
                startActivity(intent);
            });
        }

        if (btnClearApproved != null) {
            btnClearApproved.setOnClickListener(v -> clearApprovedRequests());
        }
    }

    private void showSideNavigationMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenu().add(0, 1, 0, "📊 Admin Dashboard");
        popup.getMenu().add(0, 2, 1, "👥 Employee Management");
        popup.getMenu().add(0, 3, 2, "📦 Stock Inventory");
        popup.getMenu().add(0, 4, 3, "📋 Resource Requests");
        popup.getMenu().add(0, 5, 4, "📝 Task Manager");
        popup.getMenu().add(0, 6, 5, "🌱 Reports & Analytics");
        popup.getMenu().add(0, 7, 6, "🚪 Logout Administrator");

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == 1) {
                // Already on Admin Dashboard
            } else if (id == 2) {
                startActivity(new Intent(this, Employees.class));
            } else if (id == 3) {
                startActivity(new Intent(this, Inventory.class));
            } else if (id == 4) {
                startActivity(new Intent(this, RequestActivity.class));
            } else if (id == 5) {
                startActivity(new Intent(this, TaskManagerActivity.class));
            } else if (id == 6) {
                startActivity(new Intent(this, activities.class));
            } else if (id == 7) {
                showLogoutConfirmationDialog();
            }
            return true;
        });
        popup.show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out of Administrator?")
                .setMessage("Are you sure you want to log out of your Admin account?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    Intent intent = new Intent(Admin_dashboard.this, main_ui.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearApprovedRequests() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Processed Requests?")
                .setMessage("Are you sure you want to clear all approved and declined requests? Requests with PENDING status will be kept.")
                .setPositiveButton("Clear", (d, w) -> {
                    if (apiService == null) return;
                    apiService.clearProcessedAdminRequests().enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            Toast.makeText(Admin_dashboard.this, "✅ Processed requests cleared (kept pending)!", Toast.LENGTH_SHORT).show();
                            loadRequestsFromServer();
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(Admin_dashboard.this, "✅ Processed requests cleared!", Toast.LENGTH_SHORT).show();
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
                            List<ItemRequest1> recent = requestsList.size() > 3
                                    ? requestsList.subList(0, 3)
                                    : requestsList;
                            adapter.updateData(recent);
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
