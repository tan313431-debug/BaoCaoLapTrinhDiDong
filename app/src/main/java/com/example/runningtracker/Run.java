package com.example.runningtracker;

public class Run {
    private int id;
    private int userId;
    private long timestamp;
    private double distanceMeters;
    private int durationSeconds;
    private int calories;
    private double speedKmH;
    private double startLatitude;
    private double startLongitude;

    // Constructor đầy đủ thông số
    public Run(int id, int userId, long timestamp, double distanceMeters, int durationSeconds, int calories, double speedKmH, double startLatitude, double startLongitude) {
        this.id = id;
        this.userId = userId;
        this.timestamp = timestamp;
        this.distanceMeters = distanceMeters;
        this.durationSeconds = durationSeconds;
        this.calories = calories;
        this.speedKmH = speedKmH;
        this.startLatitude = startLatitude;
        this.startLongitude = startLongitude;
    }

    // Các hàm Getter để lấy dữ liệu
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public long getTimestamp() { return timestamp; }
    public double getDistanceMeters() { return distanceMeters; }
    public int getDurationSeconds() { return durationSeconds; }
    public int getCalories() { return calories; }
    public double getSpeedKmH() { return speedKmH; }
    public double getStartLatitude() { return startLatitude; }
    public double getStartLongitude() { return startLongitude; }
}