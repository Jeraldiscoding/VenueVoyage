package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a carpark with real-time availability information.
 * Tracks parking lots, availability, and location near event venues.
 */
public class CarPark {
    // Attributes
    private String carparkId;
    private String carparkName;
    private Location location;
    private int totalLots;
    private int availableLots;
    private LocalDateTime lastUpdated;
    private String carparkType;
    private double hourlyRate;
    private boolean isNearVenue;
    
    /**
     * Default constructor
     */
    public CarPark() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential parameters
     * @param carparkId Unique identifier for the carpark
     * @param carparkName Name of the carpark
     * @param location Geographic location
     * @param totalLots Total number of parking lots
     * @param availableLots Currently available lots
     */
    public CarPark(String carparkId, String carparkName, Location location, 
                   int totalLots, int availableLots) {
        this.carparkId = carparkId;
        this.carparkName = carparkName;
        this.location = location;
        this.totalLots = totalLots;
        this.availableLots = availableLots;
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Full constructor
     * @param carparkId Unique identifier
     * @param carparkName Carpark name
     * @param location Geographic location
     * @param totalLots Total parking lots
     * @param availableLots Available lots
     * @param carparkType Type (e.g., "COVERED", "OPEN", "MULTI-STOREY")
     * @param hourlyRate Parking rate per hour
     * @param isNearVenue Whether carpark is near an event venue
     */
    public CarPark(String carparkId, String carparkName, Location location, 
                   int totalLots, int availableLots, String carparkType, 
                   double hourlyRate, boolean isNearVenue) {
        this.carparkId = carparkId;
        this.carparkName = carparkName;
        this.location = location;
        this.totalLots = totalLots;
        this.availableLots = availableLots;
        this.carparkType = carparkType;
        this.hourlyRate = hourlyRate;
        this.isNearVenue = isNearVenue;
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
        this.availableLots = availableLots;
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
    
    public boolean isNearVenue() {
        return isNearVenue;
    }
    
    public void setNearVenue(boolean nearVenue) {
        isNearVenue = nearVenue;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Checks if carpark has available parking
     * @return true if available lots > 0, false otherwise
     */
    public boolean hasAvailableParking() {
        return availableLots > 0;
    }
    
    /**
     * Checks if carpark is nearly full (>90% occupied)
     * @return true if nearly full, false otherwise
     */
    public boolean isNearlyFull() {
        if (totalLots == 0) return true;
        double occupancyRate = 1.0 - ((double) availableLots / totalLots);
        return occupancyRate > 0.9;
    }
    
    /**
     * Checks if carpark is full
     * @return true if no available lots, false otherwise
     */
    public boolean isFull() {
        return availableLots <= 0;
    }
    
    /**
     * Gets occupancy rate as percentage
     * @return Occupancy rate (0.0 to 1.0)
     */
    public double getOccupancyRate() {
        if (totalLots == 0) return 1.0;
        return 1.0 - ((double) availableLots / totalLots);
    }
    
    /**
     * Gets occupancy percentage as integer
     * @return Occupancy percentage (0-100)
     */
    public int getOccupancyPercentage() {
        return (int) (getOccupancyRate() * 100);
    }
    
    /**
     * Gets availability percentage as integer
     * @return Availability percentage (0-100)
     */
    public int getAvailabilityPercentage() {
        if (totalLots == 0) return 0;
        return (int) (((double) availableLots / totalLots) * 100);
    }
    
    /**
     * Checks if availability data is recent (within last 10 minutes)
     * @return true if recent, false otherwise
     */
    public boolean isDataRecent() {
        if (lastUpdated == null) return false;
        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);
        return lastUpdated.isAfter(tenMinutesAgo);
    }
    
    /**
     * Updates the available lots count
     * @param newAvailableLots New count of available lots
     */
    public void updateAvailability(int newAvailableLots) {
        this.availableLots = Math.max(0, Math.min(newAvailableLots, totalLots));
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Simulates a car parking (decreases available lots)
     * @return true if successful, false if full
     */
    public boolean parkCar() {
        if (availableLots > 0) {
            availableLots--;
            lastUpdated = LocalDateTime.now();
            return true;
        }
        return false;
    }
    
    /**
     * Simulates a car leaving (increases available lots)
     * @return true if successful, false if already at capacity
     */
    public boolean leaveCar() {
        if (availableLots < totalLots) {
            availableLots++;
            lastUpdated = LocalDateTime.now();
            return true;
        }
        return false;
    }
    
    /**
     * Calculates distance from this carpark to a location
     * @param destination The destination location
     * @return Distance in kilometers, or -1 if location not set
     */
    public double distanceTo(Location destination) {
        if (this.location == null || destination == null) return -1;
        return this.location.distanceTo(destination);
    }
    
    /**
     * Gets formatted last updated time
     * @return Formatted timestamp string
     */
    public String getFormattedLastUpdated() {
        if (lastUpdated == null) return "Unknown";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return lastUpdated.format(formatter);
    }
    
    /**
     * Gets availability status message
     * @return Status message for users
     */
    public String getAvailabilityStatusMessage() {
        if (isFull()) {
            return carparkName + " is currently full";
        } else if (isNearlyFull()) {
            return carparkName + " is nearly full - only " + availableLots + " lot(s) available";
        } else if (availableLots < 10) {
            return carparkName + " has limited availability - " + availableLots + " lot(s) available";
        } else {
            return carparkName + " has good availability - " + availableLots + " lot(s) available";
        }
    }
    
    /**
     * Recommends this carpark based on availability
     * @return true if recommended (>20% availability), false otherwise
     */
    public boolean isRecommended() {
        return getAvailabilityPercentage() > 20;
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "CarPark{" +
                "carparkId='" + carparkId + '\'' +
                ", carparkName='" + carparkName + '\'' +
                ", availableLots=" + availableLots + "/" + totalLots +
                ", occupancy=" + getOccupancyPercentage() + "%" +
                ", type='" + carparkType + '\'' +
                ", lastUpdated=" + getFormattedLastUpdated() +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        CarPark carPark = (CarPark) o;
        
        return carparkId != null ? carparkId.equals(carPark.carparkId) : carPark.carparkId == null;
    }
    
    @Override
    public int hashCode() {
        return carparkId != null ? carparkId.hashCode() : 0;
    }
}