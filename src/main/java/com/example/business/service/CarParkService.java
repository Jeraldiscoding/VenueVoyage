package com.example.business.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.example.business.entity.CarPark;
import com.example.business.entity.Event;
import com.example.business.entity.Location;
import com.example.business.entity.Notification;
import com.example.business.entity.User;
import com.example.data.DAO.CarParkDAO;
import com.example.data.DAO.NotificationDAO;
import com.example.data.DAO.UserDAO;

/**
 * CarParkService handles all car park-related business logic like finding available parking, monitoring parking occupancy, parking recommendations
 * Implements UC-03 (View Traffic & Transport Info)
 */
public class CarParkService {
    private final CarParkDAO carParkDAO;
    private final UserDAO userDAO;
    private final NotificationDAO notificationDAO;

    /**
     * Constructor initializes all DAO dependencies
     */
    public CarParkService() {
        this.carParkDAO = new CarParkDAO();
        this.userDAO = new UserDAO();
        this.notificationDAO = new NotificationDAO();
    }

    /**
     * Constructor with dependency injection for testing
     */
    public CarParkService(CarParkDAO carParkDAO, UserDAO userDAO, NotificationDAO notificationDAO) {
        this.carParkDAO = carParkDAO;
        this.userDAO = userDAO;
        this.notificationDAO = notificationDAO;
    }

    // ==================== Car Park Search Methods ====================

    /**
     * Find car parks near a location
     * @param location Location to search near
     * @param radiusKm Search radius in kilometers
     * @return List of car parks
     */
    public List<CarPark> findNearbyCarParks(Location location, double radiusKm) {
        if (location == null) {
            System.out.println("Cannot find car parks: Invalid location");
            return new ArrayList<>();
        }

        List<CarPark> carParks = carParkDAO.findNearLocation(location, radiusKm);
        System.out.println("Found " + carParks.size() + " car parks within " + radiusKm + "km");
        return carParks;
    }

