package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user of the Event Traffic & Transport App.
 * Users can search events, get travel recommendations, subscribe to notifications, and submit feedback.
 */
public class User {
    // Attributes
    private String userId;
    private String username;
    private String email;
    private String passwordHash;
    private Location currentLocation;
    private List<NotificationPreference> notificationPreferences;
    private List<String> subscribedEventIds;
    
    /**
     * Default constructor
     */
    public User() {
        this.notificationPreferences = new ArrayList<>();
        this.subscribedEventIds = new ArrayList<>();
    }
    
    /**
     * Constructor with essential parameters
     * @param userId Unique identifier for the user
     * @param username Username
     * @param email User's email address
     */
    public User(String userId, String username, String email) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.notificationPreferences = new ArrayList<>();
        this.subscribedEventIds = new ArrayList<>();
    }
    
    /**
     * Full constructor
     * @param userId Unique identifier for the user
     * @param username Username
     * @param email User's email address
     * @param passwordHash Hashed password
     * @param currentLocation User's current location
     */
    public User(String userId, String username, String email, String passwordHash, Location currentLocation) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.currentLocation = currentLocation;
        this.notificationPreferences = new ArrayList<>();
        this.subscribedEventIds = new ArrayList<>();
    }
    
    // Getters and Setters
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public Location getCurrentLocation() {
        return currentLocation;
    }
    
    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }
    
    public List<NotificationPreference> getNotificationPreferences() {
        return new ArrayList<>(notificationPreferences);
    }
    
    public void setNotificationPreferences(List<NotificationPreference> notificationPreferences) {
        this.notificationPreferences = new ArrayList<>(notificationPreferences);
    }
    
    public List<String> getSubscribedEventIds() {
        return new ArrayList<>(subscribedEventIds);
    }
    
    public void setSubscribedEventIds(List<String> subscribedEventIds) {
        this.subscribedEventIds = new ArrayList<>(subscribedEventIds);
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Subscribes user to an event for notifications
     * @param eventId The event ID to subscribe to
     * @return true if subscription added, false if already subscribed
     */
    public boolean subscribeToEvent(String eventId) {
        if (!subscribedEventIds.contains(eventId)) {
            subscribedEventIds.add(eventId);
            return true;
        }
        return false;
    }
    
    /**
     * Unsubscribes user from an event
     * @param eventId The event ID to unsubscribe from
     * @return true if unsubscribed, false if not found
     */
    public boolean unsubscribeFromEvent(String eventId) {
        return subscribedEventIds.remove(eventId);
    }
    
    /**
     * Checks if user is subscribed to a specific event
     * @param eventId The event ID to check
     * @return true if subscribed, false otherwise
     */
    public boolean isSubscribedToEvent(String eventId) {
        return subscribedEventIds.contains(eventId);
    }
    
    /**
     * Gets the number of subscribed events
     * @return Count of subscribed events
     */
    public int getSubscriptionCount() {
        return subscribedEventIds.size();
    }
    
    /**
     * Adds a notification preference
     * @param preference The notification preference to add
     */
    public void addNotificationPreference(NotificationPreference preference) {
        if (!notificationPreferences.contains(preference)) {
            notificationPreferences.add(preference);
        }
    }
    
    /**
     * Removes a notification preference
     * @param preference The notification preference to remove
     * @return true if removed, false if not found
     */
    public boolean removeNotificationPreference(NotificationPreference preference) {
        return notificationPreferences.remove(preference);
    }
    
    /**
     * Checks if user has location set
     * @return true if location is set, false otherwise
     */
    public boolean hasLocationSet() {
        return currentLocation != null;
    }
    
    /**
     * Updates user profile information
     * @param username New username
     * @param email New email
     */
    public void updateProfile(String username, String email) {
        if (username != null && !username.isEmpty()) {
            this.username = username;
        }
        if (email != null && !email.isEmpty()) {
            this.email = email;
        }
    }
    
    /**
     * Calculates distance from user's current location to an event
     * @param event The event to calculate distance to
     * @return Distance in kilometers, or -1 if locations not set
     */
    public double distanceToEvent(Event event) {
        if (currentLocation == null || event == null || event.getEventLocation() == null) {
            return -1;
        }
        return currentLocation.distanceTo(event.getEventLocation());
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", currentLocation=" + currentLocation +
                ", subscribedEvents=" + subscribedEventIds.size() +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        User user = (User) o;
        
        return userId != null ? userId.equals(user.userId) : user.userId == null;
    }
    
    @Override
    public int hashCode() {
        return userId != null ? userId.hashCode() : 0;
    }
}