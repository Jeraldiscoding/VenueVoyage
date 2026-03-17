package com.example.business.model;

import java.util.List;

public class TravelSuggestionModel {
    private String suggestionId;
    private String userId;
    private String eventId;
    private LocationModel origin;
    private LocationModel destination;
    private RouteModel primaryRoute;
    private List<RouteModel> alternativeRoutes;
    private double estimatedTravelTime;
    private String advisoryMessage;

    //get and set
    public String getSuggestionId() { return suggestionId; }
    public void setSuggestionId(String suggestionId) { this.suggestionId = suggestionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public LocationModel getOrigin() { return origin; }
    public void setOrigin(LocationModel origin) { this.origin = origin; }

    public LocationModel getDestination() { return destination; }
    public void setDestination(LocationModel destination) { this.destination = destination; }

    public RouteModel getPrimaryRoute() { return primaryRoute; }
    public void setPrimaryRoute(RouteModel primaryRoute) { this.primaryRoute = primaryRoute; }

    public List<RouteModel> getAlternativeRoutes() { return alternativeRoutes; }
    public void setAlternativeRoutes(List<RouteModel> alternativeRoutes) { this.alternativeRoutes = alternativeRoutes; }

    public double getEstimatedTravelTime() { return estimatedTravelTime; }
    public void setEstimatedTravelTime(double estimatedTravelTime) { this.estimatedTravelTime = estimatedTravelTime; }

    public String getAdvisoryMessage() { return advisoryMessage; }
    public void setAdvisoryMessage(String advisoryMessage) { this.advisoryMessage = advisoryMessage; }
}

