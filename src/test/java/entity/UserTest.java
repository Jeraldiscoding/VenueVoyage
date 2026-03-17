package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;

/**
 * JUnit test cases for User entity class.
 * 
 * @author [David Memarnishvili]
 */
public class UserTest {
    
    private User user;
    private Location userLocation;
    private Event event;
    
    @Before
    public void setUp() {
        user = new User("U001", "john_doe", "john@example.com");
        userLocation = new Location(1.2800, 103.8500);
        user.setCurrentLocation(userLocation);
        
        Location venueLocation = new Location(1.2897, 103.8503);
        Venue venue = new Venue("V001", "Stadium", "Address", venueLocation);
        event = new Event("E001", "Concert", venue, LocalDateTime.now().plusDays(1));
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        User u = new User();
        assertNotNull(u);
        assertNotNull(u.getNotificationPreferences());
        assertNotNull(u.getSubscribedEventIds());
    }
    
    @Test
    public void testConstructorWithParameters() {
        assertEquals("U001", user.getUserId());
        assertEquals("john_doe", user.getUsername());
        assertEquals("john@example.com", user.getEmail());
    }
    
    // Subscription Tests
    
    @Test
    public void testSubscribeToEvent() {
        assertTrue("Should subscribe successfully", user.subscribeToEvent("E001"));
        assertTrue("Should be subscribed", user.isSubscribedToEvent("E001"));
        assertEquals(1, user.getSubscriptionCount());
    }
    
    @Test
    public void testSubscribeToEvent_Duplicate() {
        user.subscribeToEvent("E001");
        assertFalse("Should not add duplicate", user.subscribeToEvent("E001"));
        assertEquals(1, user.getSubscriptionCount());
    }
    
    @Test
    public void testUnsubscribeFromEvent() {
        user.subscribeToEvent("E001");
        assertTrue("Should unsubscribe successfully", user.unsubscribeFromEvent("E001"));
        assertFalse("Should not be subscribed", user.isSubscribedToEvent("E001"));
    }
    
    @Test
    public void testUnsubscribeFromEvent_NotSubscribed() {
        assertFalse("Should return false", user.unsubscribeFromEvent("E999"));
    }
    
    @Test
    public void testIsSubscribedToEvent() {
        assertFalse(user.isSubscribedToEvent("E001"));
        user.subscribeToEvent("E001");
        assertTrue(user.isSubscribedToEvent("E001"));
    }
    
    @Test
    public void testGetSubscriptionCount() {
        assertEquals(0, user.getSubscriptionCount());
        user.subscribeToEvent("E001");
        user.subscribeToEvent("E002");
        assertEquals(2, user.getSubscriptionCount());
    }
    
    // Notification Preference Tests
    
    @Test
    public void testAddNotificationPreference() {
        NotificationPreference pref = new NotificationPreference("NP001", "U001", "TRAFFIC", true);
        user.addNotificationPreference(pref);
        assertTrue(user.getNotificationPreferences().contains(pref));
    }
    
    @Test
    public void testRemoveNotificationPreference() {
        NotificationPreference pref = new NotificationPreference("NP001", "U001", "TRAFFIC", true);
        user.addNotificationPreference(pref);
        assertTrue(user.removeNotificationPreference(pref));
        assertFalse(user.getNotificationPreferences().contains(pref));
    }
    
    // Location Tests
    
    @Test
    public void testHasLocationSet_True() {
        assertTrue(user.hasLocationSet());
    }
    
    @Test
    public void testHasLocationSet_False() {
        User u = new User("U002", "test", "test@example.com");
        assertFalse(u.hasLocationSet());
    }
    
    @Test
    public void testDistanceToEvent() {
        double distance = user.distanceToEvent(event);
        assertTrue("Distance should be positive", distance > 0);
        assertTrue("Distance should be reasonable", distance < 5.0);
    }
    
    @Test
    public void testDistanceToEvent_NoLocation() {
        User u = new User("U002", "test", "test@example.com");
        assertEquals(-1, u.distanceToEvent(event), 0.001);
    }
    
    @Test
    public void testDistanceToEvent_NullEvent() {
        assertEquals(-1, user.distanceToEvent(null), 0.001);
    }
    
    // Profile Update Tests
    
    @Test
    public void testUpdateProfile() {
        user.updateProfile("new_username", "new@example.com");
        assertEquals("new_username", user.getUsername());
        assertEquals("new@example.com", user.getEmail());
    }
    
    @Test
    public void testUpdateProfile_NullValues() {
        String originalUsername = user.getUsername();
        String originalEmail = user.getEmail();
        user.updateProfile(null, null);
        assertEquals(originalUsername, user.getUsername());
        assertEquals(originalEmail, user.getEmail());
    }
    
    @Test
    public void testUpdateProfile_EmptyValues() {
        String originalUsername = user.getUsername();
        String originalEmail = user.getEmail();
        user.updateProfile("", "");
        assertEquals(originalUsername, user.getUsername());
        assertEquals(originalEmail, user.getEmail());
    }
    
    // Equals and HashCode Tests
    
    @Test
    public void testEquals_SameId() {
        User u2 = new User("U001", "different", "different@example.com");
        assertTrue(user.equals(u2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        User u2 = new User("U002", "john_doe", "john@example.com");
        assertFalse(user.equals(u2));
    }
    
    @Test
    public void testHashCode_SameId() {
        User u2 = new User("U001", "different", "different@example.com");
        assertEquals(user.hashCode(), u2.hashCode());
    }
    
    // toString Test
    
    @Test
    public void testToString() {
        String result = user.toString();
        assertTrue(result.contains("U001"));
        assertTrue(result.contains("john_doe"));
    }
    
    // Defensive Copying Tests
    
    @Test
    public void testGetSubscribedEventIds_DefensiveCopy() {
        user.subscribeToEvent("E001");
        user.getSubscribedEventIds().add("HACKED");
        assertFalse(user.isSubscribedToEvent("HACKED"));
    }
    
    @Test
    public void testGetNotificationPreferences_DefensiveCopy() {
        NotificationPreference pref = new NotificationPreference("NP001", "U001", "TRAFFIC", true);
        user.getNotificationPreferences().add(pref);
        assertFalse(user.getNotificationPreferences().contains(pref));
    }
}