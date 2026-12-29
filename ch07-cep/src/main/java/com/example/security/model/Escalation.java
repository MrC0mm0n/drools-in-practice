package com.example.security.model;

public class Escalation {
    private String orderId;

    public Escalation() {
    }

    public Escalation(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
