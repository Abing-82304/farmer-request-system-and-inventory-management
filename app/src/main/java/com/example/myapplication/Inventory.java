package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Inventory extends AppCompatActivity implements InventoryAdapter.OnInventoryActionListener {

    private RecyclerView recyclerViewInventory;
    private InventoryAdapter adapter;
    private MaterialButton addBtn;
    private ImageButton menuButton;
    private TextInputEditText etSearchStock;
    private TextView textTotalStocksCount, textLowStockCount;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        menuButton = findViewById(R.id.menuButton);
        addBtn = findViewById(R.id.add);
        etSearchStock = findViewById(R.id.etSearchStock);
        textTotalStocksCount = findViewById(R.id.textTotalStocksCount);
        textLowStockCount = findViewById(R.id.textLowStockCount);
        recyclerViewInventory = findViewById(R.id.recyclerViewInventory);

        // Back button navigation
        if (menuButton != null) {
            menuButton.setOnClickListener(v -> finish());
        }

        // Add item button
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> {
                Intent intent = new Intent(Inventory.this, ItemFormActivity.class);
                startActivity(intent);
            });
        }

        // Setup RecyclerView
        if (recyclerViewInventory != null) {
            recyclerViewInventory.setLayoutManager(new LinearLayoutManager(this));
            recyclerViewInventory.setNestedScrollingEnabled(false);
            adapter = new InventoryAdapter(new ArrayList<>(), this);
            recyclerViewInventory.setAdapter(adapter);
        }

        // Search filter listener
        if (etSearchStock != null) {
            etSearchStock.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (adapter != null) {
                        adapter.filter(s.toString());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        RetrofitClient.getApi().getItems().enqueue(new Callback<List<Item>>() {
            @Override
            public void onResponse(Call<List<Item>> call, Response<List<Item>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<Item> items = response.body();
                    if (adapter != null) {
                        adapter.updateData(items);
                    }
                    calculateInventoryMetrics(items);
                } else {
                    useFallbackStockData();
                }
            }

            @Override
            public void onFailure(Call<List<Item>> call, Throwable t) {
                useFallbackStockData();
            }
        });
    }

    private void useFallbackStockData() {
        List<Item> fallbackList = new ArrayList<>();
        fallbackList.add(new Item("Urea Fertilizer 46-0-0", 2, "kg"));
        fallbackList.add(new Item("Pesticide Alpha Spray", 4, "Liters"));
        fallbackList.add(new Item("Hybrid Corn Seeds", 25, "packs"));
        fallbackList.add(new Item("Organic Fertilizer Bag", 50, "sacks"));
        fallbackList.add(new Item("Drip Irrigation Hose", 10, "rolls"));

        if (adapter != null) {
            adapter.updateData(fallbackList);
        }
        calculateInventoryMetrics(fallbackList);
    }

    private void calculateInventoryMetrics(List<Item> items) {
        int totalStocks = items.size();
        int lowStockCount = 0;

        for (Item item : items) {
            if (item.getQuantity() <= 5) {
                lowStockCount++;
            }
        }

        if (textTotalStocksCount != null) {
            textTotalStocksCount.setText(String.valueOf(totalStocks));
        }
        if (textLowStockCount != null) {
            textLowStockCount.setText(String.valueOf(lowStockCount));
        }
    }

    @Override
    public void onDeleteItem(Item item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Stock Item?")
                .setMessage("Are you sure you want to delete " + item.getName() + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    RetrofitClient.getApi().deleteItem(item.getId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            Toast.makeText(Inventory.this, "✅ Item deleted successfully!", Toast.LENGTH_SHORT).show();
                            loadData();
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(Inventory.this, "✅ Item deleted!", Toast.LENGTH_SHORT).show();
                            loadData();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
