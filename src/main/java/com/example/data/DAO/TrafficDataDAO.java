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
import com.example.business.entity.TrafficData;
import com.example.data.config.DatabaseConfig;

/**
 * Data Access Object for TrafficData entity.
 * Handles database operations related to real-time traffic conditions
 * using SQLite (app.db).
 */
public class TrafficDataDAO {

    /**
     * Save a new TrafficData record or update existing.
     * 
     * @param trafficData TrafficData to save.
     * @return Saved TrafficData object.
     */
    public TrafficData save(TrafficData trafficData) {
        if (trafficData == null || trafficData.getDataId() == null) {
            throw new IllegalArgumentException("TrafficData and dataId cannot be null");
        }

        String sql = "INSERT INTO traffic_data " +
                "(data_id, road_segment, congestion_level, average_speed_kmh, " +
                "expected_travel_time_min, latitude, longitude, timestamp, additional_info) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT(data_id) DO UPDATE SET " +
                "road_segment = excluded.road_segment, " +
                "congestion_level = excluded.congestion_level, " +
                "average_speed_kmh = excluded.average_speed_kmh, " +
                "expected_travel_time_min = excluded.expected_travel_time_min, " +
                "latitude = excluded.latitude, " +
                "longitude = excluded.longitude, " +
                "timestamp = excluded.timestamp, " +
                "additional_info = excluded.additional_info;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, trafficData.getDataId());
            ps.setString(2, trafficData.getRoadSegment());
            ps.setString(3, trafficData.getCongestionLevel() != null ?
                    trafficData.getCongestionLevel().toString() : null);
            ps.setDouble(4, trafficData.getAverageSpeedKmh());
            ps.setDouble(5, trafficData.getExpectedTravelTimeMinutes());

            if (trafficData.getLocation() != null) {
                ps.setDouble(6, trafficData.getLocation().getLatitude());
                ps.setDouble(7, trafficData.getLocation().getLongitude());
            } else {
                ps.setNull(6, Types.REAL);
                ps.setNull(7, Types.REAL);
            }

            ps.setString(8, trafficData.getTimestamp() != null ?
                    trafficData.getTimestamp().toString() : LocalDateTime.now().toString());
            ps.setString(9, trafficData.getAdditionalInfo());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("TrafficData saved to app.db → " + trafficData.getDataId());
        return trafficData;
    }

