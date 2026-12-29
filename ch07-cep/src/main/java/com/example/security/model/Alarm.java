package com.example.security.model;

public class Alarm {
    private String sensorId;
    private double average;

    public Alarm() {
    }

    public Alarm(String sensorId, double average) {
        this.sensorId = sensorId;
        this.average = average;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }
}
