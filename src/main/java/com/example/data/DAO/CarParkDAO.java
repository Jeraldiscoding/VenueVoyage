package com.example.data.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.business.entity.CarPark;
import com.example.business.entity.Location;
import com.example.data.config.DatabaseConfig;





/**
 * Data Access Object for CarPark entity.
 * Handles all database operations related to car parks.
 * Currently uses in-memory storage (HashMap) - can be replaced with actual
 * database connection.
 */
public class CarParkDAO {


    /**
     * Save a new carpark or update existing carpark
     * 
     * @param carpark CarPark to save
     * @return Saved carpark
     */
public CarPark save(CarPark carpark) {
    if (carpark == null || carpark.getCarparkId() == null)
        throw new IllegalArgumentException("CarPark and carparkId cannot be null");

    String sql = "INSERT INTO carpark (carpark_id, carpark_name, latitude, longitude, " +
                 "total_lots, available_lots, carpark_type, hourly_rate, last_updated) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, datetime('now')) " +
                 "ON CONFLICT(carpark_id) DO UPDATE SET " +
                 "carpark_name = excluded.carpark_name, " +
                 "latitude = excluded.latitude, " +
                 "longitude = excluded.longitude, " +
                 "total_lots = excluded.total_lots, " +
                 "available_lots = excluded.available_lots, " +
                 "carpark_type = excluded.carpark_type, " +
                 "hourly_rate = excluded.hourly_rate, " +
                 "last_updated = datetime('now');";

    try (Connection conn = DatabaseConfig.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, carpark.getCarparkId());
        ps.setString(2, carpark.getCarparkName());
        ps.setDouble(3, carpark.getLocation().getLatitude());
        ps.setDouble(4, carpark.getLocation().getLongitude());
        ps.setInt(5, carpark.getTotalLots());
        ps.setInt(6, carpark.getAvailableLots());
        ps.setString(7, carpark.getCarparkType());
        ps.setDouble(8, carpark.getHourlyRate());
        ps.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
    }

