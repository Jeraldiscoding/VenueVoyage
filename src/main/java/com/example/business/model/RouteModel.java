package com.example.business.model;

import java.util.List;


public class RouteModel {
    private String routeId;
    private List<LocationModel> path;
    private TravelModeModel travelMode;  //CAR, BUS, MRT, WALK, enum
    private List<String> instructions;

    //get and set
    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    public List<LocationModel> getPath() { return path; }
    public void setPath(List<LocationModel> path) { this.path = path; }

    public TravelModeModel getTravelMode() { return travelMode; }
    public void setTravelMode(TravelModeModel travelMode) { this.travelMode = travelMode; }

    public List<String> getInstructions() { return instructions; }
    public void setInstructions(List<String> instructions) { this.instructions = instructions; }
}
