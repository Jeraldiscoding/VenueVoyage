package entity;

/**
 * Represents a geographical location with latitude and longitude coordinates.
 * This class is used across multiple entities for location tracking and mapping.
 */
public class Location {
    // Attributes
    private double latitude;
    private double longitude;
    private String address;
    
    /**
     * Default constructor
     */
    public Location() {
    }
    
    /**
     * Constructor with coordinates
     * @param latitude The latitude coordinate
     * @param longitude The longitude coordinate
     */
    public Location(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    /**
     * Constructor with coordinates and address
     * @param latitude The latitude coordinate
     * @param longitude The longitude coordinate
     * @param address The human-readable address
     */
    public Location(double latitude, double longitude, String address) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }
    
    // Getters and Setters
    
    /**
     * Gets the latitude
     * @return latitude coordinate
     */
    public double getLatitude() {
        return latitude;
    }
    
    /**
     * Sets the latitude
     * @param latitude The latitude coordinate to set
     */
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    
    /**
     * Gets the longitude
     * @return longitude coordinate
     */
    public double getLongitude() {
        return longitude;
    }
    
    /**
     * Sets the longitude
     * @param longitude The longitude coordinate to set
     */
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    /**
     * Gets the address
     * @return The human-readable address
     */
    public String getAddress() {
        return address;
    }
    
    /**
     * Sets the address
     * @param address The human-readable address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Calculates the distance between this location and another location using Haversine formula
     * @param other The other location
     * @return Distance in kilometers
     */
    public double distanceTo(Location other) {
        final double EARTH_RADIUS_KM = 6371.0;
        
        double lat1Rad = Math.toRadians(this.latitude);
        double lat2Rad = Math.toRadians(other.latitude);
        double deltaLat = Math.toRadians(other.latitude - this.latitude);
        double deltaLon = Math.toRadians(other.longitude - this.longitude);
        
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }
    
    /**
     * Checks if this location is within a specified radius of another location
     * @param other The other location
     * @param radiusKm The radius in kilometers
     * @return true if within radius, false otherwise
     */
    public boolean isWithinRadius(Location other, double radiusKm) {
        return distanceTo(other) <= radiusKm;
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "Location{" +
                "latitude=" + latitude +
                ", longitude=" + longitude +
                ", address='" + address + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Location location = (Location) o;
        
        if (Double.compare(location.latitude, latitude) != 0) return false;
        return Double.compare(location.longitude, longitude) == 0;
    }
    
    @Override
    public int hashCode() {
        int result;
        long temp;
        temp = Double.doubleToLongBits(latitude);
        result = (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(longitude);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        return result;
    }
}