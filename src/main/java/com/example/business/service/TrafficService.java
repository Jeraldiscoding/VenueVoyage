package com.example.business.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.example.business.entity.Location;
import com.example.business.entity.Notification;
import com.example.business.entity.TrafficData;
import com.example.business.entity.User;
import com.example.data.DAO.NotificationDAO;
import com.example.data.DAO.TrafficDataDAO;
import com.example.data.DAO.UserDAO;

/**
 * Provides traffic monitoring and alerting features
 * for transport information (UC‑03). Responsible for 
 * gathering data, assessing congestion, and notifying users.
 */

public class TrafficService {
    private final TrafficDataDAO trafficDataDAO;
    private final UserDAO userDAO;
    private final NotificationDAO notificationDAO;

    /**
     * Constructor initializes all DAO dependencies
     */
    public TrafficService() {
        this.trafficDataDAO = new TrafficDataDAO();
        this.userDAO = new UserDAO();
        this.notificationDAO = new NotificationDAO();
    }

    /**
     * Constructor with dependency injection for testing
     */
    public TrafficService(TrafficDataDAO trafficDataDAO, UserDAO userDAO, NotificationDAO notificationDAO) {
        this.trafficDataDAO = trafficDataDAO;
        this.userDAO = userDAO;
        this.notificationDAO = notificationDAO;
    }

    // ==================== Traffic Data Retrieval ====================

    /**
     * Get traffic data near a location
     * @param location Location to check
     * @param radiusKm Search radius in kilometers
     * @return List of traffic data
     */
    public List<TrafficData> getTrafficNearLocation(Location location, double radiusKm) {
        if (location == null) {
            System.out.println("Cannot get traffic data: Invalid location");
            return new ArrayList<>();
        }

        return trafficDataDAO.findNearLocation(location, radiusKm);
    }

    /**
     * Get all current traffic data
     * @return List of all traffic data
     */
    public List<TrafficData> getAllTrafficData() {
        return trafficDataDAO.findAll();
    }

    /**
     * Get traffic data by congestion level
     * @param congestionLevel Congestion level (CLEAR, LIGHT, MODERATE, HEAVY, SEVERE)
     * @return List of traffic data matching level
     */
    public List<TrafficData> getTrafficByCongestion(TrafficData.CongestionLevel congestionLevel) {
        return trafficDataDAO.findByCongestionLevel(congestionLevel.name());
    }

    /**
     * Get recent traffic data (last 5 minutes)
     * @return List of recent traffic data
     */
    public List<TrafficData> getRecentTrafficData() {
        return trafficDataDAO.findRecent();
    }

    /**
     * Get traffic data by ID
     * @param dataId Traffic data ID
     * @return TrafficData object or null if not found
     */
    public TrafficData getTrafficDataById(String dataId) {
        return trafficDataDAO.findById(dataId);
    }

    // ==================== Traffic Condition Analysis ====================

    /**
     * Check if there is heavy traffic near a location
     * @param location Location to check
     * @param radiusKm Search radius in kilometers
     * @return true if heavy traffic detected
     */
    public boolean hasHeavyTraffic(Location location, double radiusKm) {
        List<TrafficData> trafficData = getTrafficNearLocation(location, radiusKm);
        
        if (trafficData.isEmpty()) {
            return false;
        }

        long heavyCount = trafficData.stream()
                .filter(td -> !td.isFavorable())
                .count();

        return heavyCount > trafficData.size() * 0.5; // More than 50% unfavorable
    }

    /**
     * Get average traffic congestion level for a location
     * @param location Location to check
     * @param radiusKm Search radius in kilometers
     * @return Average congestion (0.0 to 1.0), or -1 if no data
     */
    public double getAverageCongestion(Location location, double radiusKm) {
        List<TrafficData> trafficData = getTrafficNearLocation(location, radiusKm);
        
        if (trafficData.isEmpty()) {
            return -1.0;
        }

        return trafficData.stream()
                .mapToDouble(TrafficData::getCongestionAsNumeric)
                .average()
                .orElse(-1.0);
    }

