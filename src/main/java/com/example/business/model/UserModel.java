package com.example.business.model;

import java.util.List;

import com.example.business.entity.NotificationPreference;

public class UserModel {
    private String userId;
    private String username;
    private String email;
    private String passwordHash;
    private LocationModel currentLocation;
    private List<NotificationPreference> notificationPreferences;

    //get and set
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public LocationModel getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(LocationModel currentLocation) { this.currentLocation = currentLocation; }

    public List<NotificationPreference> getNotificationPreferences() { return notificationPreferences; }
    public void setNotificationPreferences(List<NotificationPreference> notificationPreferences) {
        this.notificationPreferences = notificationPreferences;
    }
}