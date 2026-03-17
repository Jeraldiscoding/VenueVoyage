package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents real-time traffic data for a specific location or road segment.
 * Includes congestion level, average speed, and expected travel time.
 */
public class TrafficData {
    // Enum for congestion levels
    public enum CongestionLevel {
        CLEAR, LIGHT, MODERATE, HEAVY, SEVERE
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
     * @param dataId Unique identifier for this traffic data
     * @param location Location where data was collected
     * @param congestionLevel Current congestion level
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
     * @param dataId Unique identifier for this traffic data
     * @param location Location where data was collected
     * @param roadSegment Name or ID of road segment
     * @param congestionLevel Current congestion level
     * @param averageSpeedKmh Average speed in km/h
     * @param expectedTravelTimeMinutes Expected travel time in minutes
     * @param timestamp When this data was recorded
     */
    public TrafficData(String dataId, Location location, String roadSegment, 
                      CongestionLevel congestionLevel, double averageSpeedKmh,
                      double expectedTravelTimeMinutes, LocalDateTime timestamp) {
        this.dataId = dataId;
        this.location = location;
        this.roadSegment = roadSegment;
        this.congestionLevel = congestionLevel;
        this.averageSpeedKmh = averageSpeedKmh;
        this.expectedTravelTimeMinutes = expectedTravelTimeMinutes;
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
    
    public String getRoadSegment() {
        return roadSegment;
    }
    
    public void setRoadSegment(String roadSegment) {
        this.roadSegment = roadSegment;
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
    
    public double getExpectedTravelTimeMinutes() {
        return expectedTravelTimeMinutes;
    }
    
    public void setExpectedTravelTimeMinutes(double expectedTravelTimeMinutes) {
        this.expectedTravelTimeMinutes = expectedTravelTimeMinutes;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getAdditionalInfo() {
        return additionalInfo;
    }
    
    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Checks if traffic data is recent (within last 5 minutes)
     * @return true if data is recent, false otherwise
     */
    public boolean isRecent() {
        if (timestamp == null) return false;
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        return timestamp.isAfter(fiveMinutesAgo);
    }
    
    /**
     * Checks if traffic data is stale (older than 15 minutes)
     * @return true if data is stale, false otherwise
     */
    public boolean isStale() {
        if (timestamp == null) return true;
        LocalDateTime fifteenMinutesAgo = LocalDateTime.now().minusMinutes(15);
        return timestamp.isBefore(fifteenMinutesAgo);
    }
    
    /**
     * Checks if traffic conditions are favorable
     * @return true if congestion is CLEAR or LIGHT
     */
    public boolean isFavorable() {
        return congestionLevel == CongestionLevel.CLEAR || 
               congestionLevel == CongestionLevel.LIGHT;
    }
    
    /**
     * Checks if traffic conditions are poor
     * @return true if congestion is HEAVY or SEVERE
     */
    public boolean isPoorConditions() {
        return congestionLevel == CongestionLevel.HEAVY || 
               congestionLevel == CongestionLevel.SEVERE;
    }
    
    /**
     * Gets congestion level as numeric value (0.0 to 1.0)
     * @return Numeric congestion value
     */
    public double getCongestionAsNumeric() {
        switch (congestionLevel) {
            case CLEAR: return 0.0;
            case LIGHT: return 0.25;
            case MODERATE: return 0.5;
            case HEAVY: return 0.75;
            case SEVERE: return 1.0;
            default: return 0.5;
        }
    }
    
    /**
     * Gets formatted timestamp string
     * @return Formatted timestamp
     */
    public String getFormattedTimestamp() {
        if (timestamp == null) return "N/A";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timestamp.format(formatter);
    }
    
    /**
     * Calculates minutes since data was recorded
     * @return Minutes elapsed
     */
    public long getMinutesSinceRecorded() {
        if (timestamp == null) return -1;
        return java.time.Duration.between(timestamp, LocalDateTime.now()).toMinutes();
    }
    
    /**
     * Gets a human-readable traffic status message
     * @return Status message
     */
    public String getTrafficStatusMessage() {
        StringBuilder msg = new StringBuilder();
        msg.append("Traffic on ").append(roadSegment != null ? roadSegment : "this segment");
        msg.append(" is ").append(congestionLevel.toString().toLowerCase());
        msg.append(" with average speed of ").append(String.format("%.1f", averageSpeedKmh));
        msg.append(" km/h");
        return msg.toString();
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "TrafficData{" +
                "dataId='" + dataId + '\'' +
                ", roadSegment='" + roadSegment + '\'' +
                ", congestionLevel=" + congestionLevel +
                ", averageSpeed=" + String.format("%.1f", averageSpeedKmh) + "km/h" +
                ", timestamp=" + getFormattedTimestamp() +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        TrafficData that = (TrafficData) o;
        
        return dataId != null ? dataId.equals(that.dataId) : that.dataId == null;
    }
    
    @Override
    public int hashCode() {
        return dataId != null ? dataId.hashCode() : 0;
    }
}