package com.example.loan.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class LoanApplication {
    @Valid
    @NotNull
    private Applicant applicant;
    @Positive
    private double amount;
    private boolean approved;
    private String reason;

    public LoanApplication() {
    }

    public LoanApplication(Applicant applicant, double amount) {
        this.applicant = applicant;
        this.amount = amount;
    }

    public Applicant getApplicant() {
        return applicant;
    }

    public void setApplicant(Applicant applicant) {
        this.applicant = applicant;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
