package com.example.business.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user of the Event Traffic & Transport App.
 * Users can search events, get travel recommendations, subscribe to
 * notifications, and submit feedback.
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
    private String phoneNumber;
    private boolean emailVerified;

    /**
     * Default constructor
     */
    public User() {
        this.notificationPreferences = new ArrayList<>();
        this.subscribedEventIds = new ArrayList<>();
        this.emailVerified = false;
    }

    /**
     * Constructor with essential parameters
     * 
     * @param userId   Unique identifier for the user
     * @param username Username
     * @param email    User's email address
     */
    public User(String userId, String username, String email) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.notificationPreferences = new ArrayList<>();
        this.subscribedEventIds = new ArrayList<>();
        this.emailVerified = false;
    }

    /**
     * Full constructor
     * 
     * @param userId          Unique identifier for the user
     * @param username        Username
     * @param email           User's email address
     * @param passwordHash    Hashed password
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
        this.emailVerified = false;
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
        return new ArrayList<>(notificationPreferences); // Defensive copy
    }

    public void setNotificationPreferences(List<NotificationPreference> notificationPreferences) {
        this.notificationPreferences = new ArrayList<>(notificationPreferences);
    }

    public List<String> getSubscribedEventIds() {
        return new ArrayList<>(subscribedEventIds); // Defensive copy
    }

    public void setSubscribedEventIds(List<String> subscribedEventIds) {
        this.subscribedEventIds = new ArrayList<>(subscribedEventIds);
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    // Utility Methods

    /**
     * Subscribe to an event
     * 
     * @param eventId Event ID to subscribe to
     */
    public void subscribeToEvent(String eventId) {
        if (eventId != null && !subscribedEventIds.contains(eventId)) {
            subscribedEventIds.add(eventId);
        }
    }

    /**
     * Unsubscribe from an event
     * 
     * @param eventId Event ID to unsubscribe from
     */
    public void unsubscribeFromEvent(String eventId) {
        subscribedEventIds.remove(eventId);
    }

    /**
     * Check if user is subscribed to an event
     * 
     * @param eventId Event ID to check
     * @return true if subscribed, false otherwise
     */
    public boolean isSubscribedToEvent(String eventId) {
        return subscribedEventIds.contains(eventId);
    }

    /**
     * Calculate distance to an event
     * 
     * @param event Event to calculate distance to
     * @return Distance in kilometers, or 0.0 if location data is missing
     */
    public double distanceToEvent(Event event) {
        if (currentLocation == null || event == null || event.getVenue() == null) {
            return 0.0;
        }
        return currentLocation.distanceTo(event.getVenue().getCoordinates());
    }

    /**
     * Calculate distance to a venue
     * 
     * @param venue Venue to calculate distance to
     * @return Distance in kilometers, or 0.0 if location data is missing
     */
    public double distanceToVenue(Venue venue) {
        if (currentLocation == null || venue == null || venue.getCoordinates() == null) {
            return 0.0;
        }
        return currentLocation.distanceTo(venue.getCoordinates());
    }

    /**
     * Update user profile
     * 
     * @param username New username
     * @param email    New email
     */
    public void updateProfile(String username, String email) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username;
        }
        if (email != null && !email.trim().isEmpty()) {
            this.email = email;
        }
    }

    /**
     * Add a notification preference
     * 
     * @param preference NotificationPreference to add
     */
    public void addNotificationPreference(NotificationPreference preference) {
        if (preference != null) {
            notificationPreferences.add(preference);
        }
    }

    /**
     * Remove a notification preference
     * 
     * @param preference NotificationPreference to remove
     */
    public void removeNotificationPreference(NotificationPreference preference) {
        notificationPreferences.remove(preference);
    }

    /**
     * Get notification preference by type
     * 
     * @param notificationType Type of notification
     * @return NotificationPreference if found, null otherwise
     */
    public NotificationPreference getNotificationPreferenceByType(String notificationType) {
        for (NotificationPreference pref : notificationPreferences) {
            if (pref.getNotificationType().equals(notificationType)) {
                return pref;
            }
        }
        return null;
    }

    /**
     * Check if user has enabled a specific notification type
     * 
     * @param notificationType Type of notification to check
     * @return true if enabled, false otherwise
     */
    public boolean isNotificationEnabled(String notificationType) {
        NotificationPreference pref = getNotificationPreferenceByType(notificationType);
        return pref != null && pref.isEnabled();
    }

    /**
     * Get number of subscribed events
     * 
     * @return Count of subscribed events
     */
    public int getSubscribedEventCount() {
        return subscribedEventIds.size();
    }

    /**
     * Check if user has location set
     * 
     * @return true if current location is set, false otherwise
     */
    public boolean hasLocation() {
        return currentLocation != null;
    }

    /**
     * Check if user has phone number
     * 
     * @return true if phone number is set, false otherwise
     */
    public boolean hasPhoneNumber() {
        return phoneNumber != null && !phoneNumber.trim().isEmpty();
    }

    /**
     * Get user's initials (e.g., "JD" for "John Doe")
     * 
     * @return User's initials
     */
    public String getInitials() {
        if (username == null || username.trim().isEmpty()) {
            return "??";
        }
        String[] parts = username.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
        return username.substring(0, Math.min(2, username.length())).toUpperCase();
    }

    /**
     * Verify user's email
     */
    public void verifyEmail() {
        this.emailVerified = true;
    }

    /**
     * Clear all subscribed events
     */
    public void clearAllSubscriptions() {
        subscribedEventIds.clear();
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", currentLocation=" + currentLocation +
                ", subscribedEventIds=" + subscribedEventIds.size() +
                ", emailVerified=" + emailVerified +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        User user = (User) o;
        return userId != null && userId.equals(user.userId);
    }

    @Override
    public int hashCode() {
        return userId != null ? userId.hashCode() : 0;
    }
}
