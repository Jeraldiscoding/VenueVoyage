package com.example.data.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.business.entity.NotificationPreference;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for NotificationPreference entity.
 * Handles all database operations for user notification preferences using SQLite (app.db).
 */
public class NotificationPreferenceDAO {

    /**
     * Save a new notification preference or update an existing one.
     * 
     * @param preference The NotificationPreference object to save or update.
     * @return The saved NotificationPreference.
     */
    public NotificationPreference save(NotificationPreference preference) {
        if (preference == null || preference.getPreferenceId() == null)
            throw new IllegalArgumentException("NotificationPreference and preferenceId cannot be null");

        String sql = "INSERT INTO notification_preference (preference_id, user_id, notification_type, enabled) "
                   + "VALUES (?, ?, ?, ?) "
                   + "ON CONFLICT(preference_id) DO UPDATE SET "
                   + "user_id = excluded.user_id, "
                   + "notification_type = excluded.notification_type, "
                   + "enabled = excluded.enabled;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, preference.getPreferenceId());
            ps.setString(2, preference.getUserId());
            ps.setString(3, preference.getNotificationType());
            ps.setInt(4, preference.isEnabled() ? 1 : 0);
            ps.executeUpdate();
            System.out.println("NotificationPreference saved to app.db → " + preference.getPreferenceId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return preference;
    }

    /**
     * Find a NotificationPreference by its unique ID.
     * 
     * @param preferenceId The ID of the preference to find.
     * @return NotificationPreference if found, otherwise null.
     */
    public NotificationPreference findById(String preferenceId) {
        String sql = "SELECT * FROM notification_preference WHERE preference_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, preferenceId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Find all preferences belonging to a user.
     * 
     * @param userId The user ID.
     * @return List of NotificationPreference for the user.
     */
    public List<NotificationPreference> findByUserId(String userId) {
        List<NotificationPreference> list = new ArrayList<>();
        String sql = "SELECT * FROM notification_preference WHERE user_id = ?";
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
     * Find a single preference for a user and specific notification type.
     * 
     * @param userId The user ID.
     * @param notificationType The notification type.
     * @return The NotificationPreference object if found, otherwise null.
     */
    public NotificationPreference findByUserIdAndType(String userId, String notificationType) {
        String sql = "SELECT * FROM notification_preference WHERE user_id = ? AND notification_type = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, notificationType);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get all enabled preferences for a user.
     * 
     * @param userId The user ID.
     * @return List of enabled NotificationPreference objects.
     */
    public List<NotificationPreference> findEnabledByUserId(String userId) {
        List<NotificationPreference> list = new ArrayList<>();
        String sql = "SELECT * FROM notification_preference WHERE user_id = ? AND enabled = 1";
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
     * Get all disabled preferences for a user.
     * 
     * @param userId The user ID.
     * @return List of disabled NotificationPreference objects.
     */
    public List<NotificationPreference> findDisabledByUserId(String userId) {
        List<NotificationPreference> list = new ArrayList<>();
        String sql = "SELECT * FROM notification_preference WHERE user_id = ? AND enabled = 0";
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
     * Check if a user has enabled a particular notification type.
     * 
     * @param userId The user ID.
     * @param notificationType The notification type.
     * @return true if enabled, false otherwise.
     */
    public boolean isNotificationEnabled(String userId, String notificationType) {
        NotificationPreference pref = findByUserIdAndType(userId, notificationType);
        return pref != null && pref.isEnabled();
    }

    /**
     * Enable a specific notification type for a user.
     * 
     * @param userId The user ID.
     * @param notificationType The notification type.
     * @return Updated NotificationPreference or null if not found.
     */
    public NotificationPreference enableNotification(String userId, String notificationType) {
        String sql = "UPDATE notification_preference SET enabled = 1 WHERE user_id = ? AND notification_type = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, notificationType);
            ps.executeUpdate();
            System.out.println("Notification enabled: " + notificationType + " for user " + userId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return findByUserIdAndType(userId, notificationType);
    }

    /**
     * Disable a specific notification type for a user.
     * 
     * @param userId The user ID.
     * @param notificationType The notification type.
     * @return Updated NotificationPreference or null if not found.
     */
    public NotificationPreference disableNotification(String userId, String notificationType) {
        String sql = "UPDATE notification_preference SET enabled = 0 WHERE user_id = ? AND notification_type = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, notificationType);
            ps.executeUpdate();
            System.out.println("Notification disabled: " + notificationType + " for user " + userId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return findByUserIdAndType(userId, notificationType);
    }

    /**
     * Toggle a user's notification preference on or off.
     * 
     * @param userId The user ID.
     * @param notificationType Notification type.
     * @return Updated NotificationPreference or null if not found.
     */
    public NotificationPreference toggleNotification(String userId, String notificationType) {
        NotificationPreference pref = findByUserIdAndType(userId, notificationType);
        if (pref != null) {
            boolean newStatus = !pref.isEnabled();
            String sql = "UPDATE notification_preference SET enabled = ? WHERE preference_id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, newStatus ? 1 : 0);
                ps.setString(2, pref.getPreferenceId());
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return findByUserIdAndType(userId, notificationType);
        }
        return null;
    }

    /**
     * Enable all notification preferences for a user.
     * 
     * @param userId The user ID.
     * @return The number of preferences updated.
     */
    public int enableAllForUser(String userId) {
        String sql = "UPDATE notification_preference SET enabled = 1 WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            int count = ps.executeUpdate();
            System.out.println("Enabled " + count + " preferences for user " + userId);
            return count;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Disable all notification preferences for a user.
     * 
     * @param userId The user ID.
     * @return The number of preferences updated.
     */
    public int disableAllForUser(String userId) {
        String sql = "UPDATE notification_preference SET enabled = 0 WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            int count = ps.executeUpdate();
            System.out.println("Disabled " + count + " preferences for user " + userId);
            return count;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Update a preference record completely.
     * 
     * @param preference The updated NotificationPreference object.
     * @return Updated NotificationPreference.
     */
    public NotificationPreference update(NotificationPreference preference) {
        if (preference == null || preference.getPreferenceId() == null)
            throw new IllegalArgumentException("NotificationPreference and preferenceId cannot be null");

        String sql = "UPDATE notification_preference SET user_id = ?, notification_type = ?, enabled = ? "
                   + "WHERE preference_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, preference.getUserId());
            ps.setString(2, preference.getNotificationType());
            ps.setInt(3, preference.isEnabled() ? 1 : 0);
            ps.setString(4, preference.getPreferenceId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("NotificationPreference updated: " + preference.getPreferenceId());
        return findById(preference.getPreferenceId());
    }

    /**
     * Delete a notification preference by ID.
     * 
     * @param preferenceId The preference ID.
     * @return true if deleted, false otherwise.
     */
    public boolean delete(String preferenceId) {
        String sql = "DELETE FROM notification_preference WHERE preference_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, preferenceId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Delete all preferences belonging to a user.
     * 
     * @param userId The user ID.
     * @return The number of deleted preferences.
     */
    public int deleteAllForUser(String userId) {
        String sql = "DELETE FROM notification_preference WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            int count = ps.executeUpdate();
            System.out.println("Deleted " + count + " preferences for user " + userId);
            return count;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Count total number of preferences in the database.
     * 
     * @return Total count of preferences.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM notification_preference";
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
     * Count number of enabled preferences for a user.
     * 
     * @param userId The user ID.
     * @return Number of enabled preferences for the user.
     */
    public int countEnabledForUser(String userId) {
        String sql = "SELECT COUNT(*) AS total FROM notification_preference WHERE user_id = ? AND enabled = 1";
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
     * Clear all notification preferences (for testing/reset).
     */
    public void clear() {
        String sql = "DELETE FROM notification_preference";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("All notification preferences cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Helper method to map a ResultSet row to a NotificationPreference object.
     * 
     * @param rs Current ResultSet row.
     * @return NotificationPreference object.
     * @throws SQLException if any column cannot be read.
     */
    private NotificationPreference mapRow(ResultSet rs) throws SQLException {
        NotificationPreference pref = new NotificationPreference();
        pref.setPreferenceId(rs.getString("preference_id"));
        pref.setUserId(rs.getString("user_id"));
        pref.setNotificationType(rs.getString("notification_type"));
        pref.setEnabled(rs.getInt("enabled") == 1);
        return pref;
    }
}
