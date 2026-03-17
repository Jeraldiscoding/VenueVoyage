package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;

/**
 * JUnit test cases for TrafficData entity class.
 * Tests traffic conditions, congestion levels, and data freshness.
 * 
 * @author [David Memarnishvili]
 */
public class TrafficDataTest {
    
    private TrafficData trafficData;
    private Location location;
    
    @Before
    public void setUp() {
        location = new Location(1.2897, 103.8503);
        trafficData = new TrafficData("TD001", location, 
            TrafficData.CongestionLevel.MODERATE, 45.0);
        trafficData.setRoadSegment("PIE Expressway");
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        TrafficData td = new TrafficData();
        assertNotNull(td);
        assertNotNull(td.getTimestamp());
    }
    
    @Test
    public void testConstructorWithEssentialParameters() {
        assertEquals("TD001", trafficData.getDataId());
        assertEquals(location, trafficData.getLocation());
        assertEquals(TrafficData.CongestionLevel.MODERATE, 
                     trafficData.getCongestionLevel());
        assertEquals(45.0, trafficData.getAverageSpeedKmh(), 0.001);
    }
    
    @Test
    public void testFullConstructor() {
        LocalDateTime time = LocalDateTime.now();
        TrafficData td = new TrafficData("TD002", location, "ECP", 
            TrafficData.CongestionLevel.HEAVY, 30.0, 15.0, time);
        
        assertEquals("TD002", td.getDataId());
        assertEquals("ECP", td.getRoadSegment());
        assertEquals(TrafficData.CongestionLevel.HEAVY, td.getCongestionLevel());
        assertEquals(30.0, td.getAverageSpeedKmh(), 0.001);
        assertEquals(15.0, td.getExpectedTravelTimeMinutes(), 0.001);
        assertEquals(time, td.getTimestamp());
    }
    
    // Congestion Level Tests
    
