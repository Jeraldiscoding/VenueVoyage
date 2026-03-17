package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;

/**
 * JUnit test cases for Event entity class.
 * Tests event timing, crowd levels, and status checks.
 * 
 * @author [David Memarnishvili]
 */
public class EventTest {
    
    private Event upcomingEvent;
    private Event pastEvent;
    private Event ongoingEvent;
    private Venue venue;
    
    @Before
    public void setUp() {
        Location location = new Location(1.2897, 103.8503);
        venue = new Venue("V001", "Singapore Indoor Stadium", "Address", location);
        
        // Upcoming event (7 days from now)
        upcomingEvent = new Event("E001", "Rock Concert", venue, 
                                 LocalDateTime.now().plusDays(7));
        upcomingEvent.setCapacity(10000);
        upcomingEvent.setExpectedCrowdLevel(0.9);
        upcomingEvent.setEventType("Concert");
        
        // Past event
        pastEvent = new Event("E002", "Past Event", venue, 
                             LocalDateTime.now().minusDays(1));
        pastEvent.setEndDateTime(LocalDateTime.now().minusHours(20));
        
        // Ongoing event
        ongoingEvent = new Event("E003", "Ongoing Event", venue, 
                                LocalDateTime.now().minusHours(1));
        ongoingEvent.setEndDateTime(LocalDateTime.now().plusHours(2));
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        Event event = new Event();
        assertNotNull("Event should be created", event);
        assertEquals("Default status should be SCHEDULED", "SCHEDULED", event.getStatus());
    }
    
