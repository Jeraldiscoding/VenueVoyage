package com.example.data.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.business.entity.Notification;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for Notification entity.
 * Handles all database operations related to notifications using SQLite (app.db).
 */
public class NotificationDAO {

    // ------------------------------------------------------------------------
    // CREATE / UPSERT
    // ------------------------------------------------------------------------

    /**
     * Save a new notification or update existing one.
     *
     * @param notification Notification to be saved.
     * @return The saved or updated Notification.
     */
    public Notification save(Notification notification) {
        if (notification == null || notification.getNotificationId() == null)
            throw new IllegalArgumentException("Notification and notificationId cannot be null");

        String sql = "INSERT INTO notification ("
            + "notification_id, user_id, event_id, notification_type, priority, "
            + "title, message, timestamp, is_read, action_url"
            + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT(notification_id) DO UPDATE SET "
            + "user_id = excluded.user_id, "
            + "event_id = excluded.event_id, "
            + "notification_type = excluded.notification_type, "
            + "priority = excluded.priority, "
            + "title = excluded.title, "
            + "message = excluded.message, "
            + "timestamp = excluded.timestamp, "
            + "is_read = excluded.is_read, "
            + "action_url = excluded.action_url;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, notification.getNotificationId());
            ps.setString(2, notification.getUserId());
            ps.setString(3, notification.getEventId());
            ps.setString(4, notification.getNotificationType());
            ps.setString(5, notification.getPriority());
            ps.setString(6, notification.getTitle());
            ps.setString(7, notification.getMessage());
            ps.setString(8,
                    notification.getTimestamp() != null
                            ? notification.getTimestamp().toString()
                            : LocalDateTime.now().toString());
            ps.setInt(9, notification.isRead() ? 1 : 0);
            ps.setString(10, notification.getActionUrl());
            ps.executeUpdate();

            System.out.println("Notification saved to app.db → " + notification.getNotificationId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notification;
    }

    // ------------------------------------------------------------------------
    // READ / QUERY
    // ------------------------------------------------------------------------

    /**
     * Find a notification by ID.
     *
     * @param notificationId Notification identifier.
     * @return Notification if found, else null.
     */
    public Notification findById(String notificationId) {
        String sql = "SELECT * FROM notification WHERE notification_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notificationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieve all notifications for a given user.
     *
     * @param userId User ID.
     * @return List of Notification for the user.
     */
    public List<Notification> findByUserId(String userId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY datetime(timestamp) DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve unread notifications of a user.
     *
     * @param userId User ID.
     * @return List of unread notifications.
     */
    public List<Notification> findUnreadByUserId(String userId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notification WHERE user_id = ? AND is_read = 0 ORDER BY datetime(timestamp) DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find urgent (priority='URGENT') notifications for a user.
     *
     * @param userId User identifier.
     * @return List of urgent notifications.
     */
    public List<Notification> findUrgentByUserId(String userId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notification WHERE user_id = ? AND UPPER(priority)='URGENT' ORDER BY datetime(timestamp) DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve notifications related to a specific event.
     *
     * @param eventId Event identifier.
     * @return List of related notifications.
     */
    public List<Notification> findByEventId(String eventId) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notification WHERE event_id = ? ORDER BY datetime(timestamp) DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eventId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ------------------------------------------------------------------------
    // UPDATE
    // ------------------------------------------------------------------------

    /**
     * Mark a notification as read.
     *
     * @param notificationId Notification ID.
     * @return Updated Notification record.
     */
    public Notification markAsRead(String notificationId) {
        String sql = "UPDATE notification SET is_read = 1 WHERE notification_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notificationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Marked as read → " + notificationId);
        return findById(notificationId);
    }

    /**
     * Mark all notifications belonging to a user as read.
     *
     * @param userId User ID.
     * @return Number of rows updated.
     */
    public int markAllAsReadForUser(String userId) {
        String sql = "UPDATE notification SET is_read = 1 WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Update an existing notification record.
     *
     * @param notification Notification object containing updated info.
     * @return Updated Notification.
     */
    public Notification update(Notification notification) {
        if (notification == null || notification.getNotificationId() == null)
            throw new IllegalArgumentException("Notification and notificationId cannot be null");

        String sql =
                "UPDATE feedback SET user_id=?, event_id=?, rating=?, comment=?," +
                " feedback_category=?, timestamp=?, is_processed=?, admin_response=? " +
                "WHERE feedback_id=?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notification.getUserId());
            ps.setString(2, notification.getEventId());
            ps.setString(3, notification.getNotificationType());
            ps.setString(4, notification.getPriority());
            ps.setString(5, notification.getTitle());
            ps.setString(6, notification.getMessage());
            ps.setString(7, notification.getTimestamp() != null
                    ? notification.getTimestamp().toString()
                    : LocalDateTime.now().toString());
            ps.setInt(8, notification.isRead() ? 1 : 0);
            ps.setString(9, notification.getActionUrl());
            ps.setString(10, notification.getNotificationId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("Notification updated in app.db → " + notification.getNotificationId());
        return findById(notification.getNotificationId());
    }

    // ------------------------------------------------------------------------
    // DELETE
    // ------------------------------------------------------------------------

    /**
     * Delete a notification.
     *
     * @param notificationId Notification ID.
     * @return true if deleted, false otherwise.
     */
    public boolean delete(String notificationId) {
        String sql = "DELETE FROM notification WHERE notification_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notificationId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Delete old notifications (older than specified days) for a user.
     *
     * @param userId User ID.
     * @param daysOld Age threshold in days.
     * @return Number of notifications deleted.
     */
    public int deleteOldNotifications(String userId, int daysOld) {
        String sql = "DELETE FROM notification\n"
                + " WHERE user_id = ?\n"
                + "   AND datetime(timestamp) < datetime('now', '-' || ? || ' day');";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setInt(2, daysOld);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ------------------------------------------------------------------------
    // COUNT
    // ------------------------------------------------------------------------

    /**
     * Count unread notifications for a user.
     *
     * @param userId User ID.
     * @return Number of unread notifications.
     */
    public int countUnreadByUserId(String userId) {
        String sql = "SELECT COUNT(*) AS total FROM notification WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Count all notifications.
     *
     * @return Total number of notification records.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM notification";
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
     * Delete all notifications from app.db (for test reset).
     */
    public void clear() {
        String sql = "DELETE FROM notification";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("All notifications cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------------
    // HELPER
    // ------------------------------------------------------------------------

    /**
     * Map a single SQL ResultSet row to a Notification entity.
     *
     * @param rs The ResultSet pointing to current row.
     * @return Populated Notification object.
     * @throws SQLException if column read fails.
     */
    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getString("notification_id"));
        n.setUserId(rs.getString("user_id"));
        n.setEventId(rs.getString("event_id"));
        n.setNotificationType(rs.getString("notification_type"));
        n.setPriority(rs.getString("priority"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));

        String ts = rs.getString("timestamp");
        if (ts != null) n.setTimestamp(LocalDateTime.parse(ts));

        n.setRead(rs.getInt("is_read") == 1);
        n.setActionUrl(rs.getString("action_url"));
        return n;
    }
}
