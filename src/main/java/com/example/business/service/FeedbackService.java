package com.example.business.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import com.example.business.entity.Event;
import com.example.business.entity.Feedback;
import com.example.business.entity.User;
import com.example.data.DAO.EventDAO;
import com.example.data.DAO.FeedbackDAO;
import com.example.data.DAO.UserDAO;

public class FeedbackService {
    private final FeedbackDAO feedbackDAO;
    private final EventDAO eventDAO;
    private final UserDAO userDAO;

    /**
     * Constructor initializes all DAO dependencies
     */
    public FeedbackService() {
        this.feedbackDAO = new FeedbackDAO();
        this.eventDAO = new EventDAO();
        this.userDAO = new UserDAO();
    }

    /**
     * Constructor with dependency injection for testing
     */
    public FeedbackService(FeedbackDAO feedbackDAO, EventDAO eventDAO, UserDAO userDAO) {
        this.feedbackDAO = feedbackDAO;
        this.eventDAO = eventDAO;
        this.userDAO = userDAO;
    }

    // ==================== Feedback Submission Methods ====================

    /**
     * Submit feedback for an event
     * @param userId User ID
     * @param eventId Event ID
     * @param rating Rating (1-5)
     * @param comment Feedback comment
     * @param category Feedback category
     * @return Created Feedback object or null if failed
     */
    public Feedback submitFeedback(String userId, String eventId, int rating, 
                                   String comment, String category) {
        // Validate inputs
        if (userId == null || eventId == null) {
            System.out.println("Feedback submission failed: Invalid user or event ID");
            return null;
        }

        if (rating < 1 || rating > 5) {
            System.out.println("Feedback submission failed: Rating must be between 1 and 5");
            return null;
        }

        // Check if user and event exist
        User user = userDAO.findById(userId);
        Event event = eventDAO.findById(eventId);

        if (user == null) {
            System.out.println("Feedback submission failed: User not found");
            return null;
        }

        if (event == null) {
            System.out.println("Feedback submission failed: Event not found");
            return null;
        }

        // Create feedback
        Feedback feedback = new Feedback();
        feedback.setFeedbackId(UUID.randomUUID().toString());
        feedback.setUserId(userId);
        feedback.setEventId(eventId);
        feedback.setRating(rating);
        feedback.setComment(comment);
        feedback.setFeedbackCategory(category != null ? category : "GENERAL");
        feedback.setTimestamp(LocalDateTime.now());

        Feedback savedFeedback = feedbackDAO.save(feedback);
        System.out.println("Feedback submitted by " + user.getUsername() + 
                         " for event: " + event.getName() + 
                         " (Rating: " + rating + "/5)");
        return savedFeedback;
    }

    /**
     * Submit feedback with default category
     * @param userId User ID
     * @param eventId Event ID
     * @param rating Rating (1-5)
     * @param comment Feedback comment
     * @return Created Feedback object or null if failed
     */
    public Feedback submitFeedback(String userId, String eventId, int rating, String comment) {
        return submitFeedback(userId, eventId, rating, comment, "GENERAL");
    }

    // ==================== Feedback Query Methods ====================

    /**
     * Get feedback by ID
     * @param feedbackId Feedback ID
     * @return Feedback object or null if not found
     */
    public Feedback getFeedbackById(String feedbackId) {
        return feedbackDAO.findById(feedbackId);
    }

    /**
     * Get all feedback submitted by a user
     * @param userId User ID
     * @return List of feedback
     */
    public List<Feedback> getFeedbackByUser(String userId) {
        return feedbackDAO.findByUserId(userId);
    }

    /**
     * Get all feedback for an event
     * @param eventId Event ID
     * @return List of feedback
     */
    public List<Feedback> getFeedbackByEvent(String eventId) {
        return feedbackDAO.findByEventId(eventId);
    }

    /**
     * Get feedback by category
     * @param category Feedback category
     * @return List of feedback
     */
    public List<Feedback> getFeedbackByCategory(String category) {
        return feedbackDAO.findByCategory(category);
    }

    /**
     * Get positive feedback (rating >= 4)
     * @param eventId Event ID
     * @return List of positive feedback
     */
    public List<Feedback> getPositiveFeedback(String eventId) {
        return feedbackDAO.findByEventId(eventId).stream()
                .filter(Feedback::isPositive)
                .collect(Collectors.toList());
    }

    /**
     * Get negative feedback (rating <= 2)
     * @param eventId Event ID
     * @return List of negative feedback
     */
    public List<Feedback> getNegativeFeedback(String eventId) {
        return feedbackDAO.findByEventId(eventId).stream()
                .filter(Feedback::isNegative)
                .collect(Collectors.toList());
    }

    // ==================== Feedback Analysis Methods ====================

    /**
     * Calculate average rating for an event
     * @param eventId Event ID
     * @return Average rating (0.0 to 5.0), or 0.0 if no feedback
     */
    public double calculateAverageRating(String eventId) {
        List<Feedback> feedbackList = feedbackDAO.findByEventId(eventId);
        
        if (feedbackList.isEmpty()) {
            return 0.0;
        }

        double sum = feedbackList.stream()
                .mapToInt(Feedback::getRating)
                .sum();

        return sum / feedbackList.size();
    }

