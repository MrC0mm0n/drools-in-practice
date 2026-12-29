package com.example.loan.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class Applicant {
    @NotBlank
    private String name;
    @Min(0)
    private int age;
    private int creditScore;
    private double debtToIncome;

    public Applicant() {
    }

    public Applicant(String name, int age, int creditScore, double debtToIncome) {
        this.name = name;
        this.age = age;
        this.creditScore = creditScore;
        this.debtToIncome = debtToIncome;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }

    public double getDebtToIncome() {
        return debtToIncome;
    }

    public void setDebtToIncome(double debtToIncome) {
        this.debtToIncome = debtToIncome;
    }
}
