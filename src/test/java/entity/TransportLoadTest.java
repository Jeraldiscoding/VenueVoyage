package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit test cases for TransportLoad entity class.
 * Tests passenger load tracking, crowding levels, and recommendations.
 * 
 * @author [David Memarnishvili]
 */
public class TransportLoadTest {
    
    private TransportLoad load;
    private Location location;
    
    @Before
    public void setUp() {
        location = new Location(1.2897, 103.8503);
        load = new TransportLoad("TL001", "NS1", 
            TransportLoad.VehicleType.MRT, 0.75);
        load.setStationName("Jurong East");
        load.setLocation(location);
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        TransportLoad tl = new TransportLoad();
        assertNotNull(tl);
        assertNotNull(tl.getTimestamp());
    }
    
    @Test
    public void testConstructorWithEssentialParameters() {
        assertEquals("TL001", load.getLoadId());
        assertEquals("NS1", load.getStationId());
        assertEquals(TransportLoad.VehicleType.MRT, load.getVehicleType());
        assertEquals(0.75, load.getLoadPercentage(), 0.001);
        assertEquals(TransportLoad.LoadLevel.HIGH, load.getLoadLevel());
    }
    
    @Test
    public void testFullConstructor() {
        TransportLoad tl = new TransportLoad("TL002", "EW1", "Pasir Ris", 
            location, TransportLoad.VehicleType.BUS, 0.5, 50, 100);
        
        assertEquals("TL002", tl.getLoadId());
        assertEquals("EW1", tl.getStationId());
        assertEquals("Pasir Ris", tl.getStationName());
        assertEquals(location, tl.getLocation());
        assertEquals(TransportLoad.VehicleType.BUS, tl.getVehicleType());
        assertEquals(0.5, tl.getLoadPercentage(), 0.001);
        assertEquals(50, tl.getEstimatedPassengers());
        assertEquals(100, tl.getVehicleCapacity());
    }
    
    // Load Level Calculation Tests
    
    @Test
    public void testLoadLevel_LOW() {
        load.setLoadPercentage(0.2);
        assertEquals(TransportLoad.LoadLevel.LOW, load.getLoadLevel());
    }
    
    @Test
    public void testLoadLevel_MODERATE() {
        load.setLoadPercentage(0.5);
        assertEquals(TransportLoad.LoadLevel.MODERATE, load.getLoadLevel());
    }
    
    @Test
    public void testLoadLevel_HIGH() {
        load.setLoadPercentage(0.75);
        assertEquals(TransportLoad.LoadLevel.HIGH, load.getLoadLevel());
    }
    
    @Test
    public void testLoadLevel_FULL() {
        load.setLoadPercentage(0.95);
        assertEquals(TransportLoad.LoadLevel.FULL, load.getLoadLevel());
    }
    
    @Test
    public void testLoadLevel_BoundaryLow() {
        load.setLoadPercentage(0.29);
        assertEquals(TransportLoad.LoadLevel.LOW, load.getLoadLevel());
        
        load.setLoadPercentage(0.3);
        assertEquals(TransportLoad.LoadLevel.MODERATE, load.getLoadLevel());
    }
    
    @Test
    public void testLoadLevel_BoundaryModerate() {
        load.setLoadPercentage(0.59);
        assertEquals(TransportLoad.LoadLevel.MODERATE, load.getLoadLevel());
        
        load.setLoadPercentage(0.6);
        assertEquals(TransportLoad.LoadLevel.HIGH, load.getLoadLevel());
    }
    
    @Test
    public void testLoadLevel_BoundaryHigh() {
        load.setLoadPercentage(0.89);
        assertEquals(TransportLoad.LoadLevel.HIGH, load.getLoadLevel());
        
        load.setLoadPercentage(0.9);
        assertEquals(TransportLoad.LoadLevel.FULL, load.getLoadLevel());
    }
    
    // Crowding Tests
    
    @Test
    public void testIsCrowded_HIGH() {
        load.setLoadPercentage(0.75);
        assertTrue(load.isCrowded());
    }
    
    @Test
    public void testIsCrowded_FULL() {
        load.setLoadPercentage(0.95);
        assertTrue(load.isCrowded());
    }
    
