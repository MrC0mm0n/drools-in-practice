package com.example.loan.model;

public class Applicant {
    private String name;
    private int age;
    private int creditScore;

    public Applicant() {
    }

    public Applicant(String name, int age, int creditScore) {
        this.name = name;
        this.age = age;
        this.creditScore = creditScore;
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

    @Override
    public String toString() {
        return "Applicant{name='%s', age=%d, creditScore=%d}".formatted(name, age, creditScore);
    }
}
