package com.example.loan.model;

public class LoanApplication {
    private Applicant applicant;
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

    @Override
    public String toString() {
        return "LoanApplication{applicant=%s, amount=%.2f, approved=%s, reason='%s'}"
                .formatted(applicant, amount, approved, reason);
    }
}
