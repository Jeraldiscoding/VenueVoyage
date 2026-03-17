package com.example.business.entity;

/**
 * Represents geographical coordinates and address information.
 * Used to specify locations for events, venues, users, and routes.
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
     * Constructor with coordinates and address
     * @param latitude Latitude coordinate
     * @param longitude Longitude coordinate
     * @param address Human-readable address
     */
    public Location(double latitude, double longitude, String address) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }
    
    /**
     * Constructor with coordinates only
     * @param latitude Latitude coordinate
     * @param longitude Longitude coordinate
     */
    public Location(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    // Getters and Setters
    public double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    
    public double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    // Utility Methods
    
    /**
     * Calculate distance to another location using Haversine formula
     * @param other The other location
     * @return Distance in kilometers
     */
    public double distanceTo(Location other) {
        if (other == null) {
            return 0.0;
        }
        
        final int EARTH_RADIUS = 6371; // kilometers
        
        double latDistance = Math.toRadians(other.latitude - this.latitude);
        double lonDistance = Math.toRadians(other.longitude - this.longitude);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(this.latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }
    
    /**
     * Check if this location is within a certain radius of another location
     * @param other The other location
     * @param radiusKm Radius in kilometers
     * @return true if within radius, false otherwise
     */
    public boolean isWithinRadius(Location other, double radiusKm) {
        return distanceTo(other) <= radiusKm;
    }
    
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
        return Double.compare(location.latitude, latitude) == 0 &&
               Double.compare(location.longitude, longitude) == 0;
    }
    
    @Override
    public int hashCode() {
        int result = 17;
        long latBits = Double.doubleToLongBits(latitude);
        long lonBits = Double.doubleToLongBits(longitude);
        result = 31 * result + (int) (latBits ^ (latBits >>> 32));
        result = 31 * result + (int) (lonBits ^ (lonBits >>> 32));
        return result;
    }
}
