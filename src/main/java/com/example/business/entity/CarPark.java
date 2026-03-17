package com.example.business.entity;

import java.time.LocalDateTime;

/**
 * Represents parking facilities with real-time availability.
 * Contains information about parking capacity and current availability.
 */
public class CarPark {
    // Attributes
    private String carparkId;
    private String carparkName;
    private Location location;
    private int totalLots;
    private int availableLots;
    private LocalDateTime lastUpdated;
    private String carparkType; // "SURFACE", "MULTISTOREY", "BASEMENT"
    private double hourlyRate;

    /**
     * Default constructor
     */
    public CarPark() {
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Full constructor
     * 
     * @param carparkId     Unique identifier
     * @param carparkName   Name of carpark
     * @param location      Geographic location
     * @param totalLots     Total parking spaces
     * @param availableLots Currently available spaces
     * @param carparkType   Type of carpark
     * @param hourlyRate    Hourly parking rate
     */
    public CarPark(String carparkId, String carparkName, Location location,
            int totalLots, int availableLots, String carparkType, double hourlyRate) {
        this.carparkId = carparkId;
        this.carparkName = carparkName;
        this.location = location;
        this.totalLots = totalLots;
        this.availableLots = availableLots;
        this.carparkType = carparkType;
        this.hourlyRate = hourlyRate;
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and Setters
    public String getCarparkId() {
        return carparkId;
    }

    public void setCarparkId(String carparkId) {
        this.carparkId = carparkId;
    }

    public String getCarparkName() {
        return carparkName;
    }

    public void setCarparkName(String carparkName) {
        this.carparkName = carparkName;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public int getTotalLots() {
        return totalLots;
    }

    public void setTotalLots(int totalLots) {
        this.totalLots = totalLots;
    }

    public int getAvailableLots() {
        return availableLots;
    }

    public void setAvailableLots(int availableLots) {
        this.availableLots = Math.max(0, Math.min(availableLots, totalLots));
        this.lastUpdated = LocalDateTime.now();
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getCarparkType() {
        return carparkType;
    }

    public void setCarparkType(String carparkType) {
        this.carparkType = carparkType;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    // Utility Methods

    /**
     * Check if parking is available
     * 
     * @return true if available lots > 0, false otherwise
     */
    public boolean hasAvailableParking() {
        return availableLots > 0;
    }

    /**
     * Check if carpark is nearly full (< 10% available)
     * 
     * @return true if occupancy > 90%, false otherwise
     */
    public boolean isNearlyFull() {
        if (totalLots == 0)
            return true;
        return getOccupancyPercentage() > 90;
    }

    public boolean isFull() {
        return availableLots == 0;
    }

    /**
     * Check if carpark is empty (< 10% occupied)
     * 
     * @return true if occupancy < 10%, false otherwise
     */
    public boolean isNearlyEmpty() {
        if (totalLots == 0)
            return false;
        return getOccupancyPercentage() < 10;
    }

    /**
     * Get occupancy percentage
     * 
     * @return Occupancy percentage (0-100)
     */
    public int getOccupancyPercentage() {
        if (totalLots == 0)
            return 0;
        int occupied = totalLots - availableLots;
        return (int) ((occupied * 100.0) / totalLots);
    }

    /**
     * Get availability percentage
     * 
     * @return Availability percentage (0-100)
     */
    public int getAvailabilityPercentage() {
        if (totalLots == 0)
            return 0;
        return (int) ((availableLots * 100.0) / totalLots);
    }

    /**
     * Update availability with new count
     * 
     * @param newAvailableLots New available lot count
     */
    public void updateAvailability(int newAvailableLots) {
        setAvailableLots(newAvailableLots);
    }

    /**
     * Get availability status message for users
     * 
     * @return Human-readable status message
     */
    public String getAvailabilityStatusMessage() {
        if (!hasAvailableParking()) {
            return "Full - No spaces available";
        } else if (isNearlyFull()) {
            return "Limited availability - " + availableLots + " spaces left";
        } else if (availableLots < 10) {
            return "Few spaces remaining - " + availableLots + " spaces";
        } else {
            return "Available - " + availableLots + " spaces";
        }
    }

    /**
     * Get availability icon/emoji
     * 
     * @return Icon representing availability status
     */
    public String getAvailabilityIcon() {
        if (!hasAvailableParking()) {
            return "🔴";
        } else if (isNearlyFull()) {
            return "🟠";
        } else if (getAvailabilityPercentage() < 30) {
            return "🟡";
        } else {
            return "🟢";
        }
    }

    /**
     * Calculate distance from a given location
     * 
     * @param userLocation User's location
     * @return Distance in kilometers
     */
    public double distanceFrom(Location userLocation) {
        if (location == null || userLocation == null) {
            return 0.0;
        }
        return location.distanceTo(userLocation);
    }

    /**
     * Get formatted hourly rate
     * 
     * @return Formatted rate string (e.g., "$2.50/hr")
     */
    public String getFormattedHourlyRate() {
        return String.format("$%.2f/hr", hourlyRate);
    }

    @Override
    public String toString() {
        return "CarPark{" +
                "carparkId='" + carparkId + '\'' +
                ", carparkName='" + carparkName + '\'' +
                ", location=" + location +
                ", totalLots=" + totalLots +
                ", availableLots=" + availableLots +
                ", lastUpdated=" + lastUpdated +
                ", carparkType='" + carparkType + '\'' +
                ", hourlyRate=" + hourlyRate +
                '}';
    }
}
