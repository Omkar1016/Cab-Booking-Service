package com.example.cab.model;

public class DriverProfile {
    private String id;
    private DriverStatus status;
    private double latitude;
    private double longitude;

    public DriverProfile() {}
    public DriverProfile(String id, DriverStatus status, double latitude, double longitude) {
        this.id = id;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public String getId() { return id; }
    public DriverStatus getStatus() { return status; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public void setId(String id) { this.id = id; }
    public void setStatus(DriverStatus status) { this.status = status; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}