    /**
     * Get traffic condition summary for a location
     * @param location Location to check
     * @param radiusKm Search radius in kilometers
     * @return Traffic summary string
     */
    public String getTrafficSummary(Location location, double radiusKm) {
        List<TrafficData> trafficData = getTrafficNearLocation(location, radiusKm);
        
        if (trafficData.isEmpty()) {
            return "No traffic data available for this location.";
        }

        long clearCount = trafficData.stream()
                .filter(td -> td.getCongestionLevel() == TrafficData.CongestionLevel.CLEAR)
                .count();
        long lightCount = trafficData.stream()
                .filter(td -> td.getCongestionLevel() == TrafficData.CongestionLevel.LIGHT)
                .count();
        long moderateCount = trafficData.stream()
                .filter(td -> td.getCongestionLevel() == TrafficData.CongestionLevel.MODERATE)
                .count();
        long heavyCount = trafficData.stream()
                .filter(td -> td.getCongestionLevel() == TrafficData.CongestionLevel.HEAVY)
                .count();
        long severeCount = trafficData.stream()
                .filter(td -> td.getCongestionLevel() == TrafficData.CongestionLevel.SEVERE)
                .count();

        double avgCongestion = getAverageCongestion(location, radiusKm);

        return String.format(
                "Traffic Summary (%.1fkm radius):\n" +
                "Total segments: %d\n" +
                "Clear: %d | Light: %d | Moderate: %d | Heavy: %d | Severe: %d\n" +
                "Average congestion: %.2f",
                radiusKm,
                trafficData.size(),
                clearCount, lightCount, moderateCount, heavyCount, severeCount,
                avgCongestion
        );
    }

