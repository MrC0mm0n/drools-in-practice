package com.example.pricing.model;

public class Item {
    private String id;
    private String sku;
    private double price;
    private boolean fragile;

    public Item() {
    }

    public Item(String id, String sku, double price, boolean fragile) {
        this.id = id;
        this.sku = sku;
        this.price = price;
        this.fragile = fragile;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isFragile() {
        return fragile;
    }

    public void setFragile(boolean fragile) {
        this.fragile = fragile;
    }
}
