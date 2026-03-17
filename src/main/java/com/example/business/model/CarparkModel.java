package com.example.business.model;

import java.time.LocalDateTime;

public class CarparkModel {
    private String carparkId;
    private String name;
    private LocationModel coordinates;
    private int totalLots;
    private int availableLots;
    private LocalDateTime lastUpdated;

    //get and set
    public String getCarparkId() { return carparkId; }
    public void setCarparkId(String carparkId) { this.carparkId = carparkId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocationModel getCoordinates() { return coordinates; }
    public void setCoordinates(LocationModel coordinates) { this.coordinates = coordinates; }

    public int getTotalLots() { return totalLots; }
    public void setTotalLots(int totalLots) { this.totalLots = totalLots; }

    public int getAvailableLots() { return availableLots; }
    public void setAvailableLots(int availableLots) { this.availableLots = availableLots; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    
}

