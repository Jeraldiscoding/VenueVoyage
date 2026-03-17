package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a notification sent to a user about event updates, traffic, or transport conditions.
 */
public class Notification {
    // Enum for notification types
    public enum NotificationType {
        EVENT_UPDATE, TRAFFIC_ALERT, TRANSPORT_CROWD, PARKING_FULL, 
        ROUTE_SUGGESTION, EVENT_REMINDER, GENERAL
    }
    
    // Enum for priority levels
    public enum Priority {
        LOW, MEDIUM, HIGH, URGENT
    }
    
    // Attributes
    private String notificationId;
    private String userId;
    private String eventId;
    private NotificationType notificationType;
    private Priority priority;
    private String title;
    private String message;
    private LocalDateTime timestamp;
    private boolean isRead;
    private String actionUrl;
    
    /**
     * Default constructor
     */
    public Notification() {
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
        this.priority = Priority.MEDIUM;
    }
    
    /**
     * Constructor with essential parameters
     * @param notificationId Unique identifier
     * @param userId User ID to send notification to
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
        this.priority = Priority.MEDIUM;
    }
    
    /**
     * Full constructor
     * @param notificationId Unique identifier
     * @param userId User ID to send notification to
     * @param eventId Related event ID (optional)
     * @param notificationType Type of notification
     * @param priority Priority level
     * @param title Notification title
     * @param message Notification message
     * @param actionUrl Optional URL for action
     */
    public Notification(String notificationId, String userId, String eventId,
                       NotificationType notificationType, Priority priority,
                       String title, String message, String actionUrl) {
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
    
    public NotificationType getNotificationType() {
        return notificationType;
    }
    
    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public void setPriority(Priority priority) {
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
    
    public String getActionUrl() {
        return actionUrl;
    }
    
    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Marks the notification as read
     */
    public void markAsRead() {
        this.isRead = true;
    }
    
    /**
     * Marks the notification as unread
     */
    public void markAsUnread() {
        this.isRead = false;
    }
    
    /**
     * Checks if notification is unread
     * @return true if unread, false otherwise
     */
    public boolean isUnread() {
        return !isRead;
    }
    
    /**
     * Checks if notification is urgent
     * @return true if priority is URGENT or HIGH
     */
    public boolean isUrgent() {
        return priority == Priority.URGENT || priority == Priority.HIGH;
    }
    
    /**
     * Checks if notification is recent (within last hour)
     * @return true if recent, false otherwise
     */
    public boolean isRecent() {
        if (timestamp == null) return false;
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        return timestamp.isAfter(oneHourAgo);
    }
    
    /**
     * Checks if notification is old (older than 7 days)
     * @return true if old, false otherwise
     */
    public boolean isOld() {
        if (timestamp == null) return true;
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        return timestamp.isBefore(sevenDaysAgo);
    }
    
    /**
     * Checks if notification has an associated action
     * @return true if action URL exists, false otherwise
     */
    public boolean hasAction() {
        return actionUrl != null && !actionUrl.isEmpty();
    }
    
    /**
     * Gets formatted timestamp
     * @return Formatted timestamp string
     */
    public String getFormattedTimestamp() {
        if (timestamp == null) return "Unknown";
        
        LocalDateTime now = LocalDateTime.now();
        long minutesAgo = java.time.Duration.between(timestamp, now).toMinutes();
        
        if (minutesAgo < 1) {
            return "Just now";
        } else if (minutesAgo < 60) {
            return minutesAgo + " minute(s) ago";
        } else if (minutesAgo < 1440) { // Less than 24 hours
            long hoursAgo = minutesAgo / 60;
            return hoursAgo + " hour(s) ago";
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm");
            return timestamp.format(formatter);
        }
    }
    
    /**
     * Gets a short preview of the message (first 50 characters)
     * @return Message preview
     */
    public String getMessagePreview() {
        if (message == null || message.isEmpty()) return "";
        if (message.length() <= 50) return message;
        return message.substring(0, 47) + "...";
    }
    
    /**
     * Gets priority as numeric value (for sorting)
     * @return Priority value (0-3, higher is more urgent)
     */
    public int getPriorityValue() {
        switch (priority) {
            case LOW: return 0;
            case MEDIUM: return 1;
            case HIGH: return 2;
            case URGENT: return 3;
            default: return 1;
        }
    }
    
    /**
     * Gets the notification icon based on type
     * @return Icon identifier string
     */
    public String getNotificationIcon() {
        if (notificationType == null) return "bell";
        
        switch (notificationType) {
            case EVENT_UPDATE: return "calendar";
            case TRAFFIC_ALERT: return "traffic";
            case TRANSPORT_CROWD: return "people";
            case PARKING_FULL: return "parking";
            case ROUTE_SUGGESTION: return "route";
            case EVENT_REMINDER: return "alarm";
            default: return "bell";
        }
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "Notification{" +
                "notificationId='" + notificationId + '\'' +
                ", type=" + notificationType +
                ", priority=" + priority +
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