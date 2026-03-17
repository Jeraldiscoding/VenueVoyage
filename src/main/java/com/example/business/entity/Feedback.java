package com.example.business.entity;

import java.time.LocalDateTime;

/**
 * Represents user feedback and ratings for events or app experience.
 * Contains information about ratings, comments, and feedback categories.
 */
public class Feedback {
    // Attributes
    private String feedbackId;
    private String userId;
    private String eventId;
    private int rating; // 1-5
    private String comment;
    private String feedbackCategory;
    private LocalDateTime timestamp;
    private boolean isProcessed;
    private String adminResponse;

    /**
     * Default constructor
     */
    public Feedback() {
        this.timestamp = LocalDateTime.now();
        this.isProcessed = false;
    }

    /**
     * Constructor with essential parameters
     * 
     * @param feedbackId Unique identifier
     * @param userId     User who submitted feedback
     * @param eventId    Related event ID (optional)
     * @param rating     Rating 1-5
     * @param comment    Feedback text
     */
    public Feedback(String feedbackId, String userId, String eventId,
            int rating, String comment) {
        this.feedbackId = feedbackId;
        this.userId = userId;
        this.eventId = eventId;
        this.rating = Math.max(1, Math.min(5, rating)); // Clamp to 1-5
        this.comment = comment;
        this.timestamp = LocalDateTime.now();
        this.isProcessed = false;
    }

    /**
     * Full constructor
     * 
     * @param feedbackId       Unique identifier
     * @param userId           User who submitted feedback
     * @param eventId          Related event ID (optional)
     * @param rating           Rating 1-5
     * @param comment          Feedback text
     * @param feedbackCategory Category of feedback
     */
    public Feedback(String feedbackId, String userId, String eventId,
            int rating, String comment, String feedbackCategory) {
        this.feedbackId = feedbackId;
        this.userId = userId;
        this.eventId = eventId;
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

    public String getFeedbackCategory() {
        return feedbackCategory;
    }

    public void setFeedbackCategory(String feedbackCategory) {
        this.feedbackCategory = feedbackCategory;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isProcessed() {
        return isProcessed;
    }

    public void setProcessed(boolean processed) {
        isProcessed = processed;
    }

    public String getAdminResponse() {
        return adminResponse;
    }

    public void setAdminResponse(String adminResponse) {
        this.adminResponse = adminResponse;
    }

    // Utility Methods

    /**
     * Check if feedback is positive (rating >= 4)
     * 
     * @return true if rating is 4 or 5, false otherwise
     */
    public boolean isPositive() {
        return rating >= 4;
    }

    /**
     * Check if feedback is negative (rating <= 2)
     * 
     * @return true if rating is 1 or 2, false otherwise
     */
    public boolean isNegative() {
        return rating <= 2;
    }

    /**
     * Check if feedback is neutral (rating == 3)
     * 
     * @return true if rating is 3, false otherwise
     */
    public boolean isNeutral() {
        return rating == 3;
    }

    /**
     * Get rating as stars (e.g., "★★★★☆")
     * 
     * @return String representation of rating as stars
     */
    public String getRatingAsStars() {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= rating) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }

    /**
     * Get sentiment description
     * 
     * @return "Positive", "Neutral", or "Negative"
     */
    public String getSentiment() {
        if (isPositive())
            return "Positive";
        if (isNegative())
            return "Negative";
        return "Neutral";
    }

    /**
     * Get sentiment icon/emoji
     * 
     * @return Icon representing sentiment
     */
    public String getSentimentIcon() {
        if (rating == 5)
            return "😄";
        if (rating == 4)
            return "🙂";
        if (rating == 3)
            return "😐";
        if (rating == 2)
            return "☹️";
        return "😠";
    }

    /**
     * Mark feedback as processed
     */
    public void markAsProcessed() {
        this.isProcessed = true;
    }

    /**
     * Check if feedback has a comment
     * 
     * @return true if comment exists and is not empty, false otherwise
     */
    public boolean hasComment() {
        return comment != null && !comment.trim().isEmpty();
    }

    /**
     * Check if feedback is related to an event
     * 
     * @return true if eventId exists, false otherwise
     */
    public boolean isEventRelated() {
        return eventId != null && !eventId.trim().isEmpty();
    }

    /**
     * Check if admin has responded
     * 
     * @return true if admin response exists, false otherwise
     */
    public boolean hasAdminResponse() {
        return adminResponse != null && !adminResponse.trim().isEmpty();
    }

    /**
     * Get comment preview (first 100 characters)
     * 
     * @return Comment preview
     */
    public String getCommentPreview() {
        if (comment == null || comment.isEmpty())
            return "No comment";
        if (comment.length() <= 100)
            return comment;
        return comment.substring(0, 97) + "...";
    }

    /**
     * Get formatted timestamp
     * 
     * @return Formatted timestamp string
     */
    public String getFormattedTimestamp() {
        if (timestamp == null)
            return "Unknown";
        return timestamp.toString();
    }

    /**
     * Get rating percentage (e.g., 80% for rating 4)
     * 
     * @return Rating as percentage (0-100)
     */
    public int getRatingPercentage() {
        return (rating * 100) / 5;
    }

    /**
     * Get friendly category name
     * 
     * @return User-friendly category name
     */
    public String getFriendlyCategoryName() {
        if (feedbackCategory == null)
            return "General";
        switch (feedbackCategory.toUpperCase()) {
            case "EVENT":
                return "Event Experience";
            case "APP":
                return "App Experience";
            case "TRAFFIC":
                return "Traffic Prediction";
            case "TRANSPORT":
                return "Transport Suggestion";
            case "PARKING":
                return "Parking Information";
            case "NAVIGATION":
                return "Navigation";
            default:
                return feedbackCategory;
        }
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "feedbackId='" + feedbackId + '\'' +
                ", userId='" + userId + '\'' +
                ", eventId='" + eventId + '\'' +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", feedbackCategory='" + feedbackCategory + '\'' +
                ", timestamp=" + timestamp +
                ", isProcessed=" + isProcessed +
                '}';
    }
}
