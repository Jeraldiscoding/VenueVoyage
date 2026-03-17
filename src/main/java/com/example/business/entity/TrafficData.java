package com.example.business.entity;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Represents real-time traffic conditions for road segments.
 * Contains information about congestion levels and average speeds.
 */
public class TrafficData {
    // Enums
    public enum CongestionLevel {
        CLEAR,
        LIGHT,
        MODERATE,
        HEAVY,
        SEVERE
    }

    // Attributes
    private String dataId;
    private Location location;
    private String roadSegment;
    private CongestionLevel congestionLevel;
    private double averageSpeedKmh;
    private double expectedTravelTimeMinutes;
    private LocalDateTime timestamp;
    private String additionalInfo;

    /**
     * Default constructor
     */
    public TrafficData() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor with essential parameters
     * 
     * @param dataId          Unique identifier
     * @param location        Location where data was collected
     * @param congestionLevel Congestion level
     * @param averageSpeedKmh Average speed in km/h
     */
    public TrafficData(String dataId, Location location, CongestionLevel congestionLevel,
            double averageSpeedKmh) {
        this.dataId = dataId;
        this.location = location;
        this.congestionLevel = congestionLevel;
        this.averageSpeedKmh = averageSpeedKmh;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Full constructor
     * 
     * @param dataId          Unique identifier
     * @param location        Location where data was collected
     * @param congestionLevel Congestion level
     * @param averageSpeedKmh Average speed in km/h
     * @param timestamp       When data was recorded
     */
    public TrafficData(String dataId, Location location, CongestionLevel congestionLevel,
            double averageSpeedKmh, LocalDateTime timestamp) {
        this.dataId = dataId;
        this.location = location;
        this.congestionLevel = congestionLevel;
        this.averageSpeedKmh = averageSpeedKmh;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getDataId() {
        return dataId;
    }

    public void setDataId(String dataId) {
        this.dataId = dataId;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public CongestionLevel getCongestionLevel() {
        return congestionLevel;
    }

    public void setCongestionLevel(CongestionLevel congestionLevel) {
        this.congestionLevel = congestionLevel;
    }

    public double getAverageSpeedKmh() {
        return averageSpeedKmh;
    }

    public void setAverageSpeedKmh(double averageSpeedKmh) {
        this.averageSpeedKmh = averageSpeedKmh;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getRoadSegment() {
        return roadSegment;
    }

    public void setRoadSegment(String roadSegment) {
        this.roadSegment = roadSegment;
    }

    // Utility Methods

    /**
     * Check if data is recent (less than 5 minutes old)
     * 
     * @return true if data is fresh, false otherwise
     */
    public boolean isRecent() {
        if (timestamp == null)
            return false;
        long minutesAgo = ChronoUnit.MINUTES.between(timestamp, LocalDateTime.now());
        return minutesAgo < 5;
    }

    /**
     * Check if traffic conditions are favorable
     * 
     * @return true if congestion is CLEAR or LIGHT, false otherwise
     */
    public boolean isFavorable() {
        return congestionLevel == CongestionLevel.CLEAR ||
                congestionLevel == CongestionLevel.LIGHT;
    }

    /**
     * Check if traffic conditions are unfavorable
     * 
     * @return true if congestion is HEAVY or SEVERE, false otherwise
     */
    public boolean isUnfavorable() {
        return congestionLevel == CongestionLevel.HEAVY ||
                congestionLevel == CongestionLevel.SEVERE;
    }

    /**
     * Get congestion as numeric value (0.0 to 1.0)
     * 
     * @return Numeric congestion level
     */
    public double getCongestionAsNumeric() {
        switch (congestionLevel) {
            case CLEAR:
                return 0.0;
            case LIGHT:
                return 0.25;
            case MODERATE:
                return 0.5;
            case HEAVY:
                return 0.75;
            case SEVERE:
                return 1.0;
            default:
                return 0.5;
        }
    }

    /**
     * Get traffic status message for users
     * 
     * @return Human-readable status message
     */
    public String getTrafficStatusMessage() {
        switch (congestionLevel) {
            case CLEAR:
                return "Traffic is clear. Good time to travel!";
            case LIGHT:
                return "Light traffic. Travel should be smooth.";
            case MODERATE:
                return "Moderate traffic. Allow extra time.";
            case HEAVY:
                return "Heavy traffic. Expect delays.";
            case SEVERE:
                return "Severe congestion. Consider alternative routes.";
            default:
                return "Traffic conditions unknown.";
        }
    }

    /**
     * Get age of data in minutes
     * 
     * @return Minutes since data was recorded
     */
    public long getAgeInMinutes() {
        if (timestamp == null)
            return Long.MAX_VALUE;
        return ChronoUnit.MINUTES.between(timestamp, LocalDateTime.now());
    }

    /**
     * Check if speed is below typical urban speed limit
     * 
     * @return true if speed < 40 km/h, false otherwise
     */
    public boolean isSlowTraffic() {
        return averageSpeedKmh < 40;
    }

    /**
     * Get congestion icon/emoji
     * 
     * @return Icon representing congestion level
     */
    public String getCongestionIcon() {
        switch (congestionLevel) {
            case CLEAR:
                return "🟢";
            case LIGHT:
                return "🟡";
            case MODERATE:
                return "🟠";
            case HEAVY:
                return "🔴";
            case SEVERE:
                return "⛔";
            default:
                return "❓";
        }
    }

    @Override
    public String toString() {
        return "TrafficData{" +
                "dataId='" + dataId + '\'' +
                ", location=" + location +
                ", congestionLevel=" + congestionLevel +
                ", averageSpeedKmh=" + averageSpeedKmh +
                ", timestamp=" + timestamp +
                ", roadSegment='" + roadSegment + '\'' +
                '}';
    }

    public void setExpectedTravelTimeMinutes(double expectedTravelTimeMinutes) {
    this.expectedTravelTimeMinutes = expectedTravelTimeMinutes;
}

public void setAdditionalInfo(String additionalInfo) {
    this.additionalInfo = additionalInfo;
}

    public double getExpectedTravelTimeMinutes() {
        return expectedTravelTimeMinutes;
    }

        public String getAdditionalInfo() {
        return additionalInfo;
    }

}
