package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a major event such as a concert, sports game, or festival.
 * Events attract large numbers of people and have associated traffic/transport implications.
 */
public class Event {
    // Attributes
    private String eventId;
    private String name;
    private String description;
    private Venue venue;
    private LocalDateTime dateTime;
    private LocalDateTime endDateTime;
    private String eventType;
    private int capacity;
    private double expectedCrowdLevel;
    private String status;
    
    /**
     * Default constructor
     */
    public Event() {
        this.status = "SCHEDULED";
    }
    
    /**
     * Constructor with essential parameters
     * @param eventId Unique identifier for the event
     * @param name Name of the event
     * @param venue Venue where event takes place
     * @param dateTime Start date and time of event
     */
    public Event(String eventId, String name, Venue venue, LocalDateTime dateTime) {
        this.eventId = eventId;
        this.name = name;
        this.venue = venue;
        this.dateTime = dateTime;
        this.status = "SCHEDULED";
    }
    
    /**
     * Full constructor
     * @param eventId Unique identifier for the event
     * @param name Name of the event
     * @param description Detailed description
     * @param venue Venue where event takes place
     * @param dateTime Start date and time
     * @param endDateTime End date and time
     * @param eventType Type of event (e.g., "Concert", "Sports")
     * @param capacity Maximum attendee capacity
     * @param expectedCrowdLevel Expected crowd level (0.0 to 1.0)
     */
    public Event(String eventId, String name, String description, Venue venue, 
                 LocalDateTime dateTime, LocalDateTime endDateTime, String eventType, 
                 int capacity, double expectedCrowdLevel) {
        this.eventId = eventId;
        this.name = name;
        this.description = description;
        this.venue = venue;
        this.dateTime = dateTime;
        this.endDateTime = endDateTime;
        this.eventType = eventType;
        this.capacity = capacity;
        this.expectedCrowdLevel = expectedCrowdLevel;
        this.status = "SCHEDULED";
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }
    
    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    public void setEventType(String eventType) {
        this.eventType = eventType;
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
        this.expectedCrowdLevel = expectedCrowdLevel;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Checks if the event is upcoming (scheduled in the future)
     * @return true if event is in the future, false otherwise
     */
    public boolean isUpcoming() {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }
    
    /**
     * Checks if the event is currently ongoing
     * @return true if event is happening now, false otherwise
     */
    public boolean isOngoing() {
        LocalDateTime now = LocalDateTime.now();
        if (dateTime == null) return false;
        if (endDateTime == null) return false;
        return now.isAfter(dateTime) && now.isBefore(endDateTime);
    }
    
    /**
     * Checks if the event has ended
     * @return true if event is over, false otherwise
     */
    public boolean hasEnded() {
        if (endDateTime == null) {
            return dateTime != null && dateTime.isBefore(LocalDateTime.now());
        }
        return endDateTime.isBefore(LocalDateTime.now());
    }
    
    /**
     * Checks if the event is today
     * @return true if event is today, false otherwise
     */
    public boolean isToday() {
        if (dateTime == null) return false;
        LocalDateTime now = LocalDateTime.now();
        return dateTime.toLocalDate().equals(now.toLocalDate());
    }
    
    /**
     * Calculates hours until event starts
     * @return Hours until event, negative if already started
     */
    public long hoursUntilEvent() {
        if (dateTime == null) return -1;
        return java.time.Duration.between(LocalDateTime.now(), dateTime).toHours();
    }
    
    /**
     * Gets formatted date and time string
     * @return Formatted date-time string
     */
    public String getFormattedDateTime() {
        if (dateTime == null) return "N/A";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return dateTime.format(formatter);
    }
    
    /**
     * Checks if event has high expected crowd level
     * @return true if crowd level > 0.7, false otherwise
     */
    public boolean hasHighCrowdExpectation() {
        return expectedCrowdLevel > 0.7;
    }
    
    /**
     * Gets the venue location coordinates
     * @return Location object, or null if venue is not set
     */
    public Location getEventLocation() {
        return venue != null ? venue.getCoordinates() : null;
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "Event{" +
                "eventId='" + eventId + '\'' +
                ", name='" + name + '\'' +
                ", venue=" + (venue != null ? venue.getName() : "N/A") +
                ", dateTime=" + getFormattedDateTime() +
                ", eventType='" + eventType + '\'' +
                ", capacity=" + capacity +
                ", status='" + status + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Event event = (Event) o;
        
        return eventId != null ? eventId.equals(event.eventId) : event.eventId == null;
    }
    
    @Override
    public int hashCode() {
        return eventId != null ? eventId.hashCode() : 0;
    }
}