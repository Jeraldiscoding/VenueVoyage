package com.example.data.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.business.entity.Feedback;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for Feedback entity.
 * Handles all database operations related to user feedback
 * using SQLite (app.db).
 */
public class FeedbackDAO {

    // ------------------------------------------------------------------------
    // CREATE / SAVE
    // ------------------------------------------------------------------------

    /**
     * Save a new feedback record into app.db or update if it already exists.
     *
     * @param feedback Feedback object to save.
     * @return The saved Feedback.
     */
    public Feedback save(Feedback feedback) {
        if (feedback == null || feedback.getFeedbackId() == null)
            throw new IllegalArgumentException("Feedback and feedbackId cannot be null");

        String sql = "INSERT INTO feedback (feedback_id, user_id, event_id, rating, comment, " +
                    "feedback_category, timestamp, is_processed, admin_response) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT(feedback_id) DO UPDATE SET " +
                    "user_id = excluded.user_id, " +
                    "event_id = excluded.event_id, " +
                    "rating = excluded.rating, " +
                    "comment = excluded.comment, " +
                    "feedback_category = excluded.feedback_category, " +
                    "timestamp = excluded.timestamp, " +
                    "is_processed = excluded.is_processed, " +
                    "admin_response = excluded.admin_response;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, feedback.getFeedbackId());
            ps.setString(2, feedback.getUserId());
            ps.setString(3, feedback.getEventId());
            ps.setInt(4, feedback.getRating());
            ps.setString(5, feedback.getComment());
            ps.setString(6, feedback.getFeedbackCategory());
            ps.setString(7,
                feedback.getTimestamp() != null ? feedback.getTimestamp().toString() : LocalDateTime.now().toString());
            ps.setInt(8, feedback.isProcessed() ? 1 : 0);
            ps.setString(9, feedback.getAdminResponse());
            ps.executeUpdate();

            System.out.println("Feedback saved to app.db → " + feedback.getFeedbackId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return feedback;
    }

    /**
     * Save feedback quickly using primitive parameters.
     *
     * @param feedbackId Feedback ID.
     * @param userId User ID.
     * @param eventId Event ID.
     * @param rating Rating (1-5).
     * @param comment Comment text.
     * @return The saved Feedback object.
     */
    public Feedback saveFeedback(String feedbackId, String userId, String eventId,
                                 int rating, String comment) {
        Feedback feedback = new Feedback(feedbackId, userId, eventId, rating, comment);
        return save(feedback);
    }

    // ------------------------------------------------------------------------
    // READ
    // ------------------------------------------------------------------------

    /**
     * Find feedback by ID.
     *
     * @param feedbackId Feedback ID to search.
     * @return Feedback object if found, else null.
     */
    public Feedback findById(String feedbackId) {
        String sql = "SELECT * FROM feedback WHERE feedback_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, feedbackId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get all feedback entries for a specific user.
     *
     * @param userId User ID.
     * @return List of Feedback by the user.
     */
    public List<Feedback> findByUserId(String userId) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE user_id = ? ORDER BY datetime(timestamp) DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Get all feedback entries for a given event.
     *
     * @param eventId Event ID.
     * @return List of Feedback related to the event.
     */
    public List<Feedback> findByEventId(String eventId) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE event_id = ? ORDER BY datetime(timestamp) DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eventId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find feedback by category type.
     *
     * @param category Feedback category.
     * @return List of feedback entries of that category.
     */
    public List<Feedback> findByCategory(String category) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE feedback_category = ? ORDER BY datetime(timestamp) DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve positive feedback (rating >= 4).
     *
     * @return List of positive feedback.
     */
    public List<Feedback> findPositiveFeedback() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE rating >= 4 ORDER BY datetime(timestamp) DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve negative feedback (rating <= 2).
     *
     * @return List of negative feedback.
     */
    public List<Feedback> findNegativeFeedback() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE rating <= 2 ORDER BY datetime(timestamp) DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve unprocessed feedback entries.
     *
     * @return List of feedback where is_processed = false.
     */
    public List<Feedback> findUnprocessed() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE is_processed = 0 ORDER BY datetime(timestamp) DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ------------------------------------------------------------------------
    // ANALYTICS
    // ------------------------------------------------------------------------

    /**
     * Calculate the average rating for a specific event.
     *
     * @param eventId Event ID.
     * @return The average rating, or 0.0 if no feedback exists.
     */
    public double getAverageRatingForEvent(String eventId) {
        String sql = "SELECT AVG(rating) AS avg_rating FROM feedback WHERE event_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eventId);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble("avg_rating");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Count how many feedback records exist for an event.
     *
     * @param eventId Event ID.
     * @return Count of feedback.
     */
    public int getFeedbackCountForEvent(String eventId) {
        String sql = "SELECT COUNT(*) AS total FROM feedback WHERE event_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eventId);
            ResultSet rs = ps.executeQuery();
            return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ------------------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------------------

    /**
     * Mark a feedback as processed.
     *
     * @param feedbackId Feedback ID.
     * @return The updated Feedback.
     */
    public Feedback markAsProcessed(String feedbackId) {
        String sql = "UPDATE feedback SET is_processed = 1 WHERE feedback_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, feedbackId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Feedback marked as processed: " + feedbackId);
        return findById(feedbackId);
    }

    /**
     * Add an admin response to a feedback entry.
     *
     * @param feedbackId Feedback ID.
     * @param adminResponse Response text.
     * @return Updated Feedback object.
     */
    public Feedback addAdminResponse(String feedbackId, String adminResponse) {
        String sql = "UPDATE feedback SET admin_response = ?, is_processed = 1 WHERE feedback_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, adminResponse);
            ps.setString(2, feedbackId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Admin response updated for feedback: " + feedbackId);
        return findById(feedbackId);
    }

    /**
     * Update a feedback record’s details.
     *
     * @param feedback Feedback object containing new values.
     * @return Updated Feedback object.
     */
    public Feedback update(Feedback feedback) {
        if (feedback == null || feedback.getFeedbackId() == null)
            throw new IllegalArgumentException("Feedback and feedbackId cannot be null");

        String sql = "UPDATE feedback " +
               "SET user_id=?, event_id=?, rating=?, comment=?, " +
                   "feedback_category=?, timestamp=?, is_processed=?, " +
                   "admin_response=? " +
             "WHERE feedback_id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, feedback.getUserId());
            ps.setString(2, feedback.getEventId());
            ps.setInt(3, feedback.getRating());
            ps.setString(4, feedback.getComment());
            ps.setString(5, feedback.getFeedbackCategory());
            ps.setString(6, feedback.getTimestamp() != null ? feedback.getTimestamp().toString() : null);
            ps.setInt(7, feedback.isProcessed() ? 1 : 0);
            ps.setString(8, feedback.getAdminResponse());
            ps.setString(9, feedback.getFeedbackId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Feedback updated: " + feedback.getFeedbackId());
        return findById(feedback.getFeedbackId());
    }

    // ------------------------------------------------------------------------
    // DELETE
    // ------------------------------------------------------------------------

    /**
     * Delete a feedback record from app.db.
     *
     * @param feedbackId Feedback ID.
     * @return true if record deleted, false otherwise.
     */
    public boolean delete(String feedbackId) {
        String sql = "DELETE FROM feedback WHERE feedback_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, feedbackId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ------------------------------------------------------------------------
    // COUNT
    // ------------------------------------------------------------------------

    /**
     * Count total number of feedback in app.db.
     *
     * @return Total record count.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM feedback";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Count number of unprocessed feedback entries.
     *
     * @return Total unprocessed feedback count.
     */
    public int countUnprocessed() {
        String sql = "SELECT COUNT(*) AS total FROM feedback WHERE is_processed = 0";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ------------------------------------------------------------------------
    // CLEAR
    // ------------------------------------------------------------------------

    /**
     * Delete all feedback data from app.db (for testing / reset).
     */
    public void clear() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM feedback");
            System.out.println("All feedback cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------------
    // HELPER
    // ------------------------------------------------------------------------

    /**
     * Convert a single ResultSet row into a Feedback entity.
     *
     * @param rs ResultSet row.
     * @return Mapped Feedback object.
     * @throws SQLException If any SQL read fails.
     */
    private Feedback mapRow(ResultSet rs) throws SQLException {
        Feedback f = new Feedback();
        f.setFeedbackId(rs.getString("feedback_id"));
        f.setUserId(rs.getString("user_id"));
        f.setEventId(rs.getString("event_id"));
        f.setRating(rs.getInt("rating"));
        f.setComment(rs.getString("comment"));
        f.setFeedbackCategory(rs.getString("feedback_category"));

        String ts = rs.getString("timestamp");
        if (ts != null) f.setTimestamp(LocalDateTime.parse(ts));

        f.setProcessed(rs.getInt("is_processed") == 1);
        f.setAdminResponse(rs.getString("admin_response"));
        return f;
    }
}
