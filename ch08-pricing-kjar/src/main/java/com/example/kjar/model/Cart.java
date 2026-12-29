package com.example.kjar.model;

public class Cart {
    private String tier;
    private double subtotal;
    private double discountRate;

    public Cart() {
    }

    public Cart(String tier, double subtotal) {
        this.tier = tier;
        this.subtotal = subtotal;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(double discountRate) {
        this.discountRate = discountRate;
    }
}
