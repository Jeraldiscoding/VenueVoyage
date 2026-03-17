package com.example.data.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.business.entity.Event;
import com.example.business.entity.Location;
import com.example.business.entity.Venue;
import com.example.data.config.DatabaseConfig;

/**
 * Provides CRUD and query methods backed by the SQLite database (app.db).
 */

public class EventDAO {

    // ------------------------------------------------------------------------
    // CREATE / UPSERT
    // ------------------------------------------------------------------------

    /**
     * Save a new event to the database or update an existing one.
     *
     * @param event Event to be saved or updated.
     * @return The saved or updated Event.
     */
/**
 * Save a new event to the database or update an existing one.
 * FIXED: Handles SerpApi events that don't have proper venue IDs
 */
public Event save(Event event) {
    if (event == null || event.getEventId() == null)
        throw new IllegalArgumentException("Event and eventId cannot be null");

    String sql = "INSERT INTO event (event_id, name, venue_id, venue_name, latitude, longitude, "
               + "date_time, end_date_time, capacity, expected_crowd_level, "
               + "event_type, description) "
               + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
               + "ON CONFLICT(event_id) DO UPDATE SET "
               + "name = excluded.name, "
               + "venue_id = excluded.venue_id, "
               + "venue_name = excluded.venue_name, "
               + "latitude = excluded.latitude, "
               + "longitude = excluded.longitude, "
               + "date_time = excluded.date_time, "
               + "end_date_time = excluded.end_date_time, "
               + "capacity = excluded.capacity, "
               + "expected_crowd_level = excluded.expected_crowd_level, "
               + "event_type = excluded.event_type, "
               + "description = excluded.description;";

    try (Connection conn = DatabaseConfig.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, event.getEventId());
        ps.setString(2, event.getName());
        
        String venueId = null;
        if (event.getVenue() != null) {
            venueId = event.getVenue().getVenueId();
            // If no venue ID (SerpApi case), generate one or use event ID
            if (venueId == null && event.getEventId().startsWith("serpapi-")) {
                venueId = "serpapi-venue-" + event.getEventId().hashCode();
            }
        }
        ps.setString(3, venueId);
        
        ps.setString(4, event.getVenue() != null ? event.getVenue().getName() : null);
        

        if (event.getVenue() != null && event.getVenue().getCoordinates() != null) {
            ps.setDouble(5, event.getVenue().getCoordinates().getLatitude());
            ps.setDouble(6, event.getVenue().getCoordinates().getLongitude());
        } else {
            ps.setNull(5, Types.REAL);
            ps.setNull(6, Types.REAL);
        }
        

        ps.setString(7, event.getDateTime() != null ? event.getDateTime().toString() : null);
        ps.setString(8, event.getEndDateTime() != null ? event.getEndDateTime().toString() : null);
        

        ps.setInt(9, event.getCapacity());
        ps.setDouble(10, event.getExpectedCrowdLevel());
        
        ps.setString(11, event.getEventType());
        ps.setString(12, event.getDescription());
        
        ps.executeUpdate();
    } catch (SQLException e) {
        System.err.println("Failed to save event: " + event.getEventId());
        e.printStackTrace();
        throw new RuntimeException("Database error saving event", e);
    }

