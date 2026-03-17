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
import com.example.business.entity.Venue;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for Venue entity.
 * Handles all database operations related to venues using SQLite (app.db).
 */
public class VenueDAO {

    /**
     * Save a new venue or update existing venue in app.db.
     *
     * @param venue Venue object to save.
     * @return The saved Venue.
     */
    public Venue save(Venue venue) {
        if (venue == null || venue.getVenueId() == null) {
            throw new IllegalArgumentException("Venue and venueId cannot be null");
        }

        String sql = "INSERT INTO venue (venue_id, name, address, latitude, longitude, " +
                "parking_capacity, venue_type, facilities) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT(venue_id) DO UPDATE SET " +
                "name = excluded.name, " +
                "address = excluded.address, " +
                "latitude = excluded.latitude, " +
                "longitude = excluded.longitude, " +
                "parking_capacity = excluded.parking_capacity, " +
                "venue_type = excluded.venue_type, " +
                "facilities = excluded.facilities;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, venue.getVenueId());
            ps.setString(2, venue.getName());
            ps.setString(3, venue.getAddress());
            if (venue.getCoordinates() != null) {
                ps.setDouble(4, venue.getCoordinates().getLatitude());
                ps.setDouble(5, venue.getCoordinates().getLongitude());
            } else {
                ps.setNull(4, Types.REAL);
                ps.setNull(5, Types.REAL);
            }
            ps.setInt(6, venue.getParkingCapacity());
            ps.setString(7, venue.getVenueType());
            ps.setString(8, String.join(",", venue.getFacilities()));
            ps.executeUpdate();
            System.out.println("Venue saved to app.db → " + venue.getVenueId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return venue;
    }

    /**
     * Find a venue by ID.
     *
     * @param venueId Venue ID to search for.
     * @return Venue if found, null otherwise.
     */
    public Venue findById(String venueId) {
        String sql = "SELECT * FROM venue WHERE venue_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, venueId);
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
     * Retrieve all venues from the database.
     *
     * @return List of all Venue objects.
     */
    public List<Venue> findAll() {
        List<Venue> list = new ArrayList<>();
        String sql = "SELECT * FROM venue ORDER BY name ASC";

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
     * Find venues with names partially matching the given search term.
     *
     * @param name Search term for venue name.
     * @return List of matching venues.
     */
    public List<Venue> findByName(String name) {
        List<Venue> list = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            return list;
        }

        String sql = "SELECT * FROM venue WHERE LOWER(name) LIKE ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find venues that have parking capacity greater than zero.
     *
     * @return List of venues with parking available.
     */
    public List<Venue> findWithParking() {
        List<Venue> list = new ArrayList<>();
        String sql = "SELECT * FROM venue WHERE parking_capacity > 0";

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
     * Find venues that include a specific facility keyword.
     *
     * @param facility Facility keyword (e.g., "WiFi", "Food Court").
     * @return List of venues containing that facility.
     */
    public List<Venue> findByFacility(String facility) {
        List<Venue> list = new ArrayList<>();
        if (facility == null || facility.trim().isEmpty()) {
            return list;
        }

        String sql = "SELECT * FROM venue WHERE LOWER(facilities) LIKE ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + facility.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Update an existing venue record.
     *
     * @param venue Venue with updated values.
     * @return Updated Venue object.
     */
    public Venue update(Venue venue) {
        if (venue == null || venue.getVenueId() == null) {
            throw new IllegalArgumentException("Venue and venueId cannot be null");
        }

        String sql = "UPDATE venue SET name=?, address=?, latitude=?, longitude=?, " +
                "parking_capacity=?, venue_type=?, facilities=? WHERE venue_id=?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, venue.getName());
            ps.setString(2, venue.getAddress());
            if (venue.getCoordinates() != null) {
                ps.setDouble(3, venue.getCoordinates().getLatitude());
                ps.setDouble(4, venue.getCoordinates().getLongitude());
            } else {
                ps.setNull(3, Types.REAL);
                ps.setNull(4, Types.REAL);
            }
            ps.setInt(5, venue.getParkingCapacity());
            ps.setString(6, venue.getVenueType());
            ps.setString(7, String.join(",", venue.getFacilities()));
            ps.setString(8, venue.getVenueId());
            ps.executeUpdate();
            System.out.println("Venue updated in app.db → " + venue.getVenueId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return findById(venue.getVenueId());
    }

    /**
     * Delete a venue record by ID.
     *
     * @param venueId Venue ID to delete.
     * @return true if deletion was successful, false otherwise.
     */
    public boolean delete(String venueId) {
        String sql = "DELETE FROM venue WHERE venue_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, venueId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Venue deleted: " + venueId);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get count of all venue records.
     *
     * @return Number of venues in the database.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM venue";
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
     * Clear all venues from the database (for testing/reset purposes).
     */
    public void clear() {
        String sql = "DELETE FROM venue";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("All venues cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------------
    // HELPER
    // ------------------------------------------------------------------------

    /**
     * Map a database record to a Venue entity.
     *
     * @param rs Current ResultSet row.
     * @return Mapped Venue object.
     * @throws SQLException if data extraction fails.
     */
    private Venue mapRow(ResultSet rs) throws SQLException {
        Venue v = new Venue();
        v.setVenueId(rs.getString("venue_id"));
        v.setName(rs.getString("name"));
        v.setAddress(rs.getString("address"));
        double lat = rs.getDouble("latitude");
        double lon = rs.getDouble("longitude");
        if (!rs.wasNull()) {
            v.setCoordinates(new Location(lat, lon));
        }
        v.setParkingCapacity(rs.getInt("parking_capacity"));
        v.setVenueType(rs.getString("venue_type"));

        String facilities = rs.getString("facilities");
        if (facilities != null && !facilities.isEmpty()) {
            String[] split = facilities.split(",");
            List<String> list = new ArrayList<>();
            for (String s : split) list.add(s.trim());
            v.setFacilities(list);
        }
        return v;
    }
}
