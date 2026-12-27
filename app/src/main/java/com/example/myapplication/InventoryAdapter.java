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

        holder.textItemName.setText(item.getName() != null ? item.getName() : "Unknown Item");
        holder.textQuantity.setText("Quantity: " + item.getQuantity() + " " + (item.getUnit() != null ? item.getUnit() : ""));
        holder.textItemId.setText("Item ID: #" + item.getId());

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
        TextView textItemName, textQuantity, textItemId, textStockStatus;
        MaterialButton btnDeleteInventoryItem;

        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textItemName = itemView.findViewById(R.id.textItemName);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            textItemId = itemView.findViewById(R.id.textItemId);
            textStockStatus = itemView.findViewById(R.id.textStockStatus);
            btnDeleteInventoryItem = itemView.findViewById(R.id.btnDeleteInventoryItem);
        }
    }
}
