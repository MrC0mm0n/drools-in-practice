package com.example.pricing.model;

public class Customer {
    private String id;
    private String tier;
    private String email;
    private Address address;
    private boolean highSpender;

    public Customer() {
    }

    public Customer(String id, String tier, String email, Address address) {
        this.id = id;
        this.tier = tier;
        this.email = email;
        this.address = address;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public boolean isHighSpender() {
        return highSpender;
    }

    public void setHighSpender(boolean highSpender) {
        this.highSpender = highSpender;
    }
}
