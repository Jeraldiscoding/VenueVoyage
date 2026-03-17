package com.example.business.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents event locations such as stadiums, concert halls, or arenas.
 * Contains information about venue facilities and parking capacity.
 */
public class Venue {
    // Attributes
    private String venueId;
    private String name;
    private String address;
    private Location coordinates;
    private int parkingCapacity;
    private List<String> facilities;
    private String venueType;

    /**
     * Default constructor
     */
    public Venue() {
        this.facilities = new ArrayList<>();
    }

    /**
     * Constructor with essential parameters
     * 
     * @param venueId     Unique identifier
     * @param name        Venue name
     * @param address     Street address
     * @param coordinates Geographic location
     */
    public Venue(String venueId, String name, String address, Location coordinates) {
        this.venueId = venueId;
        this.name = name;
        this.address = address;
        this.coordinates = coordinates;
        this.facilities = new ArrayList<>();
    }

    /**
     * Full constructor
     * 
     * @param venueId         Unique identifier
     * @param name            Venue name
     * @param address         Street address
     * @param coordinates     Geographic location
     * @param parkingCapacity Number of parking spaces
     */
    public Venue(String venueId, String name, String address, Location coordinates, int parkingCapacity) {
        this.venueId = venueId;
        this.name = name;
        this.address = address;
        this.coordinates = coordinates;
        this.parkingCapacity = parkingCapacity;
        this.facilities = new ArrayList<>();
    }

    // Getters and Setters
    public String getVenueId() {
        return venueId;
    }

    public void setVenueId(String venueId) {
        this.venueId = venueId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Location getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Location coordinates) {
        this.coordinates = coordinates;
    }

    public int getParkingCapacity() {
        return parkingCapacity;
    }

    public void setParkingCapacity(int parkingCapacity) {
        this.parkingCapacity = parkingCapacity;
    }

    public List<String> getFacilities() {
        return new ArrayList<>(facilities); // Defensive copy
    }

    public void setFacilities(List<String> facilities) {
        this.facilities = new ArrayList<>(facilities); // Defensive copy
    }

    // Utility Methods

    /**
     * Add a facility to the venue
     * 
     * @param facility Facility name (e.g., "Parking", "WiFi", "Food Court")
     */
    public void addFacility(String facility) {
        if (facility != null && !facility.trim().isEmpty() && !facilities.contains(facility)) {
            facilities.add(facility);
        }
    }

    /**
     * Remove a facility from the venue
     * 
     * @param facility Facility name to remove
     */
    public void removeFacility(String facility) {
        facilities.remove(facility);
    }

    /**
     * Check if venue has parking available
     * 
     * @return true if parking capacity > 0, false otherwise
     */
    public boolean hasParkingAvailable() {
        return parkingCapacity > 0;
    }

    /**
     * Check if venue has a specific facility
     * 
     * @param facility Facility name to check
     * @return true if facility exists, false otherwise
     */
    public boolean hasFacility(String facility) {
        return facilities.contains(facility);
    }

    /**
     * Calculate distance from a given location
     * 
     * @param location Location to calculate distance from
     * @return Distance in kilometers
     */
    public double distanceFrom(Location location) {
        if (coordinates == null || location == null) {
            return 0.0;
        }
        return coordinates.distanceTo(location);
    }

    @Override
    public String toString() {
        return "Venue{" +
                "venueId='" + venueId + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", coordinates=" + coordinates +
                ", parkingCapacity=" + parkingCapacity +
                ", facilities=" + facilities +
                '}';
    }

    public String getVenueType() {
    return venueType;
}

public void setVenueType(String venueType) {
    this.venueType = venueType;
}
}
