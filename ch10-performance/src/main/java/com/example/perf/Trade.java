package com.example.perf;

public class Trade {
    private String symbol;
    private String status;
    private double amount;
    private boolean flagged;

    public Trade() {
    }

    public Trade(String symbol, String status, double amount) {
        this.symbol = symbol;
        this.status = status;
        this.amount = amount;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public boolean isFlagged() {
        return flagged;
    }

    public void setFlagged(boolean flagged) {
        this.flagged = flagged;
    }
}