    @Test
    public void testConstructorWithEssentialParameters() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 12, 15, 19, 0);
        Event event = new Event("E004", "Test Event", venue, dateTime);
        
        assertEquals("E004", event.getEventId());
        assertEquals("Test Event", event.getName());
        assertEquals(venue, event.getVenue());
        assertEquals(dateTime, event.getDateTime());
        assertEquals("SCHEDULED", event.getStatus());
    }
    
    // Getter and Setter Tests
    
    @Test
    public void testGettersAndSetters() {
        upcomingEvent.setEventId("E999");
        upcomingEvent.setName("Updated Concert");
        upcomingEvent.setDescription("Amazing show");
        upcomingEvent.setCapacity(15000);
        upcomingEvent.setExpectedCrowdLevel(0.95);
        upcomingEvent.setStatus("CONFIRMED");
        upcomingEvent.setEventType("Music");
        
        assertEquals("E999", upcomingEvent.getEventId());
        assertEquals("Updated Concert", upcomingEvent.getName());
        assertEquals("Amazing show", upcomingEvent.getDescription());
        assertEquals(15000, upcomingEvent.getCapacity());
        assertEquals(0.95, upcomingEvent.getExpectedCrowdLevel(), 0.001);
        assertEquals("CONFIRMED", upcomingEvent.getStatus());
        assertEquals("Music", upcomingEvent.getEventType());
    }
    
    // Event Timing Tests
    
    @Test
    public void testIsUpcoming_True() {
        assertTrue("Event in future should be upcoming", upcomingEvent.isUpcoming());
    }
    
    @Test
    public void testIsUpcoming_False() {
        assertFalse("Past event should not be upcoming", pastEvent.isUpcoming());
    }
    
    @Test
    public void testIsOngoing_True() {
        assertTrue("Event happening now should be ongoing", ongoingEvent.isOngoing());
    }
    
    @Test
    public void testIsOngoing_False_Future() {
        assertFalse("Future event should not be ongoing", upcomingEvent.isOngoing());
    }
    
    @Test
    public void testIsOngoing_False_Past() {
        assertFalse("Past event should not be ongoing", pastEvent.isOngoing());
    }
    
    @Test
    public void testHasEnded_True() {
        assertTrue("Past event should have ended", pastEvent.hasEnded());
    }
    
    @Test
    public void testHasEnded_False() {
        assertFalse("Upcoming event should not have ended", upcomingEvent.hasEnded());
        assertFalse("Ongoing event should not have ended", ongoingEvent.hasEnded());
    }
    
    @Test
    public void testIsToday() {
        Event todayEvent = new Event("E005", "Today Event", venue, LocalDateTime.now());
        assertTrue("Event today should return true", todayEvent.isToday());
        assertFalse("Future event should not be today", upcomingEvent.isToday());
    }
    
    @Test
    public void testHoursUntilEvent() {
        long hours = upcomingEvent.hoursUntilEvent();
        assertTrue("Should be approximately 168 hours (7 days)", hours > 160 && hours < 172);
    }
    
    @Test
    public void testHoursUntilEvent_Negative() {
        long hours = pastEvent.hoursUntilEvent();
        assertTrue("Past event should have negative hours", hours < 0);
    }
    
    // Crowd Level Tests
    
    @Test
    public void testHasHighCrowdExpectation_True() {
        upcomingEvent.setExpectedCrowdLevel(0.8);
        assertTrue("Crowd level > 0.7 should be high", 
                   upcomingEvent.hasHighCrowdExpectation());
    }
    
    @Test
    public void testHasHighCrowdExpectation_False() {
        upcomingEvent.setExpectedCrowdLevel(0.5);
        assertFalse("Crowd level <= 0.7 should not be high", 
                    upcomingEvent.hasHighCrowdExpectation());
    }
    
    @Test
    public void testHasHighCrowdExpectation_Boundary() {
        upcomingEvent.setExpectedCrowdLevel(0.7);
        assertFalse("Exactly 0.7 should not be high", 
                    upcomingEvent.hasHighCrowdExpectation());
        
        upcomingEvent.setExpectedCrowdLevel(0.71);
        assertTrue("0.71 should be high", upcomingEvent.hasHighCrowdExpectation());
    }
    
    // Location Tests
    
    @Test
    public void testGetEventLocation() {
        Location loc = upcomingEvent.getEventLocation();
        assertNotNull("Should return venue location", loc);
        assertEquals(venue.getCoordinates(), loc);
    }
    
    @Test
    public void testGetEventLocation_NullVenue() {
        Event event = new Event();
        assertNull("Should return null when venue not set", event.getEventLocation());
    }
    
    // Formatted DateTime Tests
    
    @Test
    public void testGetFormattedDateTime() {
        String formatted = upcomingEvent.getFormattedDateTime();
        assertNotNull("Formatted date should not be null", formatted);
        assertTrue("Should contain year", formatted.contains("20")); // 20xx
        assertTrue("Should contain date separator", formatted.contains("-"));
        assertTrue("Should contain time separator", formatted.contains(":"));
    }
    
    @Test
    public void testGetFormattedDateTime_Null() {
        Event event = new Event();
        assertEquals("Should return N/A for null date", "N/A", 
                     event.getFormattedDateTime());
    }
    
    // Equals and HashCode Tests
    
    @Test
    public void testEquals_SameId() {
        Event event2 = new Event("E001", "Different Name", venue, LocalDateTime.now());
        assertTrue("Events with same ID should be equal", 
                   upcomingEvent.equals(event2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        assertFalse("Events with different IDs should not be equal", 
                    upcomingEvent.equals(pastEvent));
    }
    
    @Test
    public void testEquals_Null() {
        assertFalse("Event should not equal null", upcomingEvent.equals(null));
    }
    
    @Test
    public void testEquals_SameObject() {
        assertTrue("Event should equal itself", upcomingEvent.equals(upcomingEvent));
    }
    
    @Test
    public void testHashCode_SameId() {
        Event event2 = new Event("E001", "Different Name", venue, LocalDateTime.now());
        assertEquals("Same ID should have same hashCode", 
                     upcomingEvent.hashCode(), event2.hashCode());
    }
    
    // toString Test
    
    @Test
    public void testToString() {
        String result = upcomingEvent.toString();
        assertNotNull("toString should not return null", result);
        assertTrue("Should contain event ID", result.contains("E001"));
        assertTrue("Should contain name", result.contains("Rock Concert"));
        assertTrue("Should contain status", result.contains("SCHEDULED"));
    }
    
    // Edge Cases
    
    @Test
    public void testNullEventId() {
        Event event = new Event(null, "Test", venue, LocalDateTime.now());
        assertNull(event.getEventId());
    }
    
    @Test
    public void testNullDateTime() {
        Event event = new Event("E001", "Test", venue, null);
        assertNull(event.getDateTime());
        assertFalse("Null datetime should not be upcoming", event.isUpcoming());
    }
    
    @Test
    public void testZeroCapacity() {
        upcomingEvent.setCapacity(0);
        assertEquals(0, upcomingEvent.getCapacity());
    }
    
    @Test
    public void testNegativeCapacity() {
        upcomingEvent.setCapacity(-100);
        assertEquals(-100, upcomingEvent.getCapacity());
    }
    
    @Test
    public void testCrowdLevelBoundaries() {
        upcomingEvent.setExpectedCrowdLevel(0.0);
        assertEquals(0.0, upcomingEvent.getExpectedCrowdLevel(), 0.001);
        
        upcomingEvent.setExpectedCrowdLevel(1.0);
        assertEquals(1.0, upcomingEvent.getExpectedCrowdLevel(), 0.001);
        
        upcomingEvent.setExpectedCrowdLevel(1.5);
        assertEquals(1.5, upcomingEvent.getExpectedCrowdLevel(), 0.001);
    }
    
    // Integration Tests
    
    @Test
    public void testEventLifecycle() {
        LocalDateTime now = LocalDateTime.now();
        Event event = new Event("E100", "Lifecycle Test", venue, now.plusHours(2));
        event.setEndDateTime(now.plusHours(5));
        
        // Should be upcoming
        assertTrue("Should be upcoming", event.isUpcoming());
        assertFalse("Should not be ongoing", event.isOngoing());
        assertFalse("Should not have ended", event.hasEnded());
        
        // Simulate event starting
        event.setDateTime(now.minusMinutes(30));
        assertFalse("Should not be upcoming", event.isUpcoming());
        assertTrue("Should be ongoing", event.isOngoing());
        assertFalse("Should not have ended", event.hasEnded());
        
        // Simulate event ending
        event.setEndDateTime(now.minusMinutes(10));
        assertFalse("Should not be upcoming", event.isUpcoming());
        assertFalse("Should not be ongoing", event.isOngoing());
        assertTrue("Should have ended", event.hasEnded());
    }
}