    /**
     * Find a traffic data record by ID.
     * 
     * @param dataId ID of the traffic data record.
     * @return TrafficData if found, otherwise null.
     */
    public TrafficData findById(String dataId) {
        String sql = "SELECT * FROM traffic_data WHERE data_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dataId);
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
 * Find traffic data entries near a given location (within specified radius).
 *
 * @param location Center location to search from.
 * @param radiusKm Search radius in kilometers.
 * @return List of TrafficData objects within the specified radius.
 */
public List<TrafficData> findNearLocation(Location location, double radiusKm) {
    List<TrafficData> list = new ArrayList<>();
    if (location == null)
        return list;

    String sql = "SELECT * FROM traffic_data";
    try (Connection conn = DatabaseConfig.getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            TrafficData td = mapRow(rs);
            if (td.getLocation() != null &&
                td.getLocation().distanceTo(location) <= radiusKm) {
                list.add(td);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }

    // Sort results by distance from given location
    list.sort((a, b) -> Double.compare(
        a.getLocation().distanceTo(location),
        b.getLocation().distanceTo(location)
    ));
    return list;
}


    /**
     * Retrieve all traffic data records.
     * 
     * @return List of all TrafficData entries.
     */
    public List<TrafficData> findAll() {
        List<TrafficData> list = new ArrayList<>();
        String sql = "SELECT * FROM traffic_data ORDER BY datetime(timestamp) DESC";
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
     * Find recent traffic data (within last 5 minutes).
     * 
     * @return List of recent TrafficData records.
     */
    public List<TrafficData> findRecent() {
        List<TrafficData> list = new ArrayList<>();
        String sql = "SELECT * FROM traffic_data WHERE datetime(timestamp) > datetime('now', '-5 minutes')";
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
     * Find traffic data by congestion level.
     * 
     * @param level Congestion level (CLEAR, LIGHT, MODERATE, HEAVY, SEVERE).
     * @return List of matching TrafficData.
     */
    public List<TrafficData> findByCongestionLevel(String level) {
        List<TrafficData> list = new ArrayList<>();
        String sql = "SELECT * FROM traffic_data WHERE congestion_level = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, level);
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
     * Find traffic data matching a given road segment.
     * 
     * @param roadSegment Road segment name.
     * @return List of matching TrafficData.
     */
    public List<TrafficData> findByRoadSegment(String roadSegment) {
        List<TrafficData> list = new ArrayList<>();
        String sql = "SELECT * FROM traffic_data WHERE road_segment = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roadSegment);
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
     * Get average speed for a given road segment.
     * 
     * @param roadSegment Road segment name.
     * @return Average speed (0.0 if none found).
     */
    public double getAverageSpeedForSegment(String roadSegment) {
        String sql = "SELECT AVG(average_speed_kmh) AS avg_speed FROM traffic_data WHERE road_segment = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roadSegment);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble("avg_speed");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Delete traffic data older than given minutes.
     * 
     * @param minutesOld Number of minutes threshold.
     * @return Number of deleted records.
     */
    public int deleteOldData(int minutesOld) {
        String sql = "DELETE FROM traffic_data WHERE datetime(timestamp) < datetime('now', ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "-" + minutesOld + " minutes");
            int rows = ps.executeUpdate();
            System.out.println("Deleted " + rows + " outdated traffic_data records");
            return rows;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Update traffic data values.
     * 
     * @param trafficData Updated TrafficData object.
     * @return Updated TrafficData.
     */
    public TrafficData update(TrafficData trafficData) {
        if (trafficData == null || trafficData.getDataId() == null)
            throw new IllegalArgumentException("TrafficData and dataId cannot be null");

        String sql = "UPDATE traffic_data " +
                "SET road_segment=?, congestion_level=?, average_speed_kmh=?, expected_travel_time_min=?, " +
                "latitude=?, longitude=?, timestamp=?, additional_info=? " +
                "WHERE data_id=?;";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, trafficData.getRoadSegment());
            ps.setString(2, trafficData.getCongestionLevel() != null ?
                    trafficData.getCongestionLevel().toString() : null);
            ps.setDouble(3, trafficData.getAverageSpeedKmh());
            ps.setDouble(4, trafficData.getExpectedTravelTimeMinutes());
            if (trafficData.getLocation() != null) {
                ps.setDouble(5, trafficData.getLocation().getLatitude());
                ps.setDouble(6, trafficData.getLocation().getLongitude());
            } else {
                ps.setNull(5, Types.REAL);
                ps.setNull(6, Types.REAL);
            }
            ps.setString(7, trafficData.getTimestamp() != null ?
                    trafficData.getTimestamp().toString() : LocalDateTime.now().toString());
            ps.setString(8, trafficData.getAdditionalInfo());
            ps.setString(9, trafficData.getDataId());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("TrafficData updated in app.db → " + trafficData.getDataId());
        return findById(trafficData.getDataId());
    }

    /**
     * Delete a traffic data record by its ID.
     * 
     * @param dataId Traffic data ID.
     * @return true if deleted, false otherwise.
     */
    public boolean delete(String dataId) {
        String sql = "DELETE FROM traffic_data WHERE data_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dataId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Count total number of traffic data rows.
     * 
     * @return Total record count.
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM traffic_data";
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
     * Count number of records updated within the last five minutes.
     * 
     * @return Record count.
     */
    public int countRecent() {
        String sql = "SELECT COUNT(*) AS total FROM traffic_data WHERE datetime(timestamp) > datetime('now', '-5 minutes')";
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
     * Clear all traffic data from the database.
     */
    public void clear() {
        String sql = "DELETE FROM traffic_data";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("All traffic data cleared from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Map a ResultSet row to a TrafficData object.
     * 
     * @param rs ResultSet representing current row.
     * @return Populated TrafficData object.
     * @throws SQLException when column reading fails.
     */
    private TrafficData mapRow(ResultSet rs) throws SQLException {
        TrafficData td = new TrafficData();
        td.setDataId(rs.getString("data_id"));
        td.setRoadSegment(rs.getString("road_segment"));
        String level = rs.getString("congestion_level");
        if (level != null) {
            td.setCongestionLevel(TrafficData.CongestionLevel.valueOf(level));
        }
        td.setAverageSpeedKmh(rs.getDouble("average_speed_kmh"));
        td.setExpectedTravelTimeMinutes(rs.getDouble("expected_travel_time_min"));

        double lat = rs.getDouble("latitude");
        double lon = rs.getDouble("longitude");
        if (!rs.wasNull()) {
            td.setLocation(new Location(lat, lon));
        }

        String ts = rs.getString("timestamp");
        if (ts != null) {
            td.setTimestamp(LocalDateTime.parse(ts));
        }

        td.setAdditionalInfo(rs.getString("additional_info"));
        return td;
    }
}
