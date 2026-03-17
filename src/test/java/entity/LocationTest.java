package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit test cases for Location entity class.
 * Tests constructors, getters, setters, and distance calculations.
 * 
 * @author [David Memarnishvili]
 */
public class LocationTest {
    
    private Location location1;
    private Location location2;
    private Location location3;
    
    @Before
    public void setUp() {
        // Singapore Indoor Stadium coordinates
        location1 = new Location(1.2897, 103.8503, "Singapore Indoor Stadium");
        // Marina Bay Sands coordinates
        location2 = new Location(1.2834, 103.8607, "Marina Bay Sands");
        // Same as location1
        location3 = new Location(1.2897, 103.8503, "Singapore Indoor Stadium");
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        Location loc = new Location();
        assertNotNull("Location object should be created", loc);
    }
    
    @Test
    public void testConstructorWithCoordinates() {
        Location loc = new Location(1.2897, 103.8503);
        assertEquals(1.2897, loc.getLatitude(), 0.0001);
        assertEquals(103.8503, loc.getLongitude(), 0.0001);
    }
    
    @Test
    public void testConstructorWithAllParameters() {
        assertEquals(1.2897, location1.getLatitude(), 0.0001);
        assertEquals(103.8503, location1.getLongitude(), 0.0001);
        assertEquals("Singapore Indoor Stadium", location1.getAddress());
    }
    
    // Getter and Setter Tests
    
    @Test
    public void testGettersAndSetters() {
        Location loc = new Location();
        loc.setLatitude(1.3521);
        loc.setLongitude(103.8198);
        loc.setAddress("Orchard Road");
        
        assertEquals(1.3521, loc.getLatitude(), 0.0001);
        assertEquals(103.8198, loc.getLongitude(), 0.0001);
        assertEquals("Orchard Road", loc.getAddress());
    }
    
    // Distance Calculation Tests
    
    @Test
    public void testDistanceTo() {
        // Distance between Singapore Indoor Stadium and Marina Bay Sands
        // Should be approximately 1.2 km
        double distance = location1.distanceTo(location2);
        assertTrue("Distance should be positive", distance > 0);
        assertTrue("Distance should be reasonable", distance < 5.0);
        assertEquals(1.2, distance, 0.5); // Allow 0.5km margin
    }
    
    @Test
    public void testDistanceToSameLocation() {
        double distance = location1.distanceTo(location3);
        assertEquals("Distance to same location should be 0", 0.0, distance, 0.001);
    }
    
    @Test
    public void testDistanceToSelf() {
        double distance = location1.distanceTo(location1);
        assertEquals("Distance to self should be 0", 0.0, distance, 0.001);
    }
    
    // Radius Tests
    
    @Test
    public void testIsWithinRadius_True() {
        assertTrue("Should be within 2km radius", 
                   location1.isWithinRadius(location2, 2.0));
    }
    
    @Test
    public void testIsWithinRadius_False() {
        assertFalse("Should not be within 0.5km radius", 
                    location1.isWithinRadius(location2, 0.5));
    }
    
    @Test
    public void testIsWithinRadius_ExactBoundary() {
        double exactDistance = location1.distanceTo(location2);
        assertTrue("Should be within exact distance", 
                   location1.isWithinRadius(location2, exactDistance));
    }
    
    // Equals and HashCode Tests
    
    @Test
    public void testEquals_SameCoordinates() {
        assertTrue("Locations with same coordinates should be equal", 
                   location1.equals(location3));
    }
    
    @Test
    public void testEquals_DifferentCoordinates() {
        assertFalse("Locations with different coordinates should not be equal", 
                    location1.equals(location2));
    }
    
    @Test
    public void testEquals_SameObject() {
        assertTrue("Location should equal itself", location1.equals(location1));
    }
    
    @Test
    public void testEquals_Null() {
        assertFalse("Location should not equal null", location1.equals(null));
    }
    
    @Test
    public void testEquals_DifferentClass() {
        assertFalse("Location should not equal different class", 
                    location1.equals("Not a Location"));
    }
    
    @Test
    public void testHashCode_SameCoordinates() {
        assertEquals("Same coordinates should have same hashCode", 
                     location1.hashCode(), location3.hashCode());
    }
    
    @Test
    public void testHashCode_DifferentCoordinates() {
        assertNotEquals("Different coordinates should have different hashCode", 
                        location1.hashCode(), location2.hashCode());
    }
    
    // toString Test
    
    @Test
    public void testToString() {
        String result = location1.toString();
        assertNotNull("toString should not return null", result);
        assertTrue("toString should contain latitude", result.contains("1.2897"));
        assertTrue("toString should contain longitude", result.contains("103.8503"));
        assertTrue("toString should contain address", 
                   result.contains("Singapore Indoor Stadium"));
    }
    
    // Edge Cases
    
    @Test
    public void testNegativeCoordinates() {
        Location loc = new Location(-33.8688, 151.2093, "Sydney Opera House");
        assertEquals(-33.8688, loc.getLatitude(), 0.0001);
        assertEquals(151.2093, loc.getLongitude(), 0.0001);
    }
    
    @Test
    public void testZeroCoordinates() {
        Location loc = new Location(0.0, 0.0);
        assertEquals(0.0, loc.getLatitude(), 0.0001);
        assertEquals(0.0, loc.getLongitude(), 0.0001);
    }
    
    @Test
    public void testNullAddress() {
        Location loc = new Location(1.2897, 103.8503, null);
        assertNull("Address can be null", loc.getAddress());
    }
    
    @Test
    public void testEmptyAddress() {
        Location loc = new Location(1.2897, 103.8503, "");
        assertEquals("", loc.getAddress());
    }
    
    // Boundary Value Tests for Coordinates
    
    @Test
    public void testMaxLatitude() {
        Location loc = new Location(90.0, 0.0);
        assertEquals(90.0, loc.getLatitude(), 0.0001);
    }
    
    @Test
    public void testMinLatitude() {
        Location loc = new Location(-90.0, 0.0);
        assertEquals(-90.0, loc.getLatitude(), 0.0001);
    }
    
    @Test
    public void testMaxLongitude() {
        Location loc = new Location(0.0, 180.0);
        assertEquals(180.0, loc.getLongitude(), 0.0001);
    }
    
    @Test
    public void testMinLongitude() {
        Location loc = new Location(0.0, -180.0);
        assertEquals(-180.0, loc.getLongitude(), 0.0001);
    }
}