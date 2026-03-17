package com.example.business.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Represents notifications sent to users about events and transport/traffic conditions.
 * Contains information about notification type, priority, and read status.
 */
public class Notification {
    // Attributes
    private String notificationId;
    private String userId;
    private String eventId;
    private String notificationType; // Simple String instead of enum
    private String priority; // Simple String instead of enum
    private String title;
    private String message;
    private LocalDateTime timestamp;
    private boolean isRead;
    private String actionUrl;
    private LocalDateTime sentDateTime;

    /**
     * Default constructor
     */
    public Notification() {
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
        this.priority = "MEDIUM";
    }

    /**
     * Constructor with essential parameters
     * @param notificationId Unique identifier
     * @param userId Recipient user ID
     * @param title Notification title
     * @param message Notification message
     */
    public Notification(String notificationId, String userId, String title, String message) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
        this.priority = "MEDIUM";
    }

    /**
     * Full constructor
     * @param notificationId Unique identifier
     * @param userId Recipient user ID
     * @param eventId Related event ID (optional)
     * @param notificationType Type of notification (e.g., "EVENT_UPDATE", "TRAFFIC_ALERT")
     * @param priority Priority level (e.g., "LOW", "MEDIUM", "HIGH", "URGENT")
     * @param title Notification title
     * @param message Notification message
     * @param actionUrl Optional action URL
     */
    public Notification(String notificationId, String userId, String eventId,
            String notificationType, String priority, String title, String message, String actionUrl) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.eventId = eventId;
        this.notificationType = notificationType;
        this.priority = priority;
        this.title = title;
        this.message = message;
        this.actionUrl = actionUrl;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }

    // Getters and Setters
    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    public LocalDateTime getSentDateTime() {
        return sentDateTime;
    }

    public void setSentDateTime(LocalDateTime sentDateTime) {
        this.sentDateTime = sentDateTime;
    }

    // Utility Methods

    /**
     * Mark notification as read
     */
    public void markAsRead() {
        this.isRead = true;
    }

    /**
     * Mark notification as unread
     */
    public void markAsUnread() {
        this.isRead = false;
    }

    /**
     * Check if notification is unread
     * @return true if unread, false if read
     */
    public boolean isUnread() {
        return !isRead;
    }

    /**
     * Check if notification is urgent
     * @return true if priority is URGENT
     */
    public boolean isUrgent() {
        return "URGENT".equalsIgnoreCase(priority);
    }

    /**
     * Check if notification is recent (within last hour)
     * @return true if recent, false otherwise
     */
    public boolean isRecent() {
        return timestamp != null && 
               ChronoUnit.HOURS.between(timestamp, LocalDateTime.now()) < 1;
    }

    /**
     * Check if notification is old (more than 7 days)
     * @return true if old, false otherwise
     */
    public boolean isOld() {
        return timestamp != null && 
               ChronoUnit.DAYS.between(timestamp, LocalDateTime.now()) > 7;
    }

    /**
     * Check if notification has an action URL
     * @return true if action URL exists, false otherwise
     */
    public boolean hasAction() {
        return actionUrl != null && !actionUrl.trim().isEmpty();
    }

    /**
     * Get formatted timestamp for display
     * @return Formatted timestamp string
     */
    public String getFormattedTimestamp() {
        if (timestamp == null) {
            return "";
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm");
        return timestamp.format(formatter);
    }

    /**
     * Get message preview (first 50 characters)
     * @return Message preview
     */
    public String getMessagePreview() {
        if (message == null || message.isEmpty()) {
            return "";
        }
        if (message.length() <= 50) {
            return message;
        }
        return message.substring(0, 47) + "...";
    }

    /**
     * Get priority as numeric value for sorting
     * @return Priority value (0-3, higher is more urgent)
     */
    public int getPriorityValue() {
        if (priority == null) {
            return 1; // Default MEDIUM
        }
        
        switch (priority.toUpperCase()) {
            case "LOW":
                return 0;
            case "MEDIUM":
                return 1;
            case "HIGH":
                return 2;
            case "URGENT":
                return 3;
            default:
                return 1;
        }
    }

    /**
     * Get notification icon based on type
     * @return Icon identifier string
     */
    public String getNotificationIcon() {
        if (notificationType == null) {
            return "bell";
        }
        
        switch (notificationType.toUpperCase()) {
            case "EVENT_UPDATE":
                return "calendar";
            case "TRAFFIC_ALERT":
                return "traffic";
            case "TRANSPORT_ALERT":
            case "TRANSPORT_CROWD":
                return "people";
            case "PARKING_ALERT":
            case "PARKING_FULL":
                return "parking";
            case "ROUTE_SUGGESTION":
                return "route";
            case "EVENT_REMINDER":
                return "alarm";
            default:
                return "bell";
        }
    }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId='" + notificationId + '\'' +
                ", userId='" + userId + '\'' +
                ", type='" + notificationType + '\'' +
                ", priority='" + priority + '\'' +
                ", title='" + title + '\'' +
                ", isRead=" + isRead +
                ", timestamp=" + getFormattedTimestamp() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Notification that = (Notification) o;

        return notificationId != null ? notificationId.equals(that.notificationId) : that.notificationId == null;
    }

    @Override
    public int hashCode() {
        return notificationId != null ? notificationId.hashCode() : 0;
    }
}