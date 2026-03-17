package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit test cases for Venue entity class.
 * Tests venue creation, facility management, and operations.
 * 
 * @author [David Memarnishvili]
 */
public class VenueTest {
    
    private Venue venue;
    private Location location;
    
    @Before
    public void setUp() {
        location = new Location(1.2897, 103.8503, "2 Stadium Walk");
        venue = new Venue("V001", "Singapore Indoor Stadium", 
                         "2 Stadium Walk", location);
        venue.setParkingCapacity(500);
        venue.setVenueType("Stadium");
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        Venue v = new Venue();
        assertNotNull("Venue should be created", v);
        assertNotNull("Facilities list should be initialized", v.getFacilities());
    }
    
    @Test
    public void testConstructorWithEssentialParameters() {
        Venue v = new Venue("V002", "Test Venue", "Test Address", location);
        assertEquals("V002", v.getVenueId());
        assertEquals("Test Venue", v.getName());
        assertEquals("Test Address", v.getAddress());
        assertEquals(location, v.getCoordinates());
    }
    
    @Test
    public void testFullConstructor() {
        Venue v = new Venue("V003", "Concert Hall", "100 Music Road", 
                           location, 300, "Concert Hall");
        assertEquals("V003", v.getVenueId());
        assertEquals("Concert Hall", v.getName());
        assertEquals(300, v.getParkingCapacity());
        assertEquals("Concert Hall", v.getVenueType());
    }
    
    // Getter and Setter Tests
    
    @Test
    public void testGettersAndSetters() {
        venue.setVenueId("V999");
        venue.setName("Updated Name");
        venue.setAddress("New Address");
        venue.setParkingCapacity(1000);
        venue.setVenueType("Arena");
        
        assertEquals("V999", venue.getVenueId());
        assertEquals("Updated Name", venue.getName());
        assertEquals("New Address", venue.getAddress());
        assertEquals(1000, venue.getParkingCapacity());
        assertEquals("Arena", venue.getVenueType());
    }
    
    // Facility Management Tests
    
    @Test
    public void testAddFacility() {
        venue.addFacility("Parking");
        List<String> facilities = venue.getFacilities();
        assertTrue("Should contain Parking", facilities.contains("Parking"));
        assertEquals(1, facilities.size());
    }
    
    @Test
    public void testAddMultipleFacilities() {
        venue.addFacility("Parking");
        venue.addFacility("Restrooms");
        venue.addFacility("Food Court");
        
        List<String> facilities = venue.getFacilities();
        assertEquals(3, facilities.size());
        assertTrue(facilities.contains("Parking"));
        assertTrue(facilities.contains("Restrooms"));
        assertTrue(facilities.contains("Food Court"));
    }
    
    @Test
    public void testAddDuplicateFacility() {
        venue.addFacility("Parking");
        venue.addFacility("Parking");
        
        List<String> facilities = venue.getFacilities();
        assertEquals("Should not add duplicate", 1, facilities.size());
    }
    
    @Test
    public void testRemoveFacility() {
        venue.addFacility("Parking");
        venue.addFacility("Restrooms");
        
        assertTrue("Should remove existing facility", venue.removeFacility("Parking"));
        assertFalse("Should contain Parking", venue.getFacilities().contains("Parking"));
        assertEquals(1, venue.getFacilities().size());
    }
    
    @Test
    public void testRemoveNonExistentFacility() {
        assertFalse("Should return false for non-existent facility", 
                    venue.removeFacility("NonExistent"));
    }
    
    @Test
    public void testHasFacility() {
        venue.addFacility("Parking");
        assertTrue("Should have Parking", venue.hasFacility("Parking"));
        assertFalse("Should not have WiFi", venue.hasFacility("WiFi"));
    }
    
    // Parking Tests
    
    @Test
    public void testHasParkingAvailable_True() {
        venue.setParkingCapacity(100);
        assertTrue("Should have parking available", venue.hasParkingAvailable());
    }
    
    @Test
    public void testHasParkingAvailable_False() {
        venue.setParkingCapacity(0);
        assertFalse("Should not have parking available", venue.hasParkingAvailable());
    }
    
    @Test
    public void testHasParkingAvailable_Negative() {
        venue.setParkingCapacity(-10);
        assertFalse("Negative capacity means no parking", venue.hasParkingAvailable());
    }
    
    // Distance Calculation Tests
    
    @Test
    public void testDistanceFrom() {
        Location userLocation = new Location(1.2800, 103.8500);
        double distance = venue.distanceFrom(userLocation);
        
        assertTrue("Distance should be positive", distance > 0);
        assertTrue("Distance should be reasonable", distance < 5.0);
    }
    
    @Test
    public void testDistanceFrom_SameLocation() {
        double distance = venue.distanceFrom(location);
        assertEquals("Distance should be 0 for same location", 0.0, distance, 0.001);
    }
    
    @Test
    public void testDistanceFrom_NullCoordinates() {
        Venue v = new Venue();
        double distance = v.distanceFrom(location);
        assertEquals("Should return -1 for null coordinates", -1.0, distance, 0.001);
    }
    
    // Equals and HashCode Tests
    
    @Test
    public void testEquals_SameId() {
        Venue v2 = new Venue("V001", "Different Name", "Different Address", location);
        assertTrue("Venues with same ID should be equal", venue.equals(v2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        Venue v2 = new Venue("V002", "Singapore Indoor Stadium", 
                            "2 Stadium Walk", location);
        assertFalse("Venues with different IDs should not be equal", venue.equals(v2));
    }
    
    @Test
    public void testEquals_Null() {
        assertFalse("Venue should not equal null", venue.equals(null));
    }
    
    @Test
    public void testEquals_SameObject() {
        assertTrue("Venue should equal itself", venue.equals(venue));
    }
    
    @Test
    public void testHashCode_SameId() {
        Venue v2 = new Venue("V001", "Different Name", "Different Address", location);
        assertEquals("Same ID should have same hashCode", 
                     venue.hashCode(), v2.hashCode());
    }
    
    // toString Test
    
    @Test
    public void testToString() {
        String result = venue.toString();
        assertNotNull("toString should not return null", result);
        assertTrue("Should contain venue ID", result.contains("V001"));
        assertTrue("Should contain name", result.contains("Singapore Indoor Stadium"));
    }
    
    // Defensive Copying Test
    
    @Test
    public void testGetFacilities_DefensiveCopy() {
        venue.addFacility("Parking");
        List<String> facilities = venue.getFacilities();
        facilities.add("Hacked");
        
        // Original venue should not be affected
        assertFalse("Original should not contain hacked facility", 
                    venue.getFacilities().contains("Hacked"));
    }
    
    @Test
    public void testSetFacilities_DefensiveCopy() {
        java.util.ArrayList<String> original = new java.util.ArrayList<>();
        original.add("Parking");
        venue.setFacilities(original);
        
        // Modify original list
        original.add("Modified");
        
        // Venue should not be affected
        assertFalse("Venue should not reflect external modifications", 
                    venue.getFacilities().contains("Modified"));
    }
    
    // Edge Cases
    
    @Test
    public void testNullVenueId() {
        Venue v = new Venue(null, "Test", "Address", location);
        assertNull(v.getVenueId());
    }
    
    @Test
    public void testEmptyVenueName() {
        Venue v = new Venue("V001", "", "Address", location);
        assertEquals("", v.getName());
    }
    
    @Test
    public void testNullLocation() {
        Venue v = new Venue("V001", "Test", "Address", null);
        assertNull(v.getCoordinates());
    }
}