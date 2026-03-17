package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents user feedback about their experience with events, travel routes, or the app.
 * Used to improve predictions and user experience.
 */
public class Feedback {
    // Attributes
    private String feedbackId;
    private String userId;
    private String eventId;
    private String routeId;
    private int rating;
    private String comment;
    private LocalDateTime timestamp;
    private String feedbackCategory;
    private boolean isProcessed;
    
    /**
     * Default constructor
     */
    public Feedback() {
        this.timestamp = LocalDateTime.now();
        this.isProcessed = false;
    }
    
    /**
     * Constructor with essential parameters
     * @param feedbackId Unique identifier for feedback
     * @param userId User who submitted feedback
     * @param rating Rating from 1 to 5
     * @param comment Feedback comment
     */
    public Feedback(String feedbackId, String userId, int rating, String comment) {
        this.feedbackId = feedbackId;
        this.userId = userId;
        this.rating = Math.max(1, Math.min(5, rating)); // Ensure rating is 1-5
        this.comment = comment;
        this.timestamp = LocalDateTime.now();
        this.isProcessed = false;
    }
    
    /**
     * Full constructor for event-related feedback
     * @param feedbackId Unique identifier
     * @param userId User who submitted feedback
     * @param eventId Related event ID
     * @param rating Rating from 1 to 5
     * @param comment Feedback comment
     * @param feedbackCategory Category (e.g., "TRAFFIC", "TRANSPORT", "APP")
     */
    public Feedback(String feedbackId, String userId, String eventId, int rating, 
                   String comment, String feedbackCategory) {
        this.feedbackId = feedbackId;
        this.userId = userId;
        this.eventId = eventId;
        this.rating = Math.max(1, Math.min(5, rating));
        this.comment = comment;
        this.feedbackCategory = feedbackCategory;
        this.timestamp = LocalDateTime.now();
        this.isProcessed = false;
    }
    
    /**
     * Full constructor with route
     * @param feedbackId Unique identifier
     * @param userId User who submitted feedback
     * @param eventId Related event ID
     * @param routeId Related route ID
     * @param rating Rating from 1 to 5
     * @param comment Feedback comment
     * @param feedbackCategory Category of feedback
     */
    public Feedback(String feedbackId, String userId, String eventId, String routeId,
                   int rating, String comment, String feedbackCategory) {
        this.feedbackId = feedbackId;
        this.userId = userId;
        this.eventId = eventId;
        this.routeId = routeId;
        this.rating = Math.max(1, Math.min(5, rating));
        this.comment = comment;
        this.feedbackCategory = feedbackCategory;
        this.timestamp = LocalDateTime.now();
        this.isProcessed = false;
    }
    
    // Getters and Setters
    
    public String getFeedbackId() {
        return feedbackId;
    }
    
    public void setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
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
    
    public String getRouteId() {
        return routeId;
    }
    
    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }
    
    public int getRating() {
        return rating;
    }
    
    public void setRating(int rating) {
        this.rating = Math.max(1, Math.min(5, rating));
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getFeedbackCategory() {
        return feedbackCategory;
    }
    
    public void setFeedbackCategory(String feedbackCategory) {
        this.feedbackCategory = feedbackCategory;
    }
    
    public boolean isProcessed() {
        return isProcessed;
    }
    
    public void setProcessed(boolean processed) {
        isProcessed = processed;
    }
    
    // Operations / Key Public Methods / Behavior
    
    /**
     * Checks if rating is positive (4 or 5 stars)
     * @return true if positive rating, false otherwise
     */
    public boolean isPositive() {
        return rating >= 4;
    }
    
    /**
     * Checks if rating is negative (1 or 2 stars)
     * @return true if negative rating, false otherwise
     */
    public boolean isNegative() {
        return rating <= 2;
    }
    
    /**
     * Checks if rating is neutral (3 stars)
     * @return true if neutral rating, false otherwise
     */
    public boolean isNeutral() {
        return rating == 3;
    }
    
    /**
     * Checks if feedback has a comment
     * @return true if comment exists and is not empty
     */
    public boolean hasComment() {
        return comment != null && !comment.trim().isEmpty();
    }
    
    /**
     * Checks if feedback is related to an event
     * @return true if event ID is set, false otherwise
     */
    public boolean isEventRelated() {
        return eventId != null && !eventId.isEmpty();
    }
    
    /**
     * Checks if feedback is related to a route
     * @return true if route ID is set, false otherwise
     */
    public boolean isRouteRelated() {
        return routeId != null && !routeId.isEmpty();
    }
    
    /**
     * Marks feedback as processed
     */
    public void markAsProcessed() {
        this.isProcessed = true;
    }
    
    /**
     * Gets formatted timestamp
     * @return Formatted timestamp string
     */
    public String getFormattedTimestamp() {
        if (timestamp == null) return "Unknown";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return timestamp.format(formatter);
    }
    
    /**
     * Gets rating as star string
     * @return Star representation (e.g., "★★★★☆")
     */
    public String getRatingAsStars() {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            stars.append(i <= rating ? "★" : "☆");
        }
        return stars.toString();
    }
    
    /**
     * Gets sentiment description based on rating
     * @return Sentiment description
     */
    public String getSentiment() {
        switch (rating) {
            case 1: return "Very Dissatisfied";
            case 2: return "Dissatisfied";
            case 3: return "Neutral";
            case 4: return "Satisfied";
            case 5: return "Very Satisfied";
            default: return "Unknown";
        }
    }
    
    /**
     * Gets a summary of the feedback
     * @return Feedback summary string
     */
    public String getFeedbackSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append(getSentiment()).append(" (").append(rating).append("/5)");
        
        if (feedbackCategory != null) {
            summary.append(" - ").append(feedbackCategory);
        }
        
        if (hasComment()) {
            String shortComment = comment.length() > 50 ? 
                                  comment.substring(0, 47) + "..." : comment;
            summary.append(": \"").append(shortComment).append("\"");
        }
        
        return summary.toString();
    }
    
    /**
     * Validates the feedback data
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return feedbackId != null && !feedbackId.isEmpty() &&
               userId != null && !userId.isEmpty() &&
               rating >= 1 && rating <= 5;
    }
    
    // Override Methods
    
    @Override
    public String toString() {
        return "Feedback{" +
                "feedbackId='" + feedbackId + '\'' +
                ", userId='" + userId + '\'' +
                ", eventId='" + eventId + '\'' +
                ", rating=" + rating + "/5" +
                ", sentiment=" + getSentiment() +
                ", category='" + feedbackCategory + '\'' +
                ", timestamp=" + getFormattedTimestamp() +
                ", processed=" + isProcessed +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Feedback feedback = (Feedback) o;
        
        return feedbackId != null ? feedbackId.equals(feedback.feedbackId) : feedback.feedbackId == null;
    }
    
    @Override
    public int hashCode() {
        return feedbackId != null ? feedbackId.hashCode() : 0;
    }
}