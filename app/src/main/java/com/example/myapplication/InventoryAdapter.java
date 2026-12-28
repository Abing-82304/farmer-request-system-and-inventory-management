package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {

    private List<Item> itemList;
    private List<Item> fullItemList;
    private OnInventoryActionListener listener;

    public interface OnInventoryActionListener {
        void onDeleteItem(Item item);
    }

    public InventoryAdapter(List<Item> itemList, OnInventoryActionListener listener) {
        this.itemList = itemList != null ? itemList : new ArrayList<>();
        this.fullItemList = new ArrayList<>(this.itemList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inventory_card, parent, false);
        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        Item item = itemList.get(position);

        String name = item.getName() != null ? item.getName() : "Unknown Item";
        holder.textItemName.setText(name);

        String unit = item.getUnit() != null ? item.getUnit() : "";
        holder.textQuantity.setText("In Stock: " + item.getQuantity() + " " + unit);
        holder.textItemId.setText("Stock ID: #" + item.getId());

        // Category icon assignment
        String lowerName = name.toLowerCase();
        if (holder.textCategoryIcon != null) {
            if (lowerName.contains("fertilizer") || lowerName.contains("urea") || lowerName.contains("chemical")) {
                holder.textCategoryIcon.setText("🧪");
            } else if (lowerName.contains("seed") || lowerName.contains("crop") || lowerName.contains("plant")) {
                holder.textCategoryIcon.setText("🌱");
            } else if (lowerName.contains("pesticide") || lowerName.contains("spray") || lowerName.contains("bug")) {
                holder.textCategoryIcon.setText("🪲");
            } else if (lowerName.contains("tool") || lowerName.contains("pipe") || lowerName.contains("equipment")) {
                holder.textCategoryIcon.setText("🛠️");
            } else {
                holder.textCategoryIcon.setText("📦");
            }
        }

        // Status badge styling
        if (item.getQuantity() <= 2) {
            holder.textStockStatus.setText("CRITICAL LOW");
            holder.textStockStatus.setTextColor(Color.parseColor("#DC2626"));
        } else if (item.getQuantity() <= 5) {
            holder.textStockStatus.setText("REORDER SOON");
            holder.textStockStatus.setTextColor(Color.parseColor("#D97706"));
        } else if (item.isAvailable()) {
            holder.textStockStatus.setText("AVAILABLE");
            holder.textStockStatus.setTextColor(Color.parseColor("#16A34A"));
        } else {
            holder.textStockStatus.setText("OUT OF STOCK");
            holder.textStockStatus.setTextColor(Color.parseColor("#9CA3AF"));
        }

        if (holder.btnDeleteInventoryItem != null) {
            holder.btnDeleteInventoryItem.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteItem(item);
            });
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public void updateData(List<Item> newList) {
        this.itemList = newList != null ? newList : new ArrayList<>();
        this.fullItemList = new ArrayList<>(this.itemList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        List<Item> filtered = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            filtered.addAll(fullItemList);
        } else {
            String lower = query.toLowerCase().trim();
            for (Item item : fullItemList) {
                if ((item.getName() != null && item.getName().toLowerCase().contains(lower)) ||
                    String.valueOf(item.getId()).contains(lower)) {
                    filtered.add(item);
                }
            }
        }
        this.itemList = filtered;
        notifyDataSetChanged();
    }

    static class InventoryViewHolder extends RecyclerView.ViewHolder {
        TextView textItemName, textQuantity, textItemId, textStockStatus, textCategoryIcon;
        MaterialButton btnDeleteInventoryItem;

        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textItemName = itemView.findViewById(R.id.textItemName);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            textItemId = itemView.findViewById(R.id.textItemId);
            textStockStatus = itemView.findViewById(R.id.textStockStatus);
            textCategoryIcon = itemView.findViewById(R.id.textCategoryIcon);
            btnDeleteInventoryItem = itemView.findViewById(R.id.btnDeleteInventoryItem);
        }
    }
}
