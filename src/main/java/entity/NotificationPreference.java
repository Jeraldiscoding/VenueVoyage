package entity;

/**
 * Represents a user's notification preference settings.
 * Determines what types of notifications the user wants to receive.
 */
public class NotificationPreference {
    // Attributes
    private String preferenceId;
    private String userId;
    private String notificationType;
    private boolean enabled;
    
    /**
     * Default constructor
     */
    public NotificationPreference() {
        this.enabled = true;
    }
    
    /**
     * Constructor with essential parameters
     * @param preferenceId Unique identifier for the preference
     * @param userId User ID this preference belongs to
     * @param notificationType Type of notification (e.g., "TRAFFIC", "EVENT_UPDATE")
     * @param enabled Whether this notification type is enabled
     */
    public NotificationPreference(String preferenceId, String userId, String notificationType, boolean enabled) {
        this.preferenceId = preferenceId;
        this.userId = userId;
        this.notificationType = notificationType;
        this.enabled = enabled;
    }
    
    // Getters and Setters
    
    /**
     * Gets the preference ID
     * @return Preference identifier
     */
    public String getPreferenceId() {
        return preferenceId;
    }
    
    /**
     * Sets the preference ID
     * @param preferenceId Preference identifier
     */
    public void setPreferenceId(String preferenceId) {
        this.preferenceId = preferenceId;
    }
    
    /**
     * Gets the user ID
     * @return User identifier
     */
    public String getUserId() {
        return userId;
    }
    
    /**
     * Sets the user ID
     * @param userId User identifier
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    /**
     * Gets the notification type
     * @return Type of notification (e.g., "TRAFFIC", "EVENT_UPDATE")
     */
    public String getNotificationType() {
        return notificationType;
    }
    
    /**
     * Sets the notification type
     * @param notificationType Type of notification
     */
    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }
    
    /**
     * Checks if this notification type is enabled
     * @return true if enabled, false otherwise
     */
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * Sets the enabled status
     * @param enabled Whether this notification type should be enabled
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Toggles the enabled status
     */
    public void toggle() {
        this.enabled = !this.enabled;
    }
    
    /**
     * Enables this notification preference
     */
    public void enable() {
        this.enabled = true;
    }
    
    /**
     * Disables this notification preference
     */
    public void disable() {
        this.enabled = false;
    }
    
    // Override Methods
    
    /**
     * Returns a string representation of this notification preference
     * @return String representation
     */
    @Override
    public String toString() {
        return "NotificationPreference{" +
                "preferenceId='" + preferenceId + '\'' +
                ", userId='" + userId + '\'' +
                ", notificationType='" + notificationType + '\'' +
                ", enabled=" + enabled +
                '}';
    }
    
    /**
     * Checks equality based on preference ID
     * @param o Object to compare
     * @return true if equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        NotificationPreference that = (NotificationPreference) o;
        
        return preferenceId != null ? preferenceId.equals(that.preferenceId) : that.preferenceId == null;
    }
    
    /**
     * Generates hash code based on preference ID
     * @return Hash code
     */
    @Override
    public int hashCode() {
        return preferenceId != null ? preferenceId.hashCode() : 0;
    }
}