    @Test
    public void testCongestionLevel_CLEAR() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.CLEAR);
        assertEquals(TrafficData.CongestionLevel.CLEAR, 
                     trafficData.getCongestionLevel());
    }
    
    @Test
    public void testCongestionLevel_AllValues() {
        TrafficData.CongestionLevel[] levels = TrafficData.CongestionLevel.values();
        assertEquals(5, levels.length);
        
        // Verify all enum values exist
        assertNotNull(TrafficData.CongestionLevel.CLEAR);
        assertNotNull(TrafficData.CongestionLevel.LIGHT);
        assertNotNull(TrafficData.CongestionLevel.MODERATE);
        assertNotNull(TrafficData.CongestionLevel.HEAVY);
        assertNotNull(TrafficData.CongestionLevel.SEVERE);
    }
    
    // Data Freshness Tests
    
    @Test
    public void testIsRecent_True() {
        assertTrue("Newly created data should be recent", trafficData.isRecent());
    }
    
    @Test
    public void testIsRecent_False() {
        trafficData.setTimestamp(LocalDateTime.now().minusMinutes(10));
        assertFalse("10-minute old data should not be recent", 
                    trafficData.isRecent());
    }
    
    @Test
    public void testIsRecent_Boundary() {
        trafficData.setTimestamp(LocalDateTime.now().minusMinutes(5));
        assertFalse("Exactly 5 minutes old should not be recent", 
                    trafficData.isRecent());
        
        trafficData.setTimestamp(LocalDateTime.now().minusMinutes(4));
        assertTrue("4 minutes old should be recent", trafficData.isRecent());
    }
    
    @Test
    public void testIsStale_True() {
        trafficData.setTimestamp(LocalDateTime.now().minusMinutes(20));
        assertTrue("20-minute old data should be stale", trafficData.isStale());
    }
    
    @Test
    public void testIsStale_False() {
        trafficData.setTimestamp(LocalDateTime.now().minusMinutes(10));
        assertFalse("10-minute old data should not be stale", 
                    trafficData.isStale());
    }
    
    @Test
    public void testIsStale_NullTimestamp() {
        trafficData.setTimestamp(null);
        assertTrue("Null timestamp should be considered stale", 
                   trafficData.isStale());
    }
    
    // Traffic Condition Tests
    
    @Test
    public void testIsFavorable_CLEAR() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.CLEAR);
        assertTrue(trafficData.isFavorable());
    }
    
    @Test
    public void testIsFavorable_LIGHT() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.LIGHT);
        assertTrue(trafficData.isFavorable());
    }
    
    @Test
    public void testIsFavorable_MODERATE() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.MODERATE);
        assertFalse(trafficData.isFavorable());
    }
    
    @Test
    public void testIsPoorConditions_HEAVY() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.HEAVY);
        assertTrue(trafficData.isPoorConditions());
    }
    
    @Test
    public void testIsPoorConditions_SEVERE() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.SEVERE);
        assertTrue(trafficData.isPoorConditions());
    }
    
    @Test
    public void testIsPoorConditions_MODERATE() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.MODERATE);
        assertFalse(trafficData.isPoorConditions());
    }
    
    // Numeric Conversion Tests
    
    @Test
    public void testGetCongestionAsNumeric_CLEAR() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.CLEAR);
        assertEquals(0.0, trafficData.getCongestionAsNumeric(), 0.001);
    }
    
    @Test
    public void testGetCongestionAsNumeric_LIGHT() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.LIGHT);
        assertEquals(0.25, trafficData.getCongestionAsNumeric(), 0.001);
    }
    
    @Test
    public void testGetCongestionAsNumeric_MODERATE() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.MODERATE);
        assertEquals(0.5, trafficData.getCongestionAsNumeric(), 0.001);
    }
    
    @Test
    public void testGetCongestionAsNumeric_HEAVY() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.HEAVY);
        assertEquals(0.75, trafficData.getCongestionAsNumeric(), 0.001);
    }
    
    @Test
    public void testGetCongestionAsNumeric_SEVERE() {
        trafficData.setCongestionLevel(TrafficData.CongestionLevel.SEVERE);
        assertEquals(1.0, trafficData.getCongestionAsNumeric(), 0.001);
    }
    
    // Time Tracking Tests
    
    @Test
    public void testGetMinutesSinceRecorded() {
        trafficData.setTimestamp(LocalDateTime.now().minusMinutes(10));
        long minutes = trafficData.getMinutesSinceRecorded();
        assertTrue("Should be approximately 10 minutes", minutes >= 9 && minutes <= 11);
    }
    
    @Test
    public void testGetMinutesSinceRecorded_NullTimestamp() {
        trafficData.setTimestamp(null);
        assertEquals(-1, trafficData.getMinutesSinceRecorded());
    }
    
    @Test
    public void testGetFormattedTimestamp() {
        String formatted = trafficData.getFormattedTimestamp();
        assertNotNull(formatted);
        assertTrue(formatted.contains(":"));
        assertTrue(formatted.contains("-"));
    }
    
    @Test
    public void testGetFormattedTimestamp_Null() {
        trafficData.setTimestamp(null);
        assertEquals("N/A", trafficData.getFormattedTimestamp());
    }
    
    // Status Message Test
    
    @Test
    public void testGetTrafficStatusMessage() {
        String message = trafficData.getTrafficStatusMessage();
        assertNotNull(message);
        assertTrue(message.contains("PIE Expressway"));
        assertTrue(message.contains("moderate"));
        assertTrue(message.contains("45"));
    }
    
    @Test
    public void testGetTrafficStatusMessage_NoRoadSegment() {
        trafficData.setRoadSegment(null);
        String message = trafficData.getTrafficStatusMessage();
        assertTrue(message.contains("this segment"));
    }
    
    // Equals and HashCode Tests
    
    @Test
    public void testEquals_SameId() {
        TrafficData td2 = new TrafficData("TD001", location, 
            TrafficData.CongestionLevel.CLEAR, 60.0);
        assertTrue(trafficData.equals(td2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        TrafficData td2 = new TrafficData("TD002", location, 
            TrafficData.CongestionLevel.MODERATE, 45.0);
        assertFalse(trafficData.equals(td2));
    }
    
    @Test
    public void testEquals_Null() {
        assertFalse(trafficData.equals(null));
    }
    
    @Test
    public void testHashCode_SameId() {
        TrafficData td2 = new TrafficData("TD001", location, 
            TrafficData.CongestionLevel.CLEAR, 60.0);
        assertEquals(trafficData.hashCode(), td2.hashCode());
    }
    
    // toString Test
    
    @Test
    public void testToString() {
        String result = trafficData.toString();
        assertNotNull(result);
        assertTrue(result.contains("TD001"));
        assertTrue(result.contains("MODERATE"));
        assertTrue(result.contains("45"));
    }
    
    // Edge Cases
    
    @Test
    public void testNullDataId() {
        TrafficData td = new TrafficData(null, location, 
            TrafficData.CongestionLevel.CLEAR, 50.0);
        assertNull(td.getDataId());
    }
    
    @Test
    public void testNullLocation() {
        TrafficData td = new TrafficData("TD001", null, 
            TrafficData.CongestionLevel.CLEAR, 50.0);
        assertNull(td.getLocation());
    }
    
    @Test
    public void testZeroSpeed() {
        trafficData.setAverageSpeedKmh(0.0);
        assertEquals(0.0, trafficData.getAverageSpeedKmh(), 0.001);
    }
    
    @Test
    public void testNegativeSpeed() {
        trafficData.setAverageSpeedKmh(-10.0);
        assertEquals(-10.0, trafficData.getAverageSpeedKmh(), 0.001);
    }
    
    @Test
    public void testHighSpeed() {
        trafficData.setAverageSpeedKmh(150.0);
        assertEquals(150.0, trafficData.getAverageSpeedKmh(), 0.001);
    }
}