    System.out.println("Event saved to app.db → " + event.getEventId());
    return event;
}

    // ------------------------------------------------------------------------
    // READ: BY ID, ALL
    // ------------------------------------------------------------------------

    /**
     * Find a specific event by its ID.
     *
     * @param eventId ID of the event to find.
     * @return Event object if found, otherwise null.
     */
    public Event findById(String eventId) {
        String sql = "SELECT * FROM event WHERE event_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, eventId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieve all events stored in the database.
     *
     * @return List of all Event objects.
     */
/**
 * Retrieve all events stored in the database.
 *
 * @return List of all Event objects.
 */
public List<Event> findAll() {
    List<Event> list = new ArrayList<>();
    String sql = "SELECT * FROM event ORDER BY date_time ASC";

    try (Connection conn = DatabaseConfig.getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        System.out.println("=== DATABASE DEBUG: findAll() ===");
        int count = 0;
        while (rs.next()) {
            count++;
            Event event = mapRow(rs);
            list.add(event);
            System.out.println("Event " + count + ": " + event.getEventId() + " - " + event.getName());
        }
        System.out.println("Total events found: " + count);
        System.out.println("=== END DATABASE DEBUG ===");
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

    // ------------------------------------------------------------------------
    // FILTERED QUERIES
    // ------------------------------------------------------------------------

    /**
     * Find events whose names partially match the specified term.
     *
     * @param name Partial or full event name to search for.
     * @return List of matching events (case‑insensitive).
     */
    public List<Event> findByName(String name) {
        List<Event> list = new ArrayList<>();
        if (name == null || name.isBlank()) return list;

        String sql = "SELECT * FROM event WHERE LOWER(name) LIKE ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

        /**
     * Find events that occur within a certain radius (in kilometers)
     * of a given location.
     *
     * This performs a simple two‑step process:
     * 1. Retrieve all events with valid latitude/longitude.
     * 2. Compute distance using the Java Haversine method from Location.
     *
     * @param location  Center location for search (latitude/longitude).
     * @param radiusKm  Radius in kilometers (e.g., 10.0 for 10 km).
     * @return List of events whose venue coordinates are within radiusKm of the location.
     */
    public List<Event> findNearLocation(Location location, double radiusKm) {
        List<Event> results = new ArrayList<>();
        if (location == null) return results;

        String sql = "SELECT * FROM event WHERE latitude IS NOT NULL AND longitude IS NOT NULL";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Event e = mapRow(rs);
                // only consider events that have valid venue coordinates
                if (e.getVenue() != null && e.getVenue().getCoordinates() != null) {
                    double distance = e.getVenue().getCoordinates().distanceTo(location);
                    if (distance <= radiusKm) {
                        results.add(e);
                    }
                }
            }

            // sort by nearest first
            results.sort((a, b) -> Double.compare(
                    a.getVenue().getCoordinates().distanceTo(location),
                    b.getVenue().getCoordinates().distanceTo(location)
            ));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return results;
    }


    /**
     * Find events of a specified type (e.g., “Concert”, “Sports”).
     *
     * @param eventType Type of event to search for.
     * @return List of matching Event objects.
     */
    public List<Event> findByType(String eventType) {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM event WHERE LOWER(event_type) = LOWER(?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, eventType);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find all events hosted at a particular venue.
     *
     * @param venueId ID of the venue.
     * @return List of events occurring at that venue.
     */
    public List<Event> findByVenue(String venueId) {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM event WHERE venue_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, venueId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find events scheduled for future dates (upcoming).
     *
     * @return List of upcoming events.
     */
    public List<Event> findUpcoming() {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM event WHERE datetime(date_time) > datetime('now')";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find events currently ongoing (started but not finished).
     *
     * @return List of ongoing events.
     */
    public List<Event> findOngoing() {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM event\n"
                   + "WHERE datetime(date_time) <= datetime('now')\n"
                   + "  AND (end_date_time IS NULL OR datetime(end_date_time) >= datetime('now'));";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find events that occur between two given dates.
     *
     * @param start Start date/time.
     * @param end   End date/time.
     * @return List of events within that period.
     */
    public List<Event> findByDateRange(LocalDateTime start, LocalDateTime end) {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM event WHERE datetime(date_time) BETWEEN ? AND ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, start.toString());
            ps.setString(2, end.toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Find events with expected crowd level greater than 0.7.
     *
     * @return List of high‑crowd events.
     */
    public List<Event> findHighCrowdEvents() {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM event WHERE expected_crowd_level > 0.7";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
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
     * Update the details of an existing event.
     *
     * @param event Event object containing updated details.
     * @return The updated Event from the database.
     */
    public Event update(Event event) {
        if (event == null || event.getEventId() == null)
            throw new IllegalArgumentException("Event and eventId cannot be null");

        String sql = "UPDATE event "
                   + "SET name=?, venue_id=?, venue_name=?, latitude=?, longitude=?, "
                   + "date_time=?, end_date_time=?, capacity=?, expected_crowd_level=?, "
                   + "event_type=?, description=? "
                   + "WHERE event_id=?;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, event.getName());
            ps.setString(2, event.getVenue() != null ? event.getVenue().getVenueId() : null);
            ps.setString(3, event.getVenue() != null ? event.getVenue().getName() : null);
            if (event.getVenue() != null && event.getVenue().getCoordinates() != null) {
                ps.setDouble(4, event.getVenue().getCoordinates().getLatitude());
                ps.setDouble(5, event.getVenue().getCoordinates().getLongitude());
            } else {
                ps.setNull(4, Types.REAL);
                ps.setNull(5, Types.REAL);
            }
            ps.setString(6, event.getDateTime() != null ? event.getDateTime().toString() : null);
            ps.setString(7, event.getEndDateTime() != null ? event.getEndDateTime().toString() : null);
            ps.setInt(8, event.getCapacity());
            ps.setDouble(9, event.getExpectedCrowdLevel());
            ps.setString(10, event.getEventType());
            ps.setString(11, event.getDescription());
            ps.setString(12, event.getEventId());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("Event updated: " + event.getEventId());
        return findById(event.getEventId());
    }

    // ------------------------------------------------------------------------
    // DELETE
    // ------------------------------------------------------------------------

    /**
     * Delete an event from the database by its ID.
     *
     * @param eventId Unique identifier of the event.
     * @return true if successfully deleted, false otherwise.
     */
    public boolean delete(String eventId) {
        String sql = "DELETE FROM event WHERE event_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, eventId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ------------------------------------------------------------------------
    // COUNT / STATISTICS
    // ------------------------------------------------------------------------

    /**
     * Count total number of events in the database.
     *
     * @return Total event count.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM event";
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
     * Count number of upcoming (future) events.
     *
     * @return Number of upcoming events.
     */
    public int countUpcoming() {
        String sql = "SELECT COUNT(*) AS total FROM event WHERE datetime(date_time) > datetime('now')";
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
    // CLEAR / RESET
    // ------------------------------------------------------------------------

    /**
     * Remove all event records from the database (for testing purposes).
     */
    public void clear() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate("DELETE FROM event");
            System.out.println("All events cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------------
    // HELPER
    // ------------------------------------------------------------------------

    /**
     * Convert a single SQL ResultSet row into an Event object.
     *
     * @param rs Current ResultSet row.
     * @return Mapped Event entity.
     * @throws SQLException if a database column could not be read.
     */
/**
 * Convert a single SQL ResultSet row into an Event object.
 * FIXED: Handles null coordinates properly
 */
private Event mapRow(ResultSet rs) throws SQLException {
    Event e = new Event();
    e.setEventId(rs.getString("event_id"));
    e.setName(rs.getString("name"));
    e.setCapacity(rs.getInt("capacity"));
    e.setExpectedCrowdLevel(rs.getDouble("expected_crowd_level"));
    e.setEventType(rs.getString("event_type"));
    e.setDescription(rs.getString("description"));

    // Dates
    String dt = rs.getString("date_time");
    String ed = rs.getString("end_date_time");
    if (dt != null) e.setDateTime(LocalDateTime.parse(dt));
    if (ed != null) e.setEndDateTime(LocalDateTime.parse(ed));

    String venueId = rs.getString("venue_id");
    String venueName = rs.getString("venue_name");
    
    // Check if coordinates exist in database
    Double lat = null;
    Double lon = null;
    try {
        lat = rs.getDouble("latitude");
        lon = rs.getDouble("longitude");
        if (rs.wasNull()) {
            lat = null;
            lon = null;
        }
    } catch (SQLException ex) {
        // Coordinates are null or invalid
        lat = null;
        lon = null;
    }

    if (venueId != null || venueName != null) {
        Venue venue = new Venue();
        venue.setVenueId(venueId);
        venue.setName(venueName);
        
        // Only set coordinates if they exist
        if (lat != null && lon != null) {
            venue.setCoordinates(new Location(lat, lon));
        }
        
        e.setVenue(venue);
    }

    return e;
}
}
