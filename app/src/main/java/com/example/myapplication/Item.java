package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class Item {

    @SerializedName("id")
    private int stock_id;

    @SerializedName("name")
    private String name;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("available")
    private boolean available;

    @SerializedName("unit")
    private String Unit;

    public Item() {}

    public Item(int stock_id, String name, int quantity, String unit, boolean available) {
        this.stock_id = stock_id;
        this.name = name;
        this.quantity = quantity;
        this.Unit = unit;
        this.available = available;
    }

    public Item(String name, int quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.Unit = unit;
        this.available = quantity > 0;
    }

    public int getId() { return stock_id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }

    public String getUnit(){ return Unit; }
    public boolean isAvailable() { return available; }
}
