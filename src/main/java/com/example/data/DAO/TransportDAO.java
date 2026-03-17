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

import com.example.business.entity.Location;
import com.example.business.entity.TransportLoad;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for TransportLoad entity.
 * Handles all database operations related to public transport passenger loads
 * using SQLite (app.db).
 */
public class TransportDAO {

    /**
     * Save a new transport load record or update existing one.
     * 
     * @param transportLoad TransportLoad to save
     * @return Saved TransportLoad
     */
    public TransportLoad save(TransportLoad transportLoad) {
        if (transportLoad == null || transportLoad.getLoadId() == null) {
            throw new IllegalArgumentException("TransportLoad and loadId cannot be null");
        }

        String sql = "INSERT INTO transport_load (load_id, station_id, station_name, latitude, longitude, "
                   + "vehicle_type, load_percentage, load_level, timestamp, estimated_passengers, vehicle_capacity) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                   + "ON CONFLICT(load_id) DO UPDATE SET "
                   + "station_id = excluded.station_id, station_name = excluded.station_name, "
                   + "latitude = excluded.latitude, longitude = excluded.longitude, "
                   + "vehicle_type = excluded.vehicle_type, load_percentage = excluded.load_percentage, "
                   + "load_level = excluded.load_level, timestamp = excluded.timestamp, "
                   + "estimated_passengers = excluded.estimated_passengers, "
                   + "vehicle_capacity = excluded.vehicle_capacity;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, transportLoad.getLoadId());
            ps.setString(2, transportLoad.getStationId());
            ps.setString(3, transportLoad.getStationName());
            if (transportLoad.getLocation() != null) {
                ps.setDouble(4, transportLoad.getLocation().getLatitude());
                ps.setDouble(5, transportLoad.getLocation().getLongitude());
            } else {
                ps.setNull(4, Types.REAL);
                ps.setNull(5, Types.REAL);
            }
            ps.setString(6, transportLoad.getVehicleType() != null ? transportLoad.getVehicleType().toString() : null);
            ps.setDouble(7, transportLoad.getLoadPercentage());
            ps.setString(8, transportLoad.getLoadLevel() != null ? transportLoad.getLoadLevel().toString() : null);
            ps.setString(9, transportLoad.getTimestamp() != null ? transportLoad.getTimestamp().toString() : LocalDateTime.now().toString());
            ps.setInt(10, transportLoad.getEstimatedPassengers());
            ps.setInt(11, transportLoad.getVehicleCapacity());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("TransportLoad saved to app.db → " + transportLoad.getLoadId());
        return transportLoad;
    }

