package com.example.data.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.example.business.entity.Location;
import com.example.business.entity.User;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for User entity.
 * Handles all database operations related to users using SQLite (app.db).
 */
public class UserDAO {

    /**
     * Save a new user or update an existing user in the database.
     *
     * @param user User to save.
     * @return Saved User object.
     */
    public User save(User user) {
        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("User and userId cannot be null");
        }

        String sql = "INSERT INTO user (user_id, username, email, password_hash, "
                   + "latitude, longitude) "
                   + "VALUES (?, ?, ?, ?, ?, ?) "
                   + "ON CONFLICT(user_id) DO UPDATE SET "
                   + "username = excluded.username, "
                   + "email = excluded.email, "
                   + "password_hash = excluded.password_hash, "
                   + "latitude = excluded.latitude, "
                   + "longitude = excluded.longitude;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUserId());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPasswordHash());

            if (user.getCurrentLocation() != null) {
                ps.setDouble(5, user.getCurrentLocation().getLatitude());
                ps.setDouble(6, user.getCurrentLocation().getLongitude());
            } else {
                ps.setNull(5, Types.REAL);
                ps.setNull(6, Types.REAL);
            }
            ps.executeUpdate();
            System.out.println("User saved to app.db → " + user.getUserId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return user;
    }

    /**
     * Find a user by their ID.
     *
     * @param userId User ID to search.
     * @return User if found, null otherwise.
     */
    public User findById(String userId) {
        String sql = "SELECT * FROM user WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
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
     * Find a user by their username.
     *
     * @param username Username to search.
     * @return User if found, null otherwise.
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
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
     * Find a user by their email.
     *
     * @param email Email address.
     * @return User if found, null otherwise.
     */
    public User findByEmail(String email) {
        String sql = "SELECT * FROM user WHERE email = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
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
     * Authenticate a user by username and plaintext password.
     * (In production, passwords should be hashed and verified securely.)
     *
     * @param username Username.
     * @param password Plaintext password (hashed in production).
     * @return User if authentication succeeds, null otherwise.
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM user WHERE username = ? AND password_hash = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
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
     * Retrieve all users.
     *
     * @return List of all users.
     */
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM user ORDER BY username ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Update all fields for an existing user.
     *
     * @param user User with updated details.
     * @return Updated User object.
     */
    public User update(User user) {
        if (user == null || user.getUserId() == null) {
            throw new IllegalArgumentException("User and userId cannot be null");
        }

        String sql = "UPDATE user SET username=?, email=?, password_hash=?, "
                   + "latitude=?, longitude=? WHERE user_id=?;";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());

            if (user.getCurrentLocation() != null) {
                ps.setDouble(4, user.getCurrentLocation().getLatitude());
                ps.setDouble(5, user.getCurrentLocation().getLongitude());
            } else {
                ps.setNull(4, Types.REAL);
                ps.setNull(5, Types.REAL);
            }
            ps.setString(6, user.getUserId());
            ps.executeUpdate();
            System.out.println("User updated in app.db → " + user.getUserId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return findById(user.getUserId());
    }

    /**
     * Delete a user by ID.
     *
     * @param userId User ID to delete.
     * @return true if deleted, false if user not found.
     */
    public boolean delete(String userId) {
        String sql = "DELETE FROM user WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("User deleted: " + userId);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Check if a username already exists.
     *
     * @param username Username.
     * @return true if username exists, false otherwise.
     */
    public boolean usernameExists(String username) {
        return findByUsername(username) != null;
    }

    /**
     * Check if an email already exists.
     *
     * @param email Email.
     * @return true if email exists, false otherwise.
     */
    public boolean emailExists(String email) {
        return findByEmail(email) != null;
    }

    /**
     * Update a user's geographic location.
     *
     * @param userId User ID.
     * @param location New Location.
     * @return Updated User object if found, else null.
     */
    public User updateLocation(String userId, Location location) {
        if (location == null) return null;
        String sql = "UPDATE user SET latitude=?, longitude=? WHERE user_id=?;";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, location.getLatitude());
            ps.setDouble(2, location.getLongitude());
            ps.setString(3, userId);
            ps.executeUpdate();
            System.out.println("Location updated for user: " + userId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return findById(userId);
    }

    /**
     * Count all users in the database.
     *
     * @return Total user count.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM user";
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
     * Remove all users (for testing purposes).
     */
    public void clear() {
        String sql = "DELETE FROM user";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate(sql);
            System.out.println("All users cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Map a single ResultSet row to a User object.
     *
     * @param rs ResultSet containing a user record.
     * @return User populated from database row.
     * @throws SQLException Thrown if column retrieval fails.
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getString("user_id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));

        double lat = rs.getDouble("latitude");
        double lon = rs.getDouble("longitude");
        if (!rs.wasNull()) {
            u.setCurrentLocation(new Location(lat, lon));
        }
        return u;
    }
}
