package com.example.business.entity;

/**
 * Represents travel routes with timing and congestion information.
 * Supports different travel modes (drive, MRT, bus, walk).
 */
public class Route {
    // Attributes
    private String routeId;
    private Location origin;
    private Location destination;
    private String travelMode; // "DRIVE", "MRT", "BUS", "WALK"
    private double distanceKm;
    private double estimatedTimeMinutes;
    private double congestionLevel; // 0.0 to 1.0
    private String routeDescription;

    /**
     * Default constructor
     */
    public Route() {
    }

    /**
     * Constructor with essential parameters
     * 
     * @param routeId     Unique identifier
     * @param origin      Starting point
     * @param destination Ending point
     * @param travelMode  Mode of travel
     */
    public Route(String routeId, Location origin, Location destination, String travelMode) {
        this.routeId = routeId;
        this.origin = origin;
        this.destination = destination;
        this.travelMode = travelMode;
    }

    /**
     * Full constructor
     * 
     * @param routeId              Unique identifier
     * @param origin               Starting point
     * @param destination          Ending point
     * @param travelMode           Mode of travel
     * @param distanceKm           Distance in kilometers
     * @param estimatedTimeMinutes Estimated travel time
     * @param congestionLevel      Congestion level (0.0 to 1.0)
     */
    public Route(String routeId, Location origin, Location destination, String travelMode,
            double distanceKm, double estimatedTimeMinutes, double congestionLevel) {
        this.routeId = routeId;
        this.origin = origin;
        this.destination = destination;
        this.travelMode = travelMode;
        this.distanceKm = distanceKm;
        this.estimatedTimeMinutes = estimatedTimeMinutes;
        this.congestionLevel = congestionLevel;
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

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public double getEstimatedTimeMinutes() {
        return estimatedTimeMinutes;
    }

    public void setEstimatedTimeMinutes(double estimatedTimeMinutes) {
        this.estimatedTimeMinutes = estimatedTimeMinutes;
    }

    public double getCongestionLevel() {
        return congestionLevel;
    }

    public void setCongestionLevel(double congestionLevel) {
        this.congestionLevel = Math.max(0.0, Math.min(1.0, congestionLevel));
    }

    public String getRouteDescription() {
        return routeDescription;
    }

    public void setRouteDescription(String routeDescription) {
        this.routeDescription = routeDescription;
    }

    // Utility Methods

    /**
     * Check if route is highly congested
     * 
     * @return true if congestion level > 0.7, false otherwise
     */
    public boolean isHighlyCongested() {
        return congestionLevel > 0.7;
    }

    /**
     * Get formatted estimated time (e.g., "1h 30m")
     * 
     * @return Formatted time string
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
     * Calculate average speed along the route
     * 
     * @return Average speed in km/h
     */
    public double getAverageSpeedKmh() {
        if (estimatedTimeMinutes == 0)
            return 0.0;
        return (distanceKm / estimatedTimeMinutes) * 60;
    }

    /**
     * Check if route uses public transport
     * 
     * @return true if mode is MRT or BUS, false otherwise
     */
    public boolean isPublicTransport() {
        return "MRT".equalsIgnoreCase(travelMode) || "BUS".equalsIgnoreCase(travelMode);
    }

    /**
     * Check if route is for driving
     * 
     * @return true if mode is DRIVE, false otherwise
     */
    public boolean isDriving() {
        return "DRIVE".equalsIgnoreCase(travelMode);
    }

    /**
     * Check if route is for walking
     * 
     * @return true if mode is WALK, false otherwise
     */
    public boolean isWalking() {
        return "WALK".equalsIgnoreCase(travelMode);
    }

    /**
     * Get congestion level description
     * 
     * @return String describing congestion ("Clear", "Light", "Moderate", "Heavy",
     *         "Severe")
     */
    public String getCongestionDescription() {
        if (congestionLevel < 0.2)
            return "Clear";
        if (congestionLevel < 0.4)
            return "Light";
        if (congestionLevel < 0.6)
            return "Moderate";
        if (congestionLevel < 0.8)
            return "Heavy";
        return "Severe";
    }

    /**
     * Get travel mode icon/emoji
     * 
     * @return Icon representing travel mode
     */
    public String getTravelModeIcon() {
        switch (travelMode.toUpperCase()) {
            case "DRIVE":
                return "🚗";
            case "MRT":
                return "🚇";
            case "BUS":
                return "🚌";
            case "WALK":
                return "🚶";
            default:
                return "📍";
        }
    }

    @Override
    public String toString() {
        return "Route{" +
                "routeId='" + routeId + '\'' +
                ", origin=" + origin +
                ", destination=" + destination +
                ", travelMode='" + travelMode + '\'' +
                ", distanceKm=" + distanceKm +
                ", estimatedTimeMinutes=" + estimatedTimeMinutes +
                ", congestionLevel=" + congestionLevel +
                '}';
    }
}