    /**
     * Find a TransportLoad by its ID.
     * 
     * @param loadId Load ID
     * @return TransportLoad if found, null otherwise
     */
    public TransportLoad findById(String loadId) {
        String sql = "SELECT * FROM transport_load WHERE load_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, loadId);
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
     * Retrieve all TransportLoad records.
     * 
     * @return List of all transport loads
     */
    public List<TransportLoad> findAll() {
        List<TransportLoad> list = new ArrayList<>();
        String sql = "SELECT * FROM transport_load";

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
 * Retrieve all MRT transport load records from app.db.
 *
 * @return List of TransportLoad objects with vehicle_type = 'MRT'.
 */
public List<TransportLoad> findAllMRT() {
    List<TransportLoad> list = new ArrayList<>();
    String sql = "SELECT * FROM transport_load WHERE vehicle_type = 'MRT'";

    try (Connection conn = DatabaseConfig.getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            list.add(mapRow(rs)); // mapRow converts ResultSet → TransportLoad
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

/**
 * Retrieve all BUS transport load records from app.db.
 *
 * @return List of TransportLoad objects with vehicle_type = 'BUS'.
 */
public List<TransportLoad> findAllBus() {
    List<TransportLoad> list = new ArrayList<>();
    String sql = "SELECT * FROM transport_load WHERE vehicle_type = 'BUS'";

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
     * Find a transport load record by station ID.
     * 
     * @param stationId Station or stop ID
     * @return TransportLoad if found, null otherwise
     */
    public TransportLoad findByStationId(String stationId) {
        String sql = "SELECT * FROM transport_load WHERE station_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stationId);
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
     * Find all transport loads for a given vehicle type.
     * 
     * @param vehicleType Vehicle type (MRT, BUS, TAXI)
     * @return List of loads with that vehicle type
     */
    public List<TransportLoad> findByVehicleType(TransportLoad.VehicleType vehicleType) {
        List<TransportLoad> list = new ArrayList<>();
        String sql = "SELECT * FROM transport_load WHERE vehicle_type = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleType.toString());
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
     * Retrieve transport loads by load level.
     * 
     * @param loadLevel Load level (LOW, MODERATE, HIGH, FULL)
     * @return List of transport loads with the specified level
     */
    public List<TransportLoad> findByLoadLevel(TransportLoad.LoadLevel loadLevel) {
        List<TransportLoad> list = new ArrayList<>();
        String sql = "SELECT * FROM transport_load WHERE load_level = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loadLevel.toString());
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
     * Retrieve all crowded transport (HIGH or FULL load levels).
     * 
     * @return List of crowded transport records
     */
    public List<TransportLoad> findCrowded() {
        List<TransportLoad> list = new ArrayList<>();
        String sql = "SELECT * FROM transport_load WHERE load_level IN ('HIGH', 'FULL')";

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
     * Retrieve transport with available space (LOW or MODERATE loads).
     * 
     * @return List of transport with available space
     */
    public List<TransportLoad> findAvailableSpace() {
        List<TransportLoad> list = new ArrayList<>();
        String sql = "SELECT * FROM transport_load WHERE load_level IN ('LOW', 'MODERATE')";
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
     * Update the load percentage for a station.
     * 
     * @param stationId Station ID
     * @param newLoadPercentage New load percentage (0.0 to 1.0)
     * @return Updated TransportLoad
     */
    public TransportLoad updateStationLoad(String stationId, double newLoadPercentage) {
        String sql = "UPDATE transport_load SET load_percentage = ?, timestamp = datetime('now') WHERE station_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newLoadPercentage);
            ps.setString(2, stationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return findByStationId(stationId);
    }

    /**
     * Compute the average load for a given vehicle type.
     * 
     * @param vehicleType Vehicle type
     * @return Average load percentage
     */
    public double getAverageLoad(TransportLoad.VehicleType vehicleType) {
        String sql = "SELECT AVG(load_percentage) AS avg_load FROM transport_load WHERE vehicle_type = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleType.toString());
            ResultSet rs = ps.executeQuery();
            return rs.getDouble("avg_load");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Update an existing TransportLoad record entirely.
     * 
     * @param transportLoad TransportLoad object with new values
     * @return Updated TransportLoad
     */
    public TransportLoad update(TransportLoad transportLoad) {
        if (transportLoad == null || transportLoad.getLoadId() == null) {
            throw new IllegalArgumentException("TransportLoad and loadId cannot be null");
        }

        String sql = "UPDATE transport_load SET station_id=?, station_name=?, latitude=?, longitude=?, "
                   + "vehicle_type=?, load_percentage=?, load_level=?, timestamp=?, "
                   + "estimated_passengers=?, vehicle_capacity=? WHERE load_id=?;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, transportLoad.getStationId());
            ps.setString(2, transportLoad.getStationName());
            if (transportLoad.getLocation() != null) {
                ps.setDouble(3, transportLoad.getLocation().getLatitude());
                ps.setDouble(4, transportLoad.getLocation().getLongitude());
            } else {
                ps.setNull(3, Types.REAL);
                ps.setNull(4, Types.REAL);
            }
            ps.setString(5, transportLoad.getVehicleType() != null ? transportLoad.getVehicleType().toString() : null);
            ps.setDouble(6, transportLoad.getLoadPercentage());
            ps.setString(7, transportLoad.getLoadLevel() != null ? transportLoad.getLoadLevel().toString() : null);
            ps.setString(8, transportLoad.getTimestamp() != null ? transportLoad.getTimestamp().toString() : LocalDateTime.now().toString());
            ps.setInt(9, transportLoad.getEstimatedPassengers());
            ps.setInt(10, transportLoad.getVehicleCapacity());
            ps.setString(11, transportLoad.getLoadId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("TransportLoad updated: " + transportLoad.getLoadId());
        return findById(transportLoad.getLoadId());
    }

    /**
     * Delete a transport load record from app.db.
     * 
     * @param loadId Load ID
     * @return true if deleted, false otherwise
     */
    public boolean delete(String loadId) {
        String sql = "DELETE FROM transport_load WHERE load_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loadId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Count total number of transport load records.
     * 
     * @return Number of records
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM transport_load";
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
     * Count number of crowded transport (load level HIGH or FULL).
     * 
     * @return Number of crowded transport records
     */
    public int countCrowded() {
        String sql = "SELECT COUNT(*) AS total FROM transport_load WHERE load_level IN ('HIGH','FULL')";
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
     * Clear all transport load records from app.db.
     */
    public void clear() {
        String sql = "DELETE FROM transport_load";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("All transport load data cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Map a database ResultSet row to a TransportLoad entity.
     * 
     * @param rs ResultSet row
     * @return Mapped TransportLoad
     * @throws SQLException if read fails
     */
    private TransportLoad mapRow(ResultSet rs) throws SQLException {
        TransportLoad load = new TransportLoad();
        load.setLoadId(rs.getString("load_id"));
        load.setStationId(rs.getString("station_id"));
        load.setStationName(rs.getString("station_name"));
        load.setVehicleType(rs.getString("vehicle_type") != null
                ? TransportLoad.VehicleType.valueOf(rs.getString("vehicle_type"))
                : null);
        load.setLoadPercentage(rs.getDouble("load_percentage"));
        load.setLoadLevel(rs.getString("load_level") != null
                ? TransportLoad.LoadLevel.valueOf(rs.getString("load_level"))
                : null);
        load.setEstimatedPassengers(rs.getInt("estimated_passengers"));
        load.setVehicleCapacity(rs.getInt("vehicle_capacity"));
        load.setTimestamp(LocalDateTime.parse(rs.getString("timestamp")));
        double lat = rs.getDouble("latitude");
        double lon = rs.getDouble("longitude");
        if (!rs.wasNull()) {
            load.setLocation(new Location(lat, lon));
        }
        return load;
    }
}