    /**
     * Get rating distribution for an event
     * @param eventId Event ID
     * @return Map of rating (1-5) to count
     */
    public Map<Integer, Long> getRatingDistribution(String eventId) {
        List<Feedback> feedbackList = feedbackDAO.findByEventId(eventId);
        
        Map<Integer, Long> distribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0L);
        }

        feedbackList.stream()
                .collect(Collectors.groupingBy(Feedback::getRating, Collectors.counting()))
                .forEach(distribution::put);

        return distribution;
    }

    /**
     * Get sentiment distribution for an event
     * @param eventId Event ID
     * @return Map of sentiment to count
     */
    public Map<String, Long> getSentimentDistribution(String eventId) {
        List<Feedback> feedbackList = feedbackDAO.findByEventId(eventId);
        
        return feedbackList.stream()
                .collect(Collectors.groupingBy(Feedback::getSentiment, Collectors.counting()));
    }

    /**
     * Generate feedback summary for an event
     * @param eventId Event ID
     * @return Feedback summary string
     */
    public String generateFeedbackSummary(String eventId) {
        List<Feedback> feedbackList = feedbackDAO.findByEventId(eventId);
        
        if (feedbackList.isEmpty()) {
            return "No feedback available for this event.";
        }

        double avgRating = calculateAverageRating(eventId);
        long positiveCount = feedbackList.stream().filter(Feedback::isPositive).count();
        long negativeCount = feedbackList.stream().filter(Feedback::isNegative).count();
        long neutralCount = feedbackList.size() - positiveCount - negativeCount;

        return String.format(
                "Feedback Summary:\n" +
                "Total Feedback: %d\n" +
                "Average Rating: %.2f/5.0\n" +
                "Positive: %d (%.1f%%)\n" +
                "Neutral: %d (%.1f%%)\n" +
                "Negative: %d (%.1f%%)",
                feedbackList.size(),
                avgRating,
                positiveCount, (positiveCount * 100.0 / feedbackList.size()),
                neutralCount, (neutralCount * 100.0 / feedbackList.size()),
                negativeCount, (negativeCount * 100.0 / feedbackList.size())
        );
    }

    /**
     * Get top-rated events
     * @param limit Number of events to return
     * @return List of event IDs sorted by rating (highest first)
     */
    public List<String> getTopRatedEvents(int limit) {
        List<Event> events = eventDAO.findAll();
        
        return events.stream()
                .map(event -> new Object() {
                    String eventId = event.getEventId();
                    double avgRating = calculateAverageRating(event.getEventId());
                })
                .filter(obj -> obj.avgRating > 0)
                .sorted((a, b) -> Double.compare(b.avgRating, a.avgRating))
                .limit(limit)
                .map(obj -> obj.eventId)
                .collect(Collectors.toList());
    }

    /**
     * Get feedback statistics for all events
     * @return Map of event ID to average rating
     */
    public Map<String, Double> getAllEventRatings() {
        List<Event> events = eventDAO.findAll();
        Map<String, Double> ratings = new HashMap<>();

        for (Event event : events) {
            double avgRating = calculateAverageRating(event.getEventId());
            if (avgRating > 0) {
                ratings.put(event.getEventId(), avgRating);
            }
        }

        return ratings;
    }

    // ==================== Feedback Management Methods ====================

    /**
     * Update feedback
     * @param feedbackId Feedback ID
     * @param rating New rating
     * @param comment New comment
     * @return Updated feedback or null if failed
     */
    public Feedback updateFeedback(String feedbackId, int rating, String comment) {
        Feedback feedback = feedbackDAO.findById(feedbackId);
        if (feedback == null) {
            System.out.println("Feedback update failed: Feedback not found");
            return null;
        }

        feedback.setRating(rating);
        feedback.setComment(comment);
        feedback.setTimestamp(LocalDateTime.now());

        Feedback updated = feedbackDAO.save(feedback);
        System.out.println("Feedback updated: " + feedbackId);
        return updated;
    }

    /**
     * Delete feedback
     * @param feedbackId Feedback ID
     * @return true if deletion successful
     */
    public boolean deleteFeedback(String feedbackId) {
        boolean deleted = feedbackDAO.delete(feedbackId);
        if (deleted) {
            System.out.println("Feedback deleted: " + feedbackId);
        }
        return deleted;
    }

    /**
     * Get all feedback
     * @return List of all feedback
     */
    public List<Feedback> getAllFeedback() {
        return feedbackDAO.findUnprocessed();
    }

    /**
     * Get recent feedback
     * @param hours Number of hours to look back
     * @return List of feedback submitted in the last N hours
     */
    public List<Feedback> getRecentFeedback(int hours) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hours);
        
        return feedbackDAO.findUnprocessed().stream()
                .filter(feedback -> feedback.getTimestamp().isAfter(cutoffTime))
                .sorted((f1, f2) -> f2.getTimestamp().compareTo(f1.getTimestamp()))
                .collect(Collectors.toList());
    }

    /**
     * Check if user has already submitted feedback for an event
     * @param userId User ID
     * @param eventId Event ID
     * @return true if feedback exists, false otherwise
     */
    public boolean hasFeedback(String userId, String eventId) {
        return feedbackDAO.findByUserId(userId).stream()
                .anyMatch(feedback -> feedback.getEventId().equals(eventId));
    }
}