    @Test
    public void testIsCrowded_MODERATE() {
        load.setLoadPercentage(0.5);
        assertFalse(load.isCrowded());
    }
    
    @Test
    public void testIsCrowded_LOW() {
        load.setLoadPercentage(0.2);
        assertFalse(load.isCrowded());
    }
    
    @Test
    public void testHasAvailableSpace_LOW() {
        load.setLoadPercentage(0.2);
        assertTrue(load.hasAvailableSpace());
    }
    
    @Test
    public void testHasAvailableSpace_MODERATE() {
        load.setLoadPercentage(0.5);
        assertTrue(load.hasAvailableSpace());
    }
    
    @Test
    public void testHasAvailableSpace_HIGH() {
        load.setLoadPercentage(0.75);
        assertFalse(load.hasAvailableSpace());
    }
    
    // Percentage Tests
    
    @Test
    public void testGetLoadPercentageAsInt() {
        load.setLoadPercentage(0.75);
        assertEquals(75, load.getLoadPercentageAsInt());
    }
    
    @Test
    public void testGetLoadPercentageAsInt_Various() {
        load.setLoadPercentage(0.0);
        assertEquals(0, load.getLoadPercentageAsInt());
        
        load.setLoadPercentage(0.5);
        assertEquals(50, load.getLoadPercentageAsInt());
        
        load.setLoadPercentage(1.0);
        assertEquals(100, load.getLoadPercentageAsInt());
    }
    
    // Capacity Tests
    
    @Test
    public void testGetRemainingCapacity() {
        load.setVehicleCapacity(100);
        load.setEstimatedPassengers(75);
        assertEquals(25, load.getRemainingCapacity());
    }
    
    @Test
    public void testGetRemainingCapacity_Full() {
        load.setVehicleCapacity(100);
        load.setEstimatedPassengers(100);
        assertEquals(0, load.getRemainingCapacity());
    }
    
    @Test
    public void testGetRemainingCapacity_Overfull() {
        load.setVehicleCapacity(100);
        load.setEstimatedPassengers(110);
        assertEquals(-10, load.getRemainingCapacity());
    }
    
    // Recommendation Tests
    
    @Test
    public void testIsRecommended_LOW() {
        load.setLoadPercentage(0.2);
        assertTrue(load.isRecommended());
    }
    
    @Test
    public void testIsRecommended_MODERATE() {
        load.setLoadPercentage(0.5);
        assertTrue(load.isRecommended());
    }
    
    @Test
    public void testIsRecommended_HIGH() {
        load.setLoadPercentage(0.75);
        assertTrue(load.isRecommended());
    }
    
    @Test
    public void testIsRecommended_Boundary() {
        load.setLoadPercentage(0.8);
        assertFalse(load.isRecommended());
    }
    
    @Test
    public void testIsRecommended_FULL() {
        load.setLoadPercentage(0.95);
        assertFalse(load.isRecommended());
    }
    
    // Status Message Tests
    
    @Test
    public void testGetLoadStatusMessage_LOW() {
        load.setLoadPercentage(0.2);
        String message = load.getLoadStatusMessage();
        assertNotNull(message);
        assertTrue(message.contains("MRT"));
        assertTrue(message.contains("Jurong East"));
        assertTrue(message.contains("plenty of space"));
    }
    
    @Test
    public void testGetLoadStatusMessage_MODERATE() {
        load.setLoadPercentage(0.5);
        String message = load.getLoadStatusMessage();
        assertTrue(message.contains("moderately crowded"));
    }
    
    @Test
    public void testGetLoadStatusMessage_HIGH() {
        load.setLoadPercentage(0.75);
        String message = load.getLoadStatusMessage();
        assertTrue(message.contains("very crowded"));
    }
    
    @Test
    public void testGetLoadStatusMessage_FULL() {
        load.setLoadPercentage(0.95);
        String message = load.getLoadStatusMessage();
        assertTrue(message.contains("full capacity"));
    }
    
    @Test
    public void testGetLoadStatusMessage_NoStationName() {
        load.setStationName(null);
        String message = load.getLoadStatusMessage();
        assertTrue(message.contains("NS1"));
    }
    
    // Data Freshness Tests
    