    System.out.println("CarPark saved to app.db → " + carpark.getCarparkId());
    return carpark;
}


    /**
     * Find a carpark by ID
     * 
     * @param carparkId Carpark ID to search for
     * @return CarPark if found, null otherwise
     */
    public CarPark findById(String carparkId) {
        String sql = "SELECT * FROM carpark WHERE carpark_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, carparkId);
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
     * Find all carparks
     * 
     * @return List of all carparks
     */
        public List<CarPark> findAll() {
            List<CarPark> list = new ArrayList<>();
            String sql = "SELECT * FROM carpark ORDER BY carpark_name";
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
     * Find carparks by name (partial match, case-insensitive)
     * 
     * @param name Carpark name to search for
     * @return List of matching carparks
     */
    public List<CarPark> findByName(String name) {
        List<CarPark> list = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) return list;

        String sql = "SELECT * FROM carpark WHERE LOWER(carpark_name) LIKE ?";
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
     * Find carparks near a location (within specified radius)
     * 
     * @param location Center location
     * @param radiusKm Radius in kilometers
     * @return List of carparks within radius
     */
    public List<CarPark> findNearLocation(Location location, double radiusKm) {
        List<CarPark> results = new ArrayList<>();
        if (location == null) return results;

        String sql = "SELECT * FROM carpark";
        try (Connection conn = DatabaseConfig.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                CarPark cp = mapRow(rs);
                if (cp.getLocation() != null &&
                    cp.distanceFrom(location) <= radiusKm) {
                    results.add(cp);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // sort by nearest
        results.sort((a,b) -> Double.compare(
            a.distanceFrom(location),
            b.distanceFrom(location)
        ));
        return results;
    }


    /**
     * Find carparks near coordinates (within specified radius)
     * This method is called by TravelService
     * 
     * @param latitude  Latitude coordinate
     * @param longitude Longitude coordinate
     * @param radiusKm  Radius in kilometers
     * @return List of carparks within radius
     */
    public List<CarPark> findNearby(double latitude, double longitude, double radiusKm) {
        Location searchLocation = new Location(latitude, longitude);
        return findNearLocation(searchLocation, radiusKm);
    }

    /**
     * Find carparks with available parking
     * 
     * @return List of carparks with available spaces
     */
    public List<CarPark> findWithAvailableParking() {
        List<CarPark> list = new ArrayList<>();
        String sql = "SELECT * FROM carpark WHERE available_lots > 0 ORDER BY available_lots DESC";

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
     * Find nearly full carparks (> 90% occupied)
     * 
     * @return List of nearly full carparks
     */
    public List<CarPark> findNearlyFull() {
        List<CarPark> list = new ArrayList<>();
        String sql = "SELECT * FROM carpark\n" +
                     "WHERE total_lots > 0\n" +
                     "AND ((total_lots - available_lots) * 1.0 / total_lots) > 0.9\n" +
                     "ORDER BY available_lots ASC;";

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
     * Find carparks by type
     * 
     * @param carparkType Carpark type (e.g., "SURFACE", "MULTISTOREY", "BASEMENT")
     * @return List of carparks of the specified type
     */
    public List<CarPark> findByType(String carparkType) {
        List<CarPark> list = new ArrayList<>();
        String sql = "SELECT * FROM carpark WHERE carpark_type = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, carparkType);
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
     * Find carparks with at least minimum available lots
     * 
     * @param minAvailableLots Minimum number of available lots
     * @return List of carparks meeting the criteria
     */
    public List<CarPark> findWithMinimumLots(int minAvailableLots) {
        List<CarPark> list = new ArrayList<>();
    String sql = "SELECT * FROM carpark WHERE available_lots >= ? ORDER BY available_lots DESC";

        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, minAvailableLots);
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
     * Update carpark availability
     * 
     * @param carparkId        Carpark ID
     * @param newAvailableLots New number of available lots
     * @return Updated carpark
     */
    public CarPark updateAvailability(String carparkId, int newAvailableLots) {
        String sql = "UPDATE carpark SET available_lots = ?, last_updated = datetime('now') WHERE carpark_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newAvailableLots);
            ps.setString(2, carparkId);
            ps.executeUpdate();
            System.out.println("Availability updated for → " + carparkId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return findById(carparkId);
    }


    /**
     * Get average occupancy percentage across all carparks
     * 
     * @return Average occupancy percentage (0-100)
     */
    public double getAverageOccupancy() {
        String sql = "SELECT AVG((total_lots - available_lots) * 100.0 / total_lots) AS avg_occupancy FROM carpark WHERE total_lots > 0";
        try (Connection conn = DatabaseConfig.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {
            return rs.getDouble("avg_occupancy");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }


    /**
     * Get total available lots across all carparks
     * 
     * @return Total number of available lots
     */
    public int getTotalAvailableLots() {
        String sql = "SELECT SUM(available_lots) AS total FROM carpark";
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
     * Update an existing carpark
     * 
     * @param carpark CarPark with updated information
     * @return Updated carpark
     */
public CarPark update(CarPark carpark) {
    if (carpark == null || carpark.getCarparkId() == null)
        throw new IllegalArgumentException("CarPark and carparkId cannot be null");

    String sql = "UPDATE carpark\n" +
                 "SET carpark_name = ?,\n" +
                 "    latitude = ?,\n" +
                 "    longitude = ?,\n" +
                 "    total_lots = ?,\n" +
                 "    available_lots = ?,\n" +
                 "    carpark_type = ?,\n" +
                 "    hourly_rate = ?,\n" +
                 "    last_updated = datetime('now')\n" +
                 "WHERE carpark_id = ?;";

    try (Connection conn = DatabaseConfig.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, carpark.getCarparkName());
        ps.setDouble(2, carpark.getLocation().getLatitude());
        ps.setDouble(3, carpark.getLocation().getLongitude());
        ps.setInt(4, carpark.getTotalLots());
        ps.setInt(5, carpark.getAvailableLots());
        ps.setString(6, carpark.getCarparkType());
        ps.setDouble(7, carpark.getHourlyRate());
        ps.setString(8, carpark.getCarparkId());
        ps.executeUpdate();

        System.out.println("CarPark updated in app.db → " + carpark.getCarparkId());
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return findById(carpark.getCarparkId());
}


    /**
     * Delete a carpark
     * 
     * @param carparkId Carpark ID to delete
     * @return true if deleted, false if not found
     */
    public boolean delete(String carparkId) {
        String sql = "DELETE FROM carpark WHERE carpark_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, carparkId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    /**
     * Get count of all carparks
     * 
     * @return Number of carparks
     */
    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM carpark";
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
     * Get count of carparks with available parking
     * 
     * @return Number of carparks with available spaces
     */
    public int countAvailable() {
        String sql = "SELECT COUNT(*) AS total FROM carpark WHERE available_lots > 0";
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
     * Clear all carparks (for testing purposes)
     */
    public void clear() {
        String sql = "DELETE FROM carpark";
        try (Connection conn = DatabaseConfig.getConnection();
            Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            System.out.println("All carparks deleted from app.db");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private CarPark mapRow(ResultSet rs) throws SQLException {
    CarPark cp = new CarPark();
    cp.setCarparkId(rs.getString("carpark_id"));
    cp.setCarparkName(rs.getString("carpark_name"));
    double lat = rs.getDouble("latitude");
    double lon = rs.getDouble("longitude");
    cp.setLocation(new Location(lat, lon));
    cp.setTotalLots(rs.getInt("total_lots"));
    cp.setAvailableLots(rs.getInt("available_lots"));
    cp.setCarparkType(rs.getString("carpark_type"));
    cp.setHourlyRate(rs.getDouble("hourly_rate"));
    cp.setLastUpdated(LocalDateTime.now());
    return cp;
}


    
}
