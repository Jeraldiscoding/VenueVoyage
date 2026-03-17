package com.example.business.model;

import java.time.LocalDateTime;

/**
 * Represents an Event
 */
public class EventModel {
    private String eventId;
    private String name;
    private String type;
    private String description;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private int expectedAttendance;
    private VenueModel venue;
    private EventConditionsModel conditions;
    private LocationModel location;

    //get and set
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }

    public LocalDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }

    public int getExpectedAttendance() { return expectedAttendance; }
    public void setExpectedAttendance(int expectedAttendance) { this.expectedAttendance = expectedAttendance; }

    public VenueModel getVenue() { return venue; }
    public void setVenue(VenueModel venue) { this.venue = venue; }

    public EventConditionsModel getConditions() { return conditions; }
    public void setConditions(EventConditionsModel conditions) { this.conditions = conditions; }

    public LocationModel getLocation() {
        return location;
    }
    
    public void setLocation(LocationModel location) {
        this.location = location;
    }
}