package com.example.security.model;

public class User {
    private String id;
    private boolean locked;

    public User() {
    }

    public User(String id, boolean locked) {
        this.id = id;
        this.locked = locked;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
