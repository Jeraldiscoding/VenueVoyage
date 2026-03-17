package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a travel route from origin to destination.
 * Contains information about travel mode, time, distance, and congestion.
 */
public class Route {
    // Attributes
    private String routeId;
    private Location origin;
    private Location destination;
    private String travelMode;
    private double estimatedTimeMinutes;
    private double distanceKm;
    private List<String> waypoints;
    private double congestionLevel;
    private String routeDescription;
    
    /**
     * Default constructor
     */
    public Route() {
        this.waypoints = new ArrayList<>();
    }
    
    /**
     * Constructor with essential parameters
     * @param routeId Unique identifier for the route
     * @param origin Starting location
     * @param destination Ending location
     * @param travelMode Mode of transport (e.g., "DRIVE", "MRT", "BUS", "WALK")
     */
    public Route(String routeId, Location origin, Location destination, String travelMode) {
        this.routeId = routeId;
        this.origin = origin;
        this.destination = destination;
        this.travelMode = travelMode;
        this.waypoints = new ArrayList<>();
    }
    
    /**
     * Full constructor
     * @param routeId Unique identifier for the route
     * @param origin Starting location
     * @param destination Ending location
     * @param travelMode Mode of transport
     * @param estimatedTimeMinutes Estimated travel time in minutes
     * @param distanceKm Distance in kilometers
     * @param congestionLevel Congestion level (0.0 to 1.0)
     */
    public Route(String routeId, Location origin, Location destination, String travelMode,
                 double estimatedTimeMinutes, double distanceKm, double congestionLevel) {
        this.routeId = routeId;
        this.origin = origin;
        this.destination = destination;
        this.travelMode = travelMode;
        this.estimatedTimeMinutes = estimatedTimeMinutes;
        this.distanceKm = distanceKm;
        this.congestionLevel = congestionLevel;
        this.waypoints = new ArrayList<>();
    }
    
    // Getters and Setters
    
    public String getRouteId() {
        return routeId;
    }
    
    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }
    
    public Location getOrigin() {
        return origin;
    }
    
    public void setOrigin(Location origin) {
        this.origin = origin;
    }
    
    public Location getDestination() {
        return destination;
    }
    
    public void setDestination(Location destination) {
        this.destination = destination;
    }
    
    public String getTravelMode() {
        return travelMode;
    }
    
    public void setTravelMode(String travelMode) {
        this.travelMode = travelMode;
    }
    
    public double getEstimatedTimeMinutes() {
        return estimatedTimeMinutes;
    }
    
    public void setEstimatedTimeMinutes(double estimatedTimeMinutes) {
        this.estimatedTimeMinutes = estimatedTimeMinutes;
    }
    
    public double getDistanceKm() {
        return distanceKm;
    }
    
    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }
    
    public List<String> getWaypoints() {
        return new ArrayList<>(waypoints);
    }
    
    public void setWaypoints(List<String> waypoints) {
        this.waypoints = new ArrayList<>(waypoints);
    }
    
    public double getCongestionLevel() {
        return congestionLevel;
    }
    
    public void setCongestionLevel(double congestionLevel) {
        this.congestionLevel = congestionLevel;
    }
    
    public String getRouteDescription() {
        return routeDescription;
    }
    
    public void setRouteDescription(String routeDescription) {
        this.routeDescription = routeDescription;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Adds a waypoint to the route
     * @param waypoint The waypoint description to add
     */
    public void addWaypoint(String waypoint) {
        waypoints.add(waypoint);
    }
    
    /**
     * Removes a waypoint from the route
     * @param waypoint The waypoint to remove
     * @return true if removed, false if not found
     */
    public boolean removeWaypoint(String waypoint) {
        return waypoints.remove(waypoint);
    }
    
    /**
     * Checks if route has high congestion
     * @return true if congestion level > 0.7, false otherwise
     */
    public boolean isHighlyCongested() {
        return congestionLevel > 0.7;
    }
    
    /**
     * Checks if route has moderate congestion
     * @return true if congestion level between 0.4 and 0.7
     */
    public boolean isModerateCongestion() {
        return congestionLevel >= 0.4 && congestionLevel <= 0.7;
    }
    
    /**
     * Checks if route has low congestion
     * @return true if congestion level < 0.4
     */
    public boolean isLowCongestion() {
        return congestionLevel < 0.4;
    }
    
    /**
     * Gets estimated time in hours and minutes format
     * @return Formatted string (e.g., "1h 30m")
     */
    public String getFormattedEstimatedTime() {
        int hours = (int) (estimatedTimeMinutes / 60);
        int minutes = (int) (estimatedTimeMinutes % 60);
        
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        } else {
            return minutes + "m";
        }
    }
    
    /**
     * Calculates average speed in km/h
     * @return Average speed, or 0 if time is 0
     */
    public double getAverageSpeedKmh() {
        if (estimatedTimeMinutes == 0) return 0;
        return (distanceKm / estimatedTimeMinutes) * 60;
    }
    
    /**
     * Checks if this is a public transport route
     * @return true if travel mode is MRT or BUS
     */
    public boolean isPublicTransport() {
        return "MRT".equalsIgnoreCase(travelMode) || "BUS".equalsIgnoreCase(travelMode);
    }
    
    /**
     * Gets congestion status as string
     * @return "HIGH", "MODERATE", or "LOW"
     */
    public String getCongestionStatus() {
        if (isHighlyCongested()) return "HIGH";
        if (isModerateCongestion()) return "MODERATE";
        return "LOW";
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "Route{" +
                "routeId='" + routeId + '\'' +
                ", travelMode='" + travelMode + '\'' +
                ", estimatedTime=" + getFormattedEstimatedTime() +
                ", distance=" + String.format("%.2f", distanceKm) + "km" +
                ", congestion=" + getCongestionStatus() +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Route route = (Route) o;
        
        return routeId != null ? routeId.equals(route.routeId) : route.routeId == null;
    }
    
    @Override
    public int hashCode() {
        return routeId != null ? routeId.hashCode() : 0;
    }
}