package com.example.business.entity;

import java.time.LocalDateTime;

/**
 * Represents passenger loads on public transport (MRT/Bus).
 * Contains information about crowd levels and capacity.
 */
public class TransportLoad {
    // Enums
    public enum VehicleType {
        MRT,
        BUS
    }

    public enum LoadLevel {
        LOW,
        MODERATE,
        HIGH,
        FULL
    }

    // Attributes
    private String loadId;
    private String stationId;
    private VehicleType vehicleType;
    private double loadPercentage; // 0.0 to 1.0
    private LoadLevel loadLevel;
    private LocalDateTime timestamp;
    private String stationName;
    private String lineName;
    private Location location;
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
     * 
     * @param loadId         Unique identifier
     * @param stationId      Station or stop ID
     * @param vehicleType    MRT or BUS
     * @param loadPercentage Load percentage (0.0 to 1.0)
     */
    public TransportLoad(String loadId, String stationId, VehicleType vehicleType,
            double loadPercentage) {
        this.loadId = loadId;
        this.stationId = stationId;
        this.vehicleType = vehicleType;
        this.loadPercentage = Math.max(0.0, Math.min(1.0, loadPercentage));
        this.loadLevel = calculateLoadLevel(loadPercentage);
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Full constructor
     * 
     * @param loadId         Unique identifier
     * @param stationId      Station or stop ID
     * @param vehicleType    MRT or BUS
     * @param loadPercentage Load percentage (0.0 to 1.0)
     * @param stationName    Name of station
     * @param lineName       Name of line (e.g., "North-South Line", "Bus 123")
     */
    public TransportLoad(String loadId, String stationId, VehicleType vehicleType,
            double loadPercentage, String stationName, String lineName) {
        this.loadId = loadId;
        this.stationId = stationId;
        this.vehicleType = vehicleType;
        this.loadPercentage = Math.max(0.0, Math.min(1.0, loadPercentage));
        this.loadLevel = calculateLoadLevel(loadPercentage);
        this.stationName = stationName;
        this.lineName = lineName;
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
        this.loadPercentage = Math.max(0.0, Math.min(1.0, loadPercentage));
        this.loadLevel = calculateLoadLevel(this.loadPercentage);
    }

    public LoadLevel getLoadLevel() {
        return loadLevel;
    }

    public void setLoadLevel(LoadLevel loadLevel) {
        this.loadLevel = loadLevel;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public String getLineName() {
        return lineName;
    }

    public void setLineName(String lineName) {
        this.lineName = lineName;
    }

    // Utility Methods

    /**
     * Calculate load level from load percentage
     * 
     * @param percentage Load percentage (0.0 to 1.0)
     * @return LoadLevel enum
     */
    private LoadLevel calculateLoadLevel(double percentage) {
        if (percentage < 0.3)
            return LoadLevel.LOW;
        if (percentage < 0.6)
            return LoadLevel.MODERATE;
        if (percentage < 0.9)
            return LoadLevel.HIGH;
        return LoadLevel.FULL;
    }

    /**
     * Check if transport is crowded
     * 
     * @return true if load level is HIGH or FULL, false otherwise
     */
    public boolean isCrowded() {
        return loadLevel == LoadLevel.HIGH || loadLevel == LoadLevel.FULL;
    }

    /**
     * Check if transport has available space
     * 
     * @return true if load level is LOW or MODERATE, false otherwise
     */
    public boolean hasAvailableSpace() {
        return loadLevel == LoadLevel.LOW || loadLevel == LoadLevel.MODERATE;
    }

    /**
     * Check if transport is at full capacity
     * 
     * @return true if load level is FULL, false otherwise
     */
    public boolean isFull() {
        return loadLevel == LoadLevel.FULL;
    }

    /**
     * Get load status message for users
     * 
     * @return Human-readable status message
     */
    public String getLoadStatusMessage() {
        switch (loadLevel) {
            case LOW:
                return "Plenty of space available. Good time to travel!";
            case MODERATE:
                return "Moderate crowd. Comfortable travel expected.";
            case HIGH:
                return "High crowd levels. May be standing room only.";
            case FULL:
                return "Very crowded. Consider waiting for next service.";
            default:
                return "Load information unavailable.";
        }
    }

    /**
     * Get load percentage as integer (0-100)
     * 
     * @return Load percentage
     */
    public int getLoadPercentageInt() {
        return (int) (loadPercentage * 100);
    }

    /**
     * Get load icon/emoji
     * 
     * @return Icon representing load level
     */
    public String getLoadIcon() {
        switch (loadLevel) {
            case LOW:
                return "🟢";
            case MODERATE:
                return "🟡";
            case HIGH:
                return "🟠";
            case FULL:
                return "🔴";
            default:
                return "❓";
        }
    }

    /**
     * Get vehicle type icon/emoji
     * 
     * @return Icon representing vehicle type
     */
    public String getVehicleIcon() {
        return vehicleType == VehicleType.MRT ? "🚇" : "🚌";
    }

    @Override
    public String toString() {
        return "TransportLoad{" +
                "loadId='" + loadId + '\'' +
                ", stationId='" + stationId + '\'' +
                ", vehicleType=" + vehicleType +
                ", loadPercentage=" + loadPercentage +
                ", loadLevel=" + loadLevel +
                ", timestamp=" + timestamp +
                ", stationName='" + stationName + '\'' +
                ", lineName='" + lineName + '\'' +
                '}';
    }

    public Location getLocation() {
    return location;
}

public void setLocation(Location location) {
    this.location = location;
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

}
