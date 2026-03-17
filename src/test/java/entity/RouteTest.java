package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit test cases for Route entity class.
 * Tests route calculations, congestion levels, and travel modes.
 * 
 * @author [David Memarnishvili]
 */
public class RouteTest {
    
    private Route route;
    private Location origin;
    private Location destination;
    
    @Before
    public void setUp() {
        origin = new Location(1.2800, 103.8500);
        destination = new Location(1.2897, 103.8503);
        route = new Route("R001", origin, destination, "MRT");
        route.setEstimatedTimeMinutes(25);
        route.setDistanceKm(3.5);
        route.setCongestionLevel(0.3);
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        Route r = new Route();
        assertNotNull(r);
        assertNotNull(r.getWaypoints());
    }
    
    @Test
    public void testConstructorWithEssentialParameters() {
        assertEquals("R001", route.getRouteId());
        assertEquals(origin, route.getOrigin());
        assertEquals(destination, route.getDestination());
        assertEquals("MRT", route.getTravelMode());
    }
    
    @Test
    public void testFullConstructor() {
        Route r = new Route("R002", origin, destination, "BUS", 30, 4.0, 0.5);
        assertEquals("R002", r.getRouteId());
        assertEquals(30, r.getEstimatedTimeMinutes(), 0.001);
        assertEquals(4.0, r.getDistanceKm(), 0.001);
        assertEquals(0.5, r.getCongestionLevel(), 0.001);
    }
    
    // Congestion Level Tests
    
    @Test
    public void testIsHighlyCongested_True() {
        route.setCongestionLevel(0.8);
        assertTrue(route.isHighlyCongested());
    }
    
    @Test
    public void testIsHighlyCongested_False() {
        route.setCongestionLevel(0.5);
        assertFalse(route.isHighlyCongested());
    }
    
    @Test
    public void testIsHighlyCongested_Boundary() {
        route.setCongestionLevel(0.7);
        assertFalse(route.isHighlyCongested());
        
        route.setCongestionLevel(0.71);
        assertTrue(route.isHighlyCongested());
    }
    
    @Test
    public void testIsModerateCongestion() {
        route.setCongestionLevel(0.5);
        assertTrue(route.isModerateCongestion());
        
        route.setCongestionLevel(0.3);
        assertFalse(route.isModerateCongestion());
        
        route.setCongestionLevel(0.8);
        assertFalse(route.isModerateCongestion());
    }
    
    @Test
    public void testIsLowCongestion() {
        route.setCongestionLevel(0.3);
        assertTrue(route.isLowCongestion());
        
        route.setCongestionLevel(0.5);
        assertFalse(route.isLowCongestion());
    }
    
    @Test
    public void testGetCongestionStatus() {
        route.setCongestionLevel(0.8);
        assertEquals("HIGH", route.getCongestionStatus());
        
        route.setCongestionLevel(0.5);
        assertEquals("MODERATE", route.getCongestionStatus());
        
        route.setCongestionLevel(0.2);
        assertEquals("LOW", route.getCongestionStatus());
    }
    
    // Time Formatting Tests
    
    @Test
    public void testGetFormattedEstimatedTime_MinutesOnly() {
        route.setEstimatedTimeMinutes(25);
        assertEquals("25m", route.getFormattedEstimatedTime());
    }
    
    @Test
    public void testGetFormattedEstimatedTime_HoursAndMinutes() {
        route.setEstimatedTimeMinutes(90);
        assertEquals("1h 30m", route.getFormattedEstimatedTime());
    }
    
    @Test
    public void testGetFormattedEstimatedTime_HoursOnly() {
        route.setEstimatedTimeMinutes(120);
        assertEquals("2h 0m", route.getFormattedEstimatedTime());
    }
    
    @Test
    public void testGetFormattedEstimatedTime_ZeroMinutes() {
        route.setEstimatedTimeMinutes(0);
        assertEquals("0m", route.getFormattedEstimatedTime());
    }
    
    // Speed Calculation Tests
    
    @Test
    public void testGetAverageSpeedKmh() {
        double speed = route.getAverageSpeedKmh();
        assertEquals(8.4, speed, 0.1); // (3.5km / 25min) * 60
    }
    
    @Test
    public void testGetAverageSpeedKmh_ZeroTime() {
        route.setEstimatedTimeMinutes(0);
        assertEquals(0, route.getAverageSpeedKmh(), 0.001);
    }
    