    @Test
    public void testIsRecent_True() {
        assertTrue(load.isRecent());
    }
    
    @Test
    public void testIsRecent_False() {
        load.setTimestamp(java.time.LocalDateTime.now().minusMinutes(10));
        assertFalse(load.isRecent());
    }
    
    // Time Formatting Tests
    
    @Test
    public void testGetFormattedTimestamp() {
        String formatted = load.getFormattedTimestamp();
        assertNotNull(formatted);
        assertTrue(formatted.contains(":"));
    }
    
    @Test
    public void testGetFormattedTimestamp_Null() {
        load.setTimestamp(null);
        assertEquals("N/A", load.getFormattedTimestamp());
    }
    
    // Vehicle Type Tests
    
    @Test
    public void testVehicleType_MRT() {
        load.setVehicleType(TransportLoad.VehicleType.MRT);
        assertEquals(TransportLoad.VehicleType.MRT, load.getVehicleType());
    }
    
    @Test
    public void testVehicleType_BUS() {
        load.setVehicleType(TransportLoad.VehicleType.BUS);
        assertEquals(TransportLoad.VehicleType.BUS, load.getVehicleType());
    }
    
    @Test
    public void testVehicleType_TAXI() {
        load.setVehicleType(TransportLoad.VehicleType.TAXI);
        assertEquals(TransportLoad.VehicleType.TAXI, load.getVehicleType());
    }
    
    @Test
    public void testVehicleType_AllValues() {
        TransportLoad.VehicleType[] types = TransportLoad.VehicleType.values();
        assertEquals(3, types.length);
    }
    
    // Equals and HashCode Tests
    
    @Test
    public void testEquals_SameId() {
        TransportLoad tl2 = new TransportLoad("TL001", "EW1", 
            TransportLoad.VehicleType.BUS, 0.5);
        assertTrue(load.equals(tl2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        TransportLoad tl2 = new TransportLoad("TL002", "NS1", 
            TransportLoad.VehicleType.MRT, 0.75);
        assertFalse(load.equals(tl2));
    }
    
    @Test
    public void testEquals_Null() {
        assertFalse(load.equals(null));
    }
    
    @Test
    public void testHashCode_SameId() {
        TransportLoad tl2 = new TransportLoad("TL001", "EW1", 
            TransportLoad.VehicleType.BUS, 0.5);
        assertEquals(load.hashCode(), tl2.hashCode());
    }
    
    // toString Test
    
    @Test
    public void testToString() {
        String result = load.toString();
        assertNotNull(result);
        assertTrue(result.contains("NS1"));
        assertTrue(result.contains("Jurong East"));
        assertTrue(result.contains("MRT"));
        assertTrue(result.contains("HIGH"));
        assertTrue(result.contains("75"));
    }
    
    // Edge Cases
    
    @Test
    public void testNullLoadId() {
        TransportLoad tl = new TransportLoad(null, "NS1", 
            TransportLoad.VehicleType.MRT, 0.5);
        assertNull(tl.getLoadId());
    }
    
    @Test
    public void testNullStationId() {
        TransportLoad tl = new TransportLoad("TL001", null, 
            TransportLoad.VehicleType.MRT, 0.5);
        assertNull(tl.getStationId());
    }
    
    @Test
    public void testZeroLoadPercentage() {
        load.setLoadPercentage(0.0);
        assertEquals(TransportLoad.LoadLevel.LOW, load.getLoadLevel());
    }
    
    @Test
    public void testFullLoadPercentage() {
        load.setLoadPercentage(1.0);
        assertEquals(TransportLoad.LoadLevel.FULL, load.getLoadLevel());
    }
    
    @Test
    public void testExcessLoadPercentage() {
        load.setLoadPercentage(1.5);
        assertEquals(TransportLoad.LoadLevel.FULL, load.getLoadLevel());
    }
    
    @Test
    public void testNegativeCapacity() {
        load.setVehicleCapacity(-10);
        assertEquals(-10, load.getVehicleCapacity());
    }
    
    @Test
    public void testZeroCapacity() {
        load.setVehicleCapacity(0);
        load.setEstimatedPassengers(0);
        assertEquals(0, load.getRemainingCapacity());
    }
}