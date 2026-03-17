package com.example.business.model;

import java.util.List;

public class VenueModel {
    private String venueId;
    private String name;
    private String address;
    private LocationModel coordinates;
    private int capacity;
    private List<TransportTypeModel> transportTypes;
    private List<CarparkModel> carparks;

    //get and set
    public String getVenueId() { return venueId; }
    public void setVenueId(String venueId) { this.venueId = venueId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocationModel getCoordinates() { return coordinates; }
    public void setCoordinates(LocationModel coordinates) { this.coordinates = coordinates; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public List<TransportTypeModel> getTransportTypes() { return transportTypes; }
    public void setTransportTypes(List<TransportTypeModel> transportTypes) { this.transportTypes = transportTypes; }

    public List<CarparkModel> getCarparks() { return carparks; }
    public void setCarparks(List<CarparkModel> carparks) { this.carparks = carparks; }
}

