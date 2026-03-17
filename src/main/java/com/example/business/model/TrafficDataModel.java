package com.example.business.model;

import java.time.LocalDateTime;

public class TrafficDataModel {
    private String dataId;
    private String congestionLevel;  //"LOW", "MEDIUM", "HIGH", "SEVERE"
    private double averageSpeed;
    private double expectedTravelTime;
    private LocalDateTime timestamp;

    //get and set
    public String getDataId() { return dataId; }
    public void setDataId(String dataId) { this.dataId = dataId; }

    public String getCongestionLevel() { return congestionLevel; }
    public void setCongestionLevel(String congestionLevel) { this.congestionLevel = congestionLevel; }

    public double getAverageSpeed() { return averageSpeed; }
    public void setAverageSpeed(double averageSpeed) { this.averageSpeed = averageSpeed; }

    public double getExpectedTravelTime() { return expectedTravelTime; }
    public void setExpectedTravelTime(double expectedTravelTime) { this.expectedTravelTime = expectedTravelTime; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}

