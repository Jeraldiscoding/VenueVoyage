package com.example.business.model;

public class TransportTypeModel {
    private String hubId;
    private String name;
    private String type;
    private LocationModel coordinates;

    //get and set
    public String getHubId() { return hubId; }
    public void setHubId(String hubId) { this.hubId = hubId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocationModel getCoordinates() { return coordinates; }
    public void setCoordinates(LocationModel coordinates) { this.coordinates = coordinates; }
}

