package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents the passenger load on public transport (MRT or Bus).
 * Indicates how crowded a station, bus stop, or vehicle is.
 */
public class TransportLoad {
    // Enum for vehicle types
    public enum VehicleType {
        MRT, BUS, TAXI
    }
    
    // Enum for load levels
    public enum LoadLevel {
        LOW, MODERATE, HIGH, FULL
    }
    
    // Attributes
    private String loadId;
    private String stationId;
    private String stationName;
    private Location location;
    private VehicleType vehicleType;
    private double loadPercentage;
    private LoadLevel loadLevel;
    private LocalDateTime timestamp;
    private int estimatedPassengers;
    private int vehicleCapacity;
    
    /**
     * Default constructor
     */
    public TransportLoad() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential parameters
     * @param loadId Unique identifier for this load data
     * @param stationId Station or stop ID
     * @param vehicleType Type of vehicle (MRT or BUS)
     * @param loadPercentage Load as percentage (0.0 to 1.0)
     */
    public TransportLoad(String loadId, String stationId, VehicleType vehicleType, 
                        double loadPercentage) {
        this.loadId = loadId;
        this.stationId = stationId;
        this.vehicleType = vehicleType;
        this.loadPercentage = loadPercentage;
        this.loadLevel = calculateLoadLevel(loadPercentage);
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Full constructor
     * @param loadId Unique identifier for this load data
     * @param stationId Station or stop ID
     * @param stationName Station or stop name
     * @param location Geographic location
     * @param vehicleType Type of vehicle
     * @param loadPercentage Load as percentage (0.0 to 1.0)
     * @param estimatedPassengers Estimated number of passengers
     * @param vehicleCapacity Maximum capacity
     */
    public TransportLoad(String loadId, String stationId, String stationName, 
                        Location location, VehicleType vehicleType, double loadPercentage,
                        int estimatedPassengers, int vehicleCapacity) {
        this.loadId = loadId;
        this.stationId = stationId;
        this.stationName = stationName;
        this.location = location;
        this.vehicleType = vehicleType;
        this.loadPercentage = loadPercentage;
        this.loadLevel = calculateLoadLevel(loadPercentage);
        this.estimatedPassengers = estimatedPassengers;
        this.vehicleCapacity = vehicleCapacity;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    
    public String getLoadId() {
        return loadId;
    }
    
    public void setLoadId(String loadId) {
        this.loadId = loadId;
    }
    
    public String getStationId() {
        return stationId;
    }
    
    public void setStationId(String stationId) {
        this.stationId = stationId;
    }
    
    public String getStationName() {
        return stationName;
    }
    
    public void setStationName(String stationName) {
        this.stationName = stationName;
    }
    
    public Location getLocation() {
        return location;
    }
    
    public void setLocation(Location location) {
        this.location = location;
    }
    
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    
    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }
    
    public double getLoadPercentage() {
        return loadPercentage;
    }
    
    public void setLoadPercentage(double loadPercentage) {
        this.loadPercentage = loadPercentage;
        this.loadLevel = calculateLoadLevel(loadPercentage);
    }
    
    public LoadLevel getLoadLevel() {
        return loadLevel;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public int getEstimatedPassengers() {
        return estimatedPassengers;
    }
    
    public void setEstimatedPassengers(int estimatedPassengers) {
        this.estimatedPassengers = estimatedPassengers;
    }
    
    public int getVehicleCapacity() {
        return vehicleCapacity;
    }
    
    public void setVehicleCapacity(int vehicleCapacity) {
        this.vehicleCapacity = vehicleCapacity;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Calculates load level based on percentage
     * @param percentage Load percentage (0.0 to 1.0)
     * @return Corresponding LoadLevel
     */
    private LoadLevel calculateLoadLevel(double percentage) {
        if (percentage < 0.3) return LoadLevel.LOW;
        if (percentage < 0.6) return LoadLevel.MODERATE;
        if (percentage < 0.9) return LoadLevel.HIGH;
        return LoadLevel.FULL;
    }
    
    /**
     * Checks if transport is crowded (HIGH or FULL)
     * @return true if crowded, false otherwise
     */
    public boolean isCrowded() {
        return loadLevel == LoadLevel.HIGH || loadLevel == LoadLevel.FULL;
    }
    
    /**
     * Checks if transport has available space (LOW or MODERATE)
     * @return true if space available, false otherwise
     */
    public boolean hasAvailableSpace() {
        return loadLevel == LoadLevel.LOW || loadLevel == LoadLevel.MODERATE;
    }
    
    /**
     * Checks if data is recent (within last 5 minutes)
     * @return true if recent, false otherwise
     */
    public boolean isRecent() {
        if (timestamp == null) return false;
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        return timestamp.isAfter(fiveMinutesAgo);
    }
    
    /**
     * Gets remaining capacity
     * @return Number of spaces available
     */
    public int getRemainingCapacity() {
        return vehicleCapacity - estimatedPassengers;
    }
    
    /**
     * Gets load percentage as integer (0-100)
     * @return Load percentage
     */
    public int getLoadPercentageAsInt() {
        return (int) (loadPercentage * 100);
    }
    
    /**
     * Gets formatted timestamp
     * @return Formatted timestamp string
     */
    public String getFormattedTimestamp() {
        if (timestamp == null) return "N/A";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return timestamp.format(formatter);
    }
    
    /**
     * Gets a user-friendly load status message
     * @return Status message
     */
    public String getLoadStatusMessage() {
        String vehicle = vehicleType.toString();
        String station = stationName != null ? stationName : stationId;
        
        switch (loadLevel) {
            case LOW:
                return vehicle + " at " + station + " has plenty of space";
            case MODERATE:
                return vehicle + " at " + station + " is moderately crowded";
            case HIGH:
                return vehicle + " at " + station + " is very crowded";
            case FULL:
                return vehicle + " at " + station + " is at full capacity";
            default:
                return vehicle + " at " + station + " status unknown";
        }
    }
    
    /**
     * Recommends whether to use this transport option
     * @return true if recommended (not too crowded), false otherwise
     */
    public boolean isRecommended() {
        return loadLevel != LoadLevel.FULL && loadPercentage < 0.8;
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "TransportLoad{" +
                "stationId='" + stationId + '\'' +
                ", stationName='" + stationName + '\'' +
                ", vehicleType=" + vehicleType +
                ", loadLevel=" + loadLevel +
                ", loadPercentage=" + getLoadPercentageAsInt() + "%" +
                ", timestamp=" + getFormattedTimestamp() +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        TransportLoad that = (TransportLoad) o;
        
        return loadId != null ? loadId.equals(that.loadId) : that.loadId == null;
    }
    
    @Override
    public int hashCode() {
        return loadId != null ? loadId.hashCode() : 0;
    }
}