    @Test
    public void testGetAverageSpeedKmh_HighSpeed() {
        route.setDistanceKm(50);
        route.setEstimatedTimeMinutes(30);
        assertEquals(100, route.getAverageSpeedKmh(), 0.1);
    }
    
    // Travel Mode Tests
    
    @Test
    public void testIsPublicTransport_MRT() {
        route.setTravelMode("MRT");
        assertTrue(route.isPublicTransport());
    }
    
    @Test
    public void testIsPublicTransport_BUS() {
        route.setTravelMode("BUS");
        assertTrue(route.isPublicTransport());
    }
    
    @Test
    public void testIsPublicTransport_Bus_LowerCase() {
        route.setTravelMode("bus");
        assertTrue(route.isPublicTransport());
    }
    
    @Test
    public void testIsPublicTransport_DRIVE() {
        route.setTravelMode("DRIVE");
        assertFalse(route.isPublicTransport());
    }
    
    @Test
    public void testIsPublicTransport_WALK() {
        route.setTravelMode("WALK");
        assertFalse(route.isPublicTransport());
    }
    
    // Waypoint Tests
    
    @Test
    public void testAddWaypoint() {
        route.addWaypoint("Turn left at Main Street");
        List<String> waypoints = route.getWaypoints();
        assertEquals(1, waypoints.size());
        assertTrue(waypoints.contains("Turn left at Main Street"));
    }
    
    @Test
    public void testAddMultipleWaypoints() {
        route.addWaypoint("Turn left at Main Street");
        route.addWaypoint("Continue for 500m");
        route.addWaypoint("Arrive at destination");
        
        assertEquals(3, route.getWaypoints().size());
    }
    
    @Test
    public void testRemoveWaypoint() {
        route.addWaypoint("Turn left");
        route.addWaypoint("Turn right");
        
        assertTrue(route.removeWaypoint("Turn left"));
        assertEquals(1, route.getWaypoints().size());
        assertFalse(route.getWaypoints().contains("Turn left"));
    }
    
    @Test
    public void testRemoveWaypoint_NotFound() {
        assertFalse(route.removeWaypoint("Nonexistent"));
    }
    
    // Equals and HashCode Tests
    
    @Test
    public void testEquals_SameId() {
        Route r2 = new Route("R001", destination, origin, "DRIVE");
        assertTrue(route.equals(r2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        Route r2 = new Route("R002", origin, destination, "MRT");
        assertFalse(route.equals(r2));
    }
    
    @Test
    public void testEquals_Null() {
        assertFalse(route.equals(null));
    }
    
    @Test
    public void testHashCode_SameId() {
        Route r2 = new Route("R001", destination, origin, "DRIVE");
        assertEquals(route.hashCode(), r2.hashCode());
    }
    
    // toString Test
    
    @Test
    public void testToString() {
        String result = route.toString();
        assertNotNull(result);
        assertTrue(result.contains("R001"));
        assertTrue(result.contains("MRT"));
    }
    
    // Edge Cases
    
    @Test
    public void testNullRouteId() {
        Route r = new Route(null, origin, destination, "MRT");
        assertNull(r.getRouteId());
    }
    
    @Test
    public void testNullOrigin() {
        Route r = new Route("R001", null, destination, "MRT");
        assertNull(r.getOrigin());
    }
    
    @Test
    public void testNullDestination() {
        Route r = new Route("R001", origin, null, "MRT");
        assertNull(r.getDestination());
    }
    
    @Test
    public void testNegativeDistance() {
        route.setDistanceKm(-5.0);
        assertEquals(-5.0, route.getDistanceKm(), 0.001);
    }
    
    @Test
    public void testNegativeTime() {
        route.setEstimatedTimeMinutes(-10);
        assertEquals(-10, route.getEstimatedTimeMinutes(), 0.001);
    }
    
    @Test
    public void testCongestionLevelBoundaries() {
        route.setCongestionLevel(0.0);
        assertTrue(route.isLowCongestion());
        
        route.setCongestionLevel(1.0);
        assertTrue(route.isHighlyCongested());
        
        route.setCongestionLevel(1.5);
        assertTrue(route.isHighlyCongested());
    }
    
    // Defensive Copying Test
    
    @Test
    public void testGetWaypoints_DefensiveCopy() {
        route.addWaypoint("Turn left");
        List<String> waypoints = route.getWaypoints();
        waypoints.add("HACKED");
        
        assertFalse(route.getWaypoints().contains("HACKED"));
    }
}