    /**
     * Get most congested areas
     * @param limit Number of areas to return
     * @return List of most congested traffic data
     */
    public List<TrafficData> getMostCongestedAreas(int limit) {
        return trafficDataDAO.findAll().stream()
                .sorted((td1, td2) -> Double.compare(
                        td2.getCongestionAsNumeric(),
                        td1.getCongestionAsNumeric()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ==================== Traffic Data Management ====================

    /**
     * Add new traffic data
     * @param trafficData TrafficData object
     * @return Saved traffic data
     */
    public TrafficData addTrafficData(TrafficData trafficData) {
        if (trafficData == null) {
            System.out.println("Cannot add traffic data: Invalid data");
            return null;
        }

        if (trafficData.getDataId() == null) {
            trafficData.setDataId(UUID.randomUUID().toString());
        }

        if (trafficData.getTimestamp() == null) {
            trafficData.setTimestamp(LocalDateTime.now());
        }

        TrafficData saved = trafficDataDAO.save(trafficData);
        System.out.println("Traffic data added: " + saved.getDataId());
        return saved;
    }

    /**
     * Update traffic data
     * @param trafficData TrafficData with updated information
     * @return Updated traffic data
     */
    public TrafficData updateTrafficData(TrafficData trafficData) {
        if (trafficData == null || trafficData.getDataId() == null) {
            System.out.println("Cannot update traffic data: Invalid data");
            return null;
        }

        trafficData.setTimestamp(LocalDateTime.now());
        TrafficData updated = trafficDataDAO.save(trafficData);
        System.out.println("Traffic data updated: " + updated.getDataId());
        return updated;
    }

    /**
     * Delete traffic data
     * @param dataId Traffic data ID
     * @return true if deletion successful
     */
    public boolean deleteTrafficData(String dataId) {
        boolean deleted = trafficDataDAO.delete(dataId);
        if (deleted) {
            System.out.println("Traffic data deleted: " + dataId);
        }
        return deleted;
    }

    // ==================== Traffic Alerts ====================

    /**
     * Send traffic alert to nearby users
     * @param location Location of traffic issue
     * @param message Alert message
     * @param radiusKm Radius to notify users within
     * @return Number of alerts sent
     */
    public int sendTrafficAlertToNearbyUsers(Location location, String message, double radiusKm) {
        if (location == null) {
            return 0;
        }

        List<User> allUsers = userDAO.findAll();
        int sent = 0;

        for (User user : allUsers) {
            if (user.getCurrentLocation() == null) {
                continue;
            }

            double distance = user.getCurrentLocation().distanceTo(location);
            if (distance <= radiusKm) {
                Notification notification = new Notification();
                notification.setNotificationId(UUID.randomUUID().toString());
                notification.setUserId(user.getUserId());
                notification.setTitle("Traffic Alert");
                notification.setMessage(message);
                notification.setNotificationType("TRAFFIC_ALERT");
                notification.setTimestamp(LocalDateTime.now());
                notification.setIsRead(false);

                notificationDAO.save(notification);
                sent++;
            }
        }

        System.out.println("Sent " + sent + " traffic alerts");
        return sent;
    }

    /**
     * Automatically detect and alert severe traffic conditions
     * @return Number of alerts sent
     */
    public int detectAndAlertSevereTraffic() {
        List<TrafficData> severeTraffic = getTrafficByCongestion(TrafficData.CongestionLevel.SEVERE);
        int totalAlerts = 0;

        for (TrafficData td : severeTraffic) {
            if (td.isRecent()) {
                String message = "Severe traffic congestion detected at " + 
                                td.getLocation().getAddress() + 
                                ". Consider alternative routes.";
                int alerts = sendTrafficAlertToNearbyUsers(td.getLocation(), message, 3.0);
                totalAlerts += alerts;
            }
        }

        return totalAlerts;
    }

    // ==================== Traffic Predictions ====================

    /**
     * Predict traffic congestion based on historical data
     * @param location Location to predict
     * @param hoursAhead Hours to predict ahead
     * @return Predicted congestion level
     */
    public double predictCongestion(Location location, int hoursAhead) {
        // Simple prediction based on current average
        // In real implementation, would use historical data and ML models
        double currentAvg = getAverageCongestion(location, 2.0);
        
        if (currentAvg < 0) {
            return 0.3; // Default prediction
        }

        // Add some variability based on time ahead
        double prediction = currentAvg + (hoursAhead * 0.05);
        return Math.min(1.0, Math.max(0.0, prediction));
    }

    /**
     * Get traffic forecast for a location
     * @param location Location to forecast
     * @return Traffic forecast message
     */
    public String getTrafficForecast(Location location) {
        double currentCongestion = getAverageCongestion(location, 2.0);
        double prediction1h = predictCongestion(location, 1);
        double prediction2h = predictCongestion(location, 2);

        if (currentCongestion < 0) {
            return "No traffic data available for forecast.";
        }

        return String.format(
                "Traffic Forecast:\n" +
                "Current: %.2f (%.0f%%)\n" +
                "In 1 hour: %.2f (%.0f%%)\n" +
                "In 2 hours: %.2f (%.0f%%)",
                currentCongestion, currentCongestion * 100,
                prediction1h, prediction1h * 100,
                prediction2h, prediction2h * 100
        );
    }

    // ==================== Utility Methods ====================

    /**
     * Clear old traffic data (older than specified hours)
     * @param hoursOld Age threshold in hours
     * @return Number of records deleted
     */
    public int clearOldTrafficData(int hoursOld) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(hoursOld);
        List<TrafficData> allData = trafficDataDAO.findAll();
        int deleted = 0;

        for (TrafficData td : allData) {
            if (td.getTimestamp().isBefore(cutoffTime)) {
                if (trafficDataDAO.delete(td.getDataId())) {
                    deleted++;
                }
            }
        }

        System.out.println("Cleared " + deleted + " old traffic records");
        return deleted;
    }

    /**
     * Get traffic statistics
     * @return Traffic statistics as formatted string
     */
    public String getTrafficStatistics() {
        List<TrafficData> allData = trafficDataDAO.findAll();
        List<TrafficData> recent = trafficDataDAO.findRecent();
        
        long clearCount = allData.stream()
                .filter(td -> td.getCongestionLevel() == TrafficData.CongestionLevel.CLEAR)
                .count();
        long problematicCount = allData.stream()
                .filter(td -> td.getCongestionLevel() == TrafficData.CongestionLevel.HEAVY ||
                             td.getCongestionLevel() == TrafficData.CongestionLevel.SEVERE)
                .count();

        return String.format(
                "Traffic Statistics:\n" +
                "Total segments: %d\n" +
                "Recent (5 min): %d\n" +
                "Clear traffic: %d (%.1f%%)\n" +
                "Heavy/Severe: %d (%.1f%%)",
                allData.size(),
                recent.size(),
                clearCount, (clearCount * 100.0 / Math.max(1, allData.size())),
                problematicCount, (problematicCount * 100.0 / Math.max(1, allData.size()))
        );
    }
}