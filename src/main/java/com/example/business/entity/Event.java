package com.example.business.entity;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Represents major events that attract large crowds such as concerts, sports
 * games, or festivals.
 * Contains information about event timing, capacity, and expected crowd levels.
 */
public class Event {
    // Attributes
    private String eventId;
    private String name;
    private Venue venue;
    private LocalDateTime dateTime;
    private int capacity;
    private double expectedCrowdLevel; // 0.0 to 1.0
    private String eventType;
    private String description;
    private LocalDateTime endDateTime;
    private String source; // "local", "Ticketmaster", "SerpApi"
    private Location location;

    /**
     * Default constructor
     */
    public Event() {
    }

    /**
     * Constructor with essential parameters
     * 
     * @param eventId  Unique identifier
     * @param name     Event name
     * @param venue    Event venue
     * @param dateTime Event start date and time
     */
    public Event(String eventId, String name, Venue venue, LocalDateTime dateTime) {
        this.eventId = eventId;
        this.name = name;
        this.venue = venue;
        this.dateTime = dateTime;
    }

    /**
     * Full constructor
     * 
     * @param eventId            Unique identifier
     * @param name               Event name
     * @param venue              Event venue
     * @param dateTime           Event start date and time
     * @param capacity           Maximum number of attendees
     * @param expectedCrowdLevel Expected crowd level (0.0 to 1.0)
     * @param eventType          Type of event (e.g., "Concert", "Sports",
     *                           "Festival")
     */
    public Event(String eventId, String name, Venue venue, LocalDateTime dateTime,
            int capacity, double expectedCrowdLevel, String eventType) {
        this.eventId = eventId;
        this.name = name;
        this.venue = venue;
        this.dateTime = dateTime;
        this.capacity = capacity;
        this.expectedCrowdLevel = expectedCrowdLevel;
        this.eventType = eventType;
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getExpectedCrowdLevel() {
        return expectedCrowdLevel;
    }

    public void setExpectedCrowdLevel(double expectedCrowdLevel) {
        this.expectedCrowdLevel = Math.max(0.0, Math.min(1.0, expectedCrowdLevel));
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    // Utility Methods

    /**
     * Check if event is in the future
     * 
     * @return true if event hasn't started yet, false otherwise
     */
    public boolean isUpcoming() {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    /**
     * Check if event is currently ongoing
     * 
     * @return true if event is happening now, false otherwise
     */
    public boolean isOngoing() {
        LocalDateTime now = LocalDateTime.now();
        if (dateTime == null)
            return false;
        if (endDateTime != null) {
            return dateTime.isBefore(now) && endDateTime.isAfter(now);
        }
        // If no end time, assume event lasts 3 hours
        return dateTime.isBefore(now) && dateTime.plusHours(3).isAfter(now);
    }

    /**
     * Check if event has ended
     * 
     * @return true if event is in the past, false otherwise
     */
    public boolean isPast() {
        if (dateTime == null)
            return false;
        if (endDateTime != null) {
            return endDateTime.isBefore(LocalDateTime.now());
        }
        return dateTime.plusHours(3).isBefore(LocalDateTime.now());
    }

    /**
     * Calculate hours until event starts
     * 
     * @return Number of hours until event (negative if event has started)
     */
    public long hoursUntilEvent() {
        if (dateTime == null)
            return 0;
        return ChronoUnit.HOURS.between(LocalDateTime.now(), dateTime);
    }

    /**
     * Calculate minutes until event starts
     * 
     * @return Number of minutes until event (negative if event has started)
     */
    public long minutesUntilEvent() {
        if (dateTime == null)
            return 0;
        return ChronoUnit.MINUTES.between(LocalDateTime.now(), dateTime);
    }

    /**
     * Check if event has high crowd expectation
     * 
     * @return true if expected crowd level > 0.7, false otherwise
     */
    public boolean hasHighCrowdExpectation() {
        return expectedCrowdLevel > 0.7;
    }

    /**
     * Get crowd level description
     * 
     * @return String describing crowd level ("Low", "Moderate", "High", "Very
     *         High")
     */
    public String getCrowdLevelDescription() {
        if (expectedCrowdLevel < 0.3)
            return "Low";
        if (expectedCrowdLevel < 0.6)
            return "Moderate";
        if (expectedCrowdLevel < 0.8)
            return "High";
        return "Very High";
    }

    /**
     * Get formatted date time string
     * 
     * @return Formatted date and time
     */
    public String getFormattedDateTime() {
        if (dateTime == null)
            return "TBD";
        return dateTime.toString();
    }

    @Override
    public String toString() {
        return "Event{" +
                "eventId='" + eventId + '\'' +
                ", name='" + name + '\'' +
                ", venue=" + (venue != null ? venue.getName() : "null") +
                ", dateTime=" + dateTime +
                ", capacity=" + capacity +
                ", expectedCrowdLevel=" + expectedCrowdLevel +
                ", eventType='" + eventType + '\'' +
                '}';
    }
}
