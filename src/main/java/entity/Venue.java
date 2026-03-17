package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a venue where events take place.
 * Physical locations like stadiums, concert halls, or arenas.
 */
public class Venue {
    // Attributes
    private String venueId;
    private String name;
    private String address;
    private Location coordinates;
    private int parkingCapacity;
    private String venueType;
    private List<String> facilities;
    
    /**
     * Default constructor
     */
    public Venue() {
        this.facilities = new ArrayList<>();
    }
    
    /**
     * Constructor with essential parameters
     * @param venueId Unique identifier for the venue
     * @param name Name of the venue
     * @param address Physical address
     * @param coordinates Geographic coordinates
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
     * @param venueId Unique identifier for the venue
     * @param name Name of the venue
     * @param address Physical address
     * @param coordinates Geographic coordinates
     * @param parkingCapacity Number of parking spaces available
     * @param venueType Type of venue (e.g., "Stadium", "Concert Hall")
     */
    public Venue(String venueId, String name, String address, Location coordinates, 
                 int parkingCapacity, String venueType) {
        this.venueId = venueId;
        this.name = name;
        this.address = address;
        this.coordinates = coordinates;
        this.parkingCapacity = parkingCapacity;
        this.venueType = venueType;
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
    
    public String getVenueType() {
        return venueType;
    }
    
    public void setVenueType(String venueType) {
        this.venueType = venueType;
    }
    
    public List<String> getFacilities() {
        return new ArrayList<>(facilities);
    }
    
    public void setFacilities(List<String> facilities) {
        this.facilities = new ArrayList<>(facilities);
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Adds a facility to the venue
     * @param facility The facility to add (e.g., "Parking", "Restrooms")
     */
    public void addFacility(String facility) {
        if (!facilities.contains(facility)) {
            facilities.add(facility);
        }
    }
    
    /**
     * Removes a facility from the venue
     * @param facility The facility to remove
     * @return true if removed, false if not found
     */
    public boolean removeFacility(String facility) {
        return facilities.remove(facility);
    }
    
    /**
     * Checks if the venue has a specific facility
     * @param facility The facility to check
     * @return true if facility exists, false otherwise
     */
    public boolean hasFacility(String facility) {
        return facilities.contains(facility);
    }
    
    /**
     * Checks if parking is available at this venue
     * @return true if parking capacity > 0, false otherwise
     */
    public boolean hasParkingAvailable() {
        return parkingCapacity > 0;
    }
    
    /**
     * Calculates distance from this venue to a given location
     * @param location The location to calculate distance to
     * @return Distance in kilometers
     */
    public double distanceFrom(Location location) {
        if (this.coordinates == null) {
            return -1; // Invalid coordinates
        }
        return this.coordinates.distanceTo(location);
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "Venue{" +
                "venueId='" + venueId + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", coordinates=" + coordinates +
                ", parkingCapacity=" + parkingCapacity +
                ", venueType='" + venueType + '\'' +
                ", facilities=" + facilities +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Venue venue = (Venue) o;
        
        return venueId != null ? venueId.equals(venue.venueId) : venue.venueId == null;
    }
    
    @Override
    public int hashCode() {
        return venueId != null ? venueId.hashCode() : 0;
    }
}