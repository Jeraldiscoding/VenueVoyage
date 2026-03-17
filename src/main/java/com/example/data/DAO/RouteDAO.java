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
import com.example.business.entity.Route;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for Route entity.
 * Handles all database operations related to travel routes
 * using SQLite (app.db).
 */
public class RouteDAO {

    /**
     * Save a new route or update an existing one in app.db.
     * 
     * @param route Route object to save.
     * @return The saved route.
     */
    public Route save(Route route) {
        if (route == null || route.getRouteId() == null)
            throw new IllegalArgumentException("Route and routeId cannot be null");

        String sql = "INSERT INTO route (route_id, origin_latitude, origin_longitude, " +
                     "destination_latitude, destination_longitude, travel_mode, " +
                     "estimated_time_minutes, distance_km, congestion_level, route_description) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON CONFLICT(route_id) DO UPDATE SET origin_latitude = excluded.origin_latitude, " +
                     "origin_longitude = excluded.origin_longitude, destination_latitude = excluded.destination_latitude, " +
                     "destination_longitude = excluded.destination_longitude, travel_mode = excluded.travel_mode, " +
                     "estimated_time_minutes = excluded.estimated_time_minutes, distance_km = excluded.distance_km, " +
                     "congestion_level = excluded.congestion_level, route_description = excluded.route_description;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, route.getRouteId());
            if (route.getOrigin() != null) {
                ps.setDouble(2, route.getOrigin().getLatitude());
                ps.setDouble(3, route.getOrigin().getLongitude());
            } else {
                ps.setNull(2, Types.REAL);
                ps.setNull(3, Types.REAL);
            }
            if (route.getDestination() != null) {
                ps.setDouble(4, route.getDestination().getLatitude());
                ps.setDouble(5, route.getDestination().getLongitude());
            } else {
                ps.setNull(4, Types.REAL);
                ps.setNull(5, Types.REAL);
            }
            ps.setString(6, route.getTravelMode());
            ps.setDouble(7, route.getEstimatedTimeMinutes());
            ps.setDouble(8, route.getDistanceKm());
            ps.setDouble(9, route.getCongestionLevel());
            ps.setString(10, route.getRouteDescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Route saved to app.db → " + route.getRouteId());
        return route;
    }

    /**
     * Find a route by its ID.
     * 
     * @param routeId Route ID to search for.
     * @return Route if found, null otherwise.
     */
    public Route findById(String routeId) {
        String sql = "SELECT * FROM route WHERE route_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, routeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieve all routes from app.db.
     * 
     * @return List of all routes.
     */
    public List<Route> findAll() {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM route";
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
     * Find all routes by travel mode (e.g., DRIVE, MRT, BUS, WALK).
     * 
     * @param travelMode Travel mode filter.
     * @return List of matching routes.
     */
    public List<Route> findByTravelMode(String travelMode) {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM route WHERE LOWER(travel_mode) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, travelMode);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve routes where travel mode is MRT or BUS.
     * 
     * @return List of public transport routes.
     */
    public List<Route> findPublicTransportRoutes() {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM route WHERE travel_mode IN ('MRT', 'BUS')";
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
     * Retrieve driving routes only.
     * 
     * @return List of driving routes.
     */
    public List<Route> findDrivingRoutes() {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM route WHERE LOWER(travel_mode) = 'drive'";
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
     * Retrieve routes with congestion level greater than 0.7.
     * 
     * @return List of highly congested routes.
     */
    public List<Route> findHighlyCongested() {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM route WHERE congestion_level > 0.7";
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
     * Retrieve routes between two coordinates.
     * 
     * @param origin Origin location.
     * @param destination Destination location.
     * @return List of routes connecting origin and destination.
     */
    public List<Route> findByOriginAndDestination(Location origin, Location destination) {
        List<Route> list = new ArrayList<>();
        if (origin == null || destination == null) return list;

        String sql = "SELECT * FROM route WHERE origin_latitude = ? AND origin_longitude = ? " +
                     "AND destination_latitude = ? AND destination_longitude = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, origin.getLatitude());
            ps.setDouble(2, origin.getLongitude());
            ps.setDouble(3, destination.getLatitude());
            ps.setDouble(4, destination.getLongitude());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve fastest routes by estimated time (ascending order).
     * 
     * @param limit Maximum number of routes to return.
     * @return List of fastest routes.
     */
    public List<Route> findFastestRoutes(int limit) {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM route ORDER BY estimated_time_minutes ASC LIMIT ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Retrieve shortest routes by distance (ascending order).
     * 
     * @param limit Maximum number of routes to return.
     * @return List of shortest routes.
     */
    public List<Route> findShortestRoutes(int limit) {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT * FROM route ORDER BY distance_km ASC LIMIT ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Update an existing route’s details.
     * 
     * @param route Route object with updated data.
     * @return Updated route.
     */
    public Route update(Route route) {
        if (route == null || route.getRouteId() == null)
            throw new IllegalArgumentException("Route and routeId cannot be null");

        String sql = "UPDATE route SET origin_latitude=?, origin_longitude=?, " +
                     "destination_latitude=?, destination_longitude=?, travel_mode=?, " +
                     "estimated_time_minutes=?, distance_km=?, congestion_level=?, " +
                     "route_description=? WHERE route_id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (route.getOrigin() != null) {
                ps.setDouble(1, route.getOrigin().getLatitude());
                ps.setDouble(2, route.getOrigin().getLongitude());
            } else {
                ps.setNull(1, Types.REAL);
                ps.setNull(2, Types.REAL);
            }
            if (route.getDestination() != null) {
                ps.setDouble(3, route.getDestination().getLatitude());
                ps.setDouble(4, route.getDestination().getLongitude());
            } else {
                ps.setNull(3, Types.REAL);
                ps.setNull(4, Types.REAL);
            }
            ps.setString(5, route.getTravelMode());
            ps.setDouble(6, route.getEstimatedTimeMinutes());
            ps.setDouble(7, route.getDistanceKm());
            ps.setDouble(8, route.getCongestionLevel());
            ps.setString(9, route.getRouteDescription());
            ps.setString(10, route.getRouteId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Route updated in app.db → " + route.getRouteId());
        return findById(route.getRouteId());
    }

    /**
     * Delete a route from app.db by its ID.
     * 
     * @param routeId Route ID.
     * @return true if successfully deleted, otherwise false.
     */
    public boolean delete(String routeId) {
        String sql = "DELETE FROM route WHERE route_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, routeId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Count all routes in app.db.
     * 
     * @return Total number of routes.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM route";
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
     * Count routes grouped by travel mode.
     * 
     * @param travelMode Travel mode to count.
     * @return Number of routes for that travel mode.
     */
    public int countByTravelMode(String travelMode) {
        String sql = "SELECT COUNT(*) AS total FROM route WHERE LOWER(travel_mode) = LOWER(?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, travelMode);
            ResultSet rs = ps.executeQuery();
            return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Clear all route data from app.db (for testing purposes).
     */
    public void clear() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM route");
            System.out.println("All routes cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Convert a ResultSet row into a Route entity.
     * 
     * @param rs ResultSet row.
     * @return Route object.
     * @throws SQLException if a database read fails.
     */
    private Route mapRow(ResultSet rs) throws SQLException {
        Route r = new Route();
        r.setRouteId(rs.getString("route_id"));
        r.setTravelMode(rs.getString("travel_mode"));
        r.setEstimatedTimeMinutes(rs.getDouble("estimated_time_minutes"));
        r.setDistanceKm(rs.getDouble("distance_km"));
        r.setCongestionLevel(rs.getDouble("congestion_level"));
        r.setRouteDescription(rs.getString("route_description"));

        double oLat = rs.getDouble("origin_latitude");
        double oLon = rs.getDouble("origin_longitude");
        double dLat = rs.getDouble("destination_latitude");
        double dLon = rs.getDouble("destination_longitude");
        r.setOrigin(new Location(oLat, oLon));
        r.setDestination(new Location(dLat, dLon));

        return r;
    }
}
