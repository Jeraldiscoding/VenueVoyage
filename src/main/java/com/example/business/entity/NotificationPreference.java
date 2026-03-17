package com.example.business.entity;

/**
 * Represents a user's notification settings per notification type.
 * Allows users to control which types of notifications they receive.
 */
public class NotificationPreference {
    // Attributes
    private String preferenceId;
    private String userId;
    private String notificationType; // Can match Notification.NotificationType values
    private boolean enabled;
    private String deliveryMethod; // "PUSH", "EMAIL", "SMS"

    /**
     * Default constructor
     */
    public NotificationPreference() {
        this.enabled = true;
        this.deliveryMethod = "PUSH";
    }

    /**
     * Constructor with essential parameters
     * 
     * @param preferenceId     Unique identifier
     * @param userId           User ID
     * @param notificationType Type of notification
     * @param enabled          Whether enabled
     */
    public NotificationPreference(String preferenceId, String userId,
            String notificationType, boolean enabled) {
        this.preferenceId = preferenceId;
        this.userId = userId;
        this.notificationType = notificationType;
        this.enabled = enabled;
        this.deliveryMethod = "PUSH";
    }

    /**
     * Full constructor
     * 
     * @param preferenceId     Unique identifier
     * @param userId           User ID
     * @param notificationType Type of notification
     * @param enabled          Whether enabled
     * @param deliveryMethod   Delivery method (PUSH, EMAIL, SMS)
     */
    public NotificationPreference(String preferenceId, String userId,
            String notificationType, boolean enabled,
            String deliveryMethod) {
        this.preferenceId = preferenceId;
        this.userId = userId;
        this.notificationType = notificationType;
        this.enabled = enabled;
        this.deliveryMethod = deliveryMethod;
    }

    // Getters and Setters
    public String getPreferenceId() {
        return preferenceId;
    }

    public void setPreferenceId(String preferenceId) {
        this.preferenceId = preferenceId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    // Utility Methods

    /**
     * Toggle the enabled status
     */
    public void toggle() {
        this.enabled = !this.enabled;
    }

    /**
     * Enable this notification preference
     */
    public void enable() {
        this.enabled = true;
    }

    /**
     * Disable this notification preference
     */
    public void disable() {
        this.enabled = false;
    }

    /**
     * Check if disabled
     * 
     * @return true if disabled, false otherwise
     */
    public boolean isDisabled() {
        return !enabled;
    }

    /**
     * Check if delivery method is push notification
     * 
     * @return true if PUSH, false otherwise
     */
    public boolean isPushNotification() {
        return "PUSH".equalsIgnoreCase(deliveryMethod);
    }

    /**
     * Check if delivery method is email
     * 
     * @return true if EMAIL, false otherwise
     */
    public boolean isEmailNotification() {
        return "EMAIL".equalsIgnoreCase(deliveryMethod);
    }

    /**
     * Check if delivery method is SMS
     * 
     * @return true if SMS, false otherwise
     */
    public boolean isSmsNotification() {
        return "SMS".equalsIgnoreCase(deliveryMethod);
    }

    /**
     * Get status as string
     * 
     * @return "Enabled" or "Disabled"
     */
    public String getStatusString() {
        return enabled ? "Enabled" : "Disabled";
    }

    /**
     * Get status icon/emoji
     * 
     * @return Icon representing enabled/disabled status
     */
    public String getStatusIcon() {
        return enabled ? "🔔" : "🔕";
    }

    /**
     * Get delivery method icon/emoji
     * 
     * @return Icon representing delivery method
     */
    public String getDeliveryMethodIcon() {
        if (deliveryMethod == null)
            return "📱";
        switch (deliveryMethod.toUpperCase()) {
            case "PUSH":
                return "📱";
            case "EMAIL":
                return "📧";
            case "SMS":
                return "💬";
            default:
                return "📱";
        }
    }

    /**
     * Get friendly notification type name
     * 
     * @return User-friendly notification type name
     */
    public String getFriendlyNotificationType() {
        if (notificationType == null)
            return "Unknown";
        switch (notificationType.toUpperCase()) {
            case "EVENT_UPDATE":
                return "Event Updates";
            case "TRAFFIC_ALERT":
                return "Traffic Alerts";
            case "TRANSPORT_ALERT":
                return "Transport Alerts";
            case "PARKING_ALERT":
                return "Parking Alerts";
            case "SUBSCRIPTION_CONFIRMATION":
                return "Subscription Confirmations";
            case "GENERAL":
                return "General Notifications";
            default:
                return notificationType;
        }
    }

    @Override
    public String toString() {
        return "NotificationPreference{" +
                "preferenceId='" + preferenceId + '\'' +
                ", userId='" + userId + '\'' +
                ", notificationType='" + notificationType + '\'' +
                ", enabled=" + enabled +
                ", deliveryMethod='" + deliveryMethod + '\'' +
                '}';
    }
}
