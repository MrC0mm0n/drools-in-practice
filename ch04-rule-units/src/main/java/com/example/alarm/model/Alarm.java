package com.example.alarm.model;

public class Alarm {
    private String sensorId;
    private String message;

    public Alarm() {
    }

    public Alarm(String sensorId, String message) {
        this.sensorId = sensorId;
        this.message = message;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
