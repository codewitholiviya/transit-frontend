package com.transit.transit_companion.model;

public class Stop {

    private String name;
    private String scheduledTime;
    private String actualTime;
    private String status;

    private double latitude;
    private double longitude;

    public Stop() {
    }

    public Stop(String name,
                String scheduledTime,
                String actualTime,
                String status,
                double latitude,
                double longitude) {

        this.name = name;
        this.scheduledTime = scheduledTime;
        this.actualTime = actualTime;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(String scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public String getActualTime() {
        return actualTime;
    }

    public void setActualTime(String actualTime) {
        this.actualTime = actualTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}