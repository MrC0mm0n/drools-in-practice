package com.example.pricing.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String id;
    private String customerId;
    private double total;
    private String status;
    private int month;
    private LocalDate orderDate;
    private boolean discounted;
    private boolean shippingFree;
    private List<Item> items = new ArrayList<>();

    public Order() {
    }

    public Order(String id, String customerId, double total, String status, int month, LocalDate orderDate) {
        this.id = id;
        this.customerId = customerId;
        this.total = total;
        this.status = status;
        this.month = month;
        this.orderDate = orderDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public boolean isDiscounted() {
        return discounted;
    }

    public void setDiscounted(boolean discounted) {
        this.discounted = discounted;
    }

    public boolean isShippingFree() {
        return shippingFree;
    }

    public void setShippingFree(boolean shippingFree) {
        this.shippingFree = shippingFree;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }
}
