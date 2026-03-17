package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit test cases for CarPark entity class.
 * 
 * @author [David Memarnishvili]
 */
public class CarParkTest {
    
    private CarPark carpark;
    private Location location;
    
    @Before
    public void setUp() {
        location = new Location(1.2897, 103.8503);
        carpark = new CarPark("CP001", "Main Carpark", location, 200, 45);
    }
    
    @Test
    public void testConstructor() {
        assertEquals("CP001", carpark.getCarparkId());
        assertEquals("Main Carpark", carpark.getCarparkName());
        assertEquals(200, carpark.getTotalLots());
        assertEquals(45, carpark.getAvailableLots());
    }
    
    @Test
    public void testHasAvailableParking_True() {
        assertTrue(carpark.hasAvailableParking());
    }
    
    @Test
    public void testHasAvailableParking_False() {
        carpark.setAvailableLots(0);
        assertFalse(carpark.hasAvailableParking());
    }
    
    @Test
    public void testIsNearlyFull_True() {
        carpark.setAvailableLots(15); // 92.5% occupied
        assertTrue(carpark.isNearlyFull());
    }
    
    @Test
    public void testIsNearlyFull_False() {
        carpark.setAvailableLots(50); // 75% occupied
        assertFalse(carpark.isNearlyFull());
    }
    
    @Test
    public void testIsFull() {
        carpark.setAvailableLots(0);
        assertTrue(carpark.isFull());
        
        carpark.setAvailableLots(1);
        assertFalse(carpark.isFull());
    }
    
    @Test
    public void testGetOccupancyRate() {
        assertEquals(0.775, carpark.getOccupancyRate(), 0.001); // (200-45)/200
    }
    
    @Test
    public void testGetOccupancyPercentage() {
        assertEquals(77, carpark.getOccupancyPercentage()); // 77.5% rounds to 77
    }
    
    @Test
    public void testGetAvailabilityPercentage() {
        assertEquals(22, carpark.getAvailabilityPercentage()); // 22.5% rounds to 22
    }
    
    @Test
    public void testUpdateAvailability() {
        carpark.updateAvailability(100);
        assertEquals(100, carpark.getAvailableLots());
    }
    
    @Test
    public void testUpdateAvailability_Negative() {
        carpark.updateAvailability(-10);
        assertEquals(0, carpark.getAvailableLots()); // Should clamp to 0
    }
    
    @Test
    public void testUpdateAvailability_ExceedsTotal() {
        carpark.updateAvailability(300);
        assertEquals(200, carpark.getAvailableLots()); // Should clamp to total
    }
    
    @Test
    public void testParkCar() {
        int before = carpark.getAvailableLots();
        assertTrue(carpark.parkCar());
        assertEquals(before - 1, carpark.getAvailableLots());
    }
    
    @Test
    public void testParkCar_WhenFull() {
        carpark.setAvailableLots(0);
        assertFalse(carpark.parkCar());
    }
    
    @Test
    public void testLeaveCar() {
        int before = carpark.getAvailableLots();
        assertTrue(carpark.leaveCar());
        assertEquals(before + 1, carpark.getAvailableLots());
    }
    
    @Test
    public void testLeaveCar_AtCapacity() {
        carpark.setAvailableLots(200);
        assertFalse(carpark.leaveCar());
    }
    
    @Test
    public void testDistanceTo() {
        Location dest = new Location(1.2800, 103.8500);
        double distance = carpark.distanceTo(dest);
        assertTrue(distance > 0);
    }
    
    @Test
    public void testIsRecommended_True() {
        carpark.setAvailableLots(50); // 25% available
        assertTrue(carpark.isRecommended());
    }
    
    @Test
    public void testIsRecommended_False() {
        carpark.setAvailableLots(10); // 5% available
        assertFalse(carpark.isRecommended());
    }
    
    @Test
    public void testGetAvailabilityStatusMessage() {
        String msg = carpark.getAvailabilityStatusMessage();
        assertNotNull(msg);
        assertTrue(msg.contains("Main Carpark"));
    }
    
    @Test
    public void testEquals_SameId() {
        CarPark cp2 = new CarPark("CP001", "Different Name", location, 100, 50);
        assertTrue(carpark.equals(cp2));
    }
    
    @Test
    public void testHashCode_SameId() {
        CarPark cp2 = new CarPark("CP001", "Different Name", location, 100, 50);
        assertEquals(carpark.hashCode(), cp2.hashCode());
    }
}