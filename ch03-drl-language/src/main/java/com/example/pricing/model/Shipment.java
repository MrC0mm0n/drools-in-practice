package com.example.pricing.model;

public class Shipment {
    private String itemId;

    public Shipment() {
    }

    public Shipment(String itemId) {
        this.itemId = itemId;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }
}