    /**
     * Find available car parks near a location
     * @param location Location to search near
     * @param radiusKm Search radius in kilometers
     * @param minLots Minimum available lots required
     * @return List of car parks with available lots
     */
    public List<CarPark> findAvailableCarParks(Location location, double radiusKm, int minLots) {
        List<CarPark> nearbyCarParks = findNearbyCarParks(location, radiusKm);
        
        return nearbyCarParks.stream()
                .filter(cp -> cp.hasAvailableParking() && cp.getAvailableLots() >= minLots)
                .sorted(Comparator.comparingInt(CarPark::getAvailableLots).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Find car park with most available lots near a location
     * @param location Location to search near
     * @param radiusKm Search radius in kilometers
     * @return CarPark with most lots, or null if none found
     */
    public CarPark findBestAvailableCarPark(Location location, double radiusKm) {
        List<CarPark> available = findAvailableCarParks(location, radiusKm, 1);
        
        if (available.isEmpty()) {
            return null;
        }

        // Return car park with most available lots
        return available.get(0);
    }

    /**
     * Get car park by ID
     * @param carparkId Car park ID
     * @return CarPark object or null if not found
     */
    public CarPark getCarParkById(String carparkId) {
        return carParkDAO.findById(carparkId);
    }

    /**
     * Get all car parks
     * @return List of all car parks
     */
    public List<CarPark> getAllCarParks() {
        return carParkDAO.findAll();
    }

    /**
     * Search car parks by name
     * @param name Car park name (partial match)
     * @return List of matching car parks
     */
    public List<CarPark> searchCarParksByName(String name) {
        return carParkDAO.findByName(name);
    }

    // ==================== Car Park Availability Analysis ====================

    /**
     * Check if there is available parking near a location
     * @param location Location to check
     * @param radiusKm Search radius in kilometers
     * @return true if available parking found
     */
    public boolean hasParkingAvailable(Location location, double radiusKm) {
        List<CarPark> available = findAvailableCarParks(location, radiusKm, 1);
        return !available.isEmpty();
    }

    /**
     * Get average occupancy percentage for car parks near a location
     * @param location Location to check
     * @param radiusKm Search radius in kilometers
     * @return Average occupancy percentage (0.0 to 100.0), or -1 if no car parks
     */
    public double getAverageOccupancy(Location location, double radiusKm) {
        List<CarPark> carParks = findNearbyCarParks(location, radiusKm);
        
        if (carParks.isEmpty()) {
            return -1.0;
        }

        return carParks.stream()
                .mapToDouble(CarPark::getOccupancyPercentage)
                .average()
                .orElse(-1.0);
    }

    /**
     * Get parking summary for a location
     * @param location Location to check
     * @param radiusKm Search radius in kilometers
     * @return Parking summary string
     */
    public String getParkingSummary(Location location, double radiusKm) {
        List<CarPark> carParks = findNearbyCarParks(location, radiusKm);
        
        if (carParks.isEmpty()) {
            return "No car parks found within " + radiusKm + "km.";
        }

        int totalCapacity = carParks.stream().mapToInt(CarPark::getTotalLots).sum();
        int totalAvailable = carParks.stream().mapToInt(CarPark::getAvailableLots).sum();
        double avgOccupancy = getAverageOccupancy(location, radiusKm);

        long fullCarParks = carParks.stream().filter(CarPark::isFull).count();
        long nearlyFullCarParks = carParks.stream().filter(CarPark::isNearlyFull).count();

        return String.format(
                "Parking Summary (%.1fkm radius):\n" +
                "Total car parks: %d\n" +
                "Total capacity: %d lots\n" +
                "Available: %d lots (%.1f%%)\n" +
                "Average occupancy: %.1f%%\n" +
                "Full: %d | Nearly full: %d",
                radiusKm,
                carParks.size(),
                totalCapacity,
                totalAvailable, (totalAvailable * 100.0 / Math.max(1, totalCapacity)),
                avgOccupancy,
                fullCarParks, nearlyFullCarParks
        );
    }

    /**
     * Get car parks sorted by availability
     * @param location Location to search near
     * @param radiusKm Search radius in kilometers
     * @return List of car parks sorted by available lots (most first)
     */
    public List<CarPark> getCarParksSortedByAvailability(Location location, double radiusKm) {
        List<CarPark> carParks = findNearbyCarParks(location, radiusKm);
        
        return carParks.stream()
                .sorted(Comparator.comparingInt(CarPark::getAvailableLots).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get car parks sorted by distance from location
     * @param location Location to search from
     * @param radiusKm Search radius in kilometers
     * @return List of car parks sorted by distance (nearest first)
     */
    public List<CarPark> getCarParksSortedByDistance(Location location, double radiusKm) {
        List<CarPark> carParks = findNearbyCarParks(location, radiusKm);
        
        return carParks.stream()
                .sorted((cp1, cp2) -> {
                    double dist1 = cp1.getLocation().distanceTo(location);
                    double dist2 = cp2.getLocation().distanceTo(location);
                    return Double.compare(dist1, dist2);
                })
                .collect(Collectors.toList());
    }

    // ==================== Car Park Management ====================

    /**
     * Add a new car park
     * @param carPark CarPark object
     * @return Saved car park
     */
    public CarPark addCarPark(CarPark carPark) {
        if (carPark == null) {
            System.out.println("Cannot add car park: Invalid data");
            return null;
        }

        if (carPark.getCarparkId() == null) {
            carPark.setCarparkId(UUID.randomUUID().toString());
        }

        if (carPark.getLastUpdated() == null) {
            carPark.setLastUpdated(LocalDateTime.now());
        }

        CarPark saved = carParkDAO.save(carPark);
        System.out.println("Car park added: " + saved.getCarparkName());
        return saved;
    }

    /**
     * Update car park information
     * @param carPark CarPark with updated information
     * @return Updated car park
     */
    public CarPark updateCarPark(CarPark carPark) {
        if (carPark == null || carPark.getCarparkId() == null) {
            System.out.println("Cannot update car park: Invalid data");
            return null;
        }

        carPark.setLastUpdated(LocalDateTime.now());
        CarPark updated = carParkDAO.save(carPark);
        System.out.println("Car park updated: " + updated.getCarparkName());
        return updated;
    }

    /**
     * Update car park availability
     * @param carparkId Car park ID
     * @param availableLots New available lots count
     * @return Updated car park
     */
    public CarPark updateAvailability(String carparkId, int availableLots) {
        CarPark carPark = carParkDAO.findById(carparkId);
        if (carPark == null) {
            System.out.println("Cannot update availability: Car park not found");
            return null;
        }

        carPark.setAvailableLots(availableLots);
        carPark.setLastUpdated(LocalDateTime.now());

        CarPark updated = carParkDAO.save(carPark);
        System.out.println("Updated availability for " + updated.getCarparkName() + 
                         ": " + availableLots + " lots available");
        return updated;
    }

    /**
     * Delete a car park
     * @param carparkId Car park ID
     * @return true if deletion successful
     */
    public boolean deleteCarPark(String carparkId) {
        boolean deleted = carParkDAO.delete(carparkId);
        if (deleted) {
            System.out.println("Car park deleted: " + carparkId);
        }
        return deleted;
    }

    // ==================== Parking Alerts ====================

    /**
     * Send parking alert to nearby users
     * @param location Location of parking issue
     * @param message Alert message
     * @param radiusKm Radius to notify users within
     * @return Number of alerts sent
     */
    public int sendParkingAlertToNearbyUsers(Location location, String message, double radiusKm) {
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
                notification.setTitle("Parking Alert");
                notification.setMessage(message);
                notification.setNotificationType("PARKING_ALERT");
                notification.setTimestamp(LocalDateTime.now());
                notification.setRead(false);

                notificationDAO.save(notification);
                sent++;
            }
        }

        System.out.println("Sent " + sent + " parking alerts");
        return sent;
    }

    /**
     * Alert users about car parks becoming full
     * @return Number of alerts sent
     */
    public int alertFullCarParks() {
        List<CarPark> fullCarParks = carParkDAO.findAll().stream()
                .filter(CarPark::isFull)
                .collect(Collectors.toList());

        int totalAlerts = 0;
        for (CarPark cp : fullCarParks) {
            String message = "Car park '" + cp.getCarparkName() + "' is now full. " +
                           "Please find alternative parking.";
            int alerts = sendParkingAlertToNearbyUsers(cp.getLocation(), message, 2.0);
            totalAlerts += alerts;
        }

        return totalAlerts;
    }

    /**
     * Alert users about limited parking availability
     * @param location Location to check
     * @param radiusKm Search radius
     * @return true if alert sent
     */
    public boolean alertLimitedParking(Location location, double radiusKm) {
        List<CarPark> carParks = findNearbyCarParks(location, radiusKm);
        
        if (carParks.isEmpty()) {
            return false;
        }

        long nearlyFullCount = carParks.stream().filter(CarPark::isNearlyFull).count();
        
        if (nearlyFullCount > carParks.size() * 0.7) { // 70% nearly full
            String message = "Limited parking availability in this area. " +
                           "Consider using public transport.";
            sendParkingAlertToNearbyUsers(location, message, radiusKm);
            return true;
        }

        return false;
    }

    // ==================== Parking Recommendations ====================

    /**
     * Get recommended car park for an event
     * @param event Event object
     * @return Recommended car park or null if none available
     */
    public CarPark getRecommendedCarParkForEvent(Event event) {
        if (event == null || event.getVenue() == null || 
            event.getVenue().getCoordinates() == null) {
            return null;
        }

        Location venueLocation = event.getVenue().getCoordinates();
        return findBestAvailableCarPark(venueLocation, 2.0);
    }

    /**
     * Get parking recommendations with distance information
     * @param location Location to search from
     * @param radiusKm Search radius
     * @param minLots Minimum available lots required
     * @return List of recommended car parks with distance info
     */
    public List<String> getParkingRecommendations(Location location, double radiusKm, int minLots) {
        List<CarPark> carParks = findAvailableCarParks(location, radiusKm, minLots);
        
        return carParks.stream()
                .map(cp -> {
                    double distance = cp.getLocation().distanceTo(location);
                    return String.format("%s - %.2fkm away - %d lots available (%.0f%% full)",
                            cp.getCarparkName(),
                            distance,
                            cp.getAvailableLots(),
                            cp.getOccupancyPercentage());
                })
                .collect(Collectors.toList());
    }

    // ==================== Utility Methods ====================

    /**
     * Get car park statistics
     * @return Car park statistics as formatted string
     */
    public String getCarParkStatistics() {
        List<CarPark> allCarParks = carParkDAO.findAll();
        
        if (allCarParks.isEmpty()) {
            return "No car parks in the system.";
        }

        int totalCapacity = allCarParks.stream().mapToInt(CarPark::getTotalLots).sum();
        int totalAvailable = allCarParks.stream().mapToInt(CarPark::getAvailableLots).sum();
        long fullCarParks = allCarParks.stream().filter(CarPark::isFull).count();
        long nearlyFullCarParks = allCarParks.stream().filter(CarPark::isNearlyFull).count();
        
        double avgOccupancy = allCarParks.stream()
                .mapToDouble(CarPark::getOccupancyPercentage)
                .average()
                .orElse(0.0);

        return String.format(
                "Car Park Statistics:\n" +
                "Total car parks: %d\n" +
                "Total capacity: %d lots\n" +
                "Currently available: %d lots (%.1f%%)\n" +
                "Average occupancy: %.1f%%\n" +
                "Full car parks: %d\n" +
                "Nearly full: %d",
                allCarParks.size(),
                totalCapacity,
                totalAvailable, (totalAvailable * 100.0 / Math.max(1, totalCapacity)),
                avgOccupancy,
                fullCarParks,
                nearlyFullCarParks
        );
    }

    /**
     * Get most occupied car parks
     * @param limit Number of car parks to return
     * @return List of most occupied car parks
     */
    public List<CarPark> getMostOccupiedCarParks(int limit) {
        return carParkDAO.findAll().stream()
                .sorted((cp1, cp2) -> Double.compare(
                        cp2.getOccupancyPercentage(),
                        cp1.getOccupancyPercentage()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}