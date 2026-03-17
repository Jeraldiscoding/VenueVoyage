package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit test cases for NotificationPreference entity class.
 * 
 * @author [David Memarnishvili]
 */
public class NotificationPreferenceTest {
    
    private NotificationPreference preference;
    
    @Before
    public void setUp() {
        preference = new NotificationPreference("NP001", "U001", "TRAFFIC", true);
    }
    
    // Constructor Tests
    
    @Test
    public void testDefaultConstructor() {
        NotificationPreference pref = new NotificationPreference();
        assertNotNull(pref);
        assertTrue("Default should be enabled", pref.isEnabled());
    }
    
    @Test
    public void testConstructorWithParameters() {
        assertEquals("NP001", preference.getPreferenceId());
        assertEquals("U001", preference.getUserId());
        assertEquals("TRAFFIC", preference.getNotificationType());
        assertTrue(preference.isEnabled());
    }
    
    @Test
    public void testConstructorWithDisabled() {
        NotificationPreference pref = new NotificationPreference("NP002", "U002", "PARKING", false);
        assertEquals("NP002", pref.getPreferenceId());
        assertEquals("U002", pref.getUserId());
        assertEquals("PARKING", pref.getNotificationType());
        assertFalse(pref.isEnabled());
    }
    
    // Getter and Setter Tests
    
    @Test
    public void testGetAndSetPreferenceId() {
        preference.setPreferenceId("NP002");
        assertEquals("NP002", preference.getPreferenceId());
    }
    
    @Test
    public void testGetAndSetUserId() {
        preference.setUserId("U002");
        assertEquals("U002", preference.getUserId());
    }
    
    @Test
    public void testGetAndSetNotificationType() {
        preference.setNotificationType("EVENT_UPDATE");
        assertEquals("EVENT_UPDATE", preference.getNotificationType());
    }
    
    @Test
    public void testGetAndSetEnabled_ToFalse() {
        preference.setEnabled(false);
        assertFalse(preference.isEnabled());
    }
    
    @Test
    public void testGetAndSetEnabled_ToTrue() {
        preference.setEnabled(false);
        preference.setEnabled(true);
        assertTrue(preference.isEnabled());
    }
    
    @Test
    public void testToggle_FromEnabledToDisabled() {
        assertTrue("Should start enabled", preference.isEnabled());
        preference.toggle();
        assertFalse("Should be disabled after toggle", preference.isEnabled());
    }
    
    @Test
    public void testToggle_FromDisabledToEnabled() {
        preference.setEnabled(false);
        assertFalse("Should be disabled", preference.isEnabled());
        preference.toggle();
        assertTrue("Should be enabled after toggle", preference.isEnabled());
    }
    
    @Test
    public void testToggle_MultipleTimes() {
        boolean initialState = preference.isEnabled();
        preference.toggle();
        preference.toggle();
        assertEquals("Should return to initial state after two toggles", 
                    initialState, preference.isEnabled());
    }
    
    @Test
    public void testEnable_WhenAlreadyEnabled() {
        preference.setEnabled(true);
        preference.enable();
        assertTrue("Should remain enabled", preference.isEnabled());
    }
    
    @Test
    public void testEnable_WhenDisabled() {
        preference.setEnabled(false);
        assertFalse("Should be disabled", preference.isEnabled());
        preference.enable();
        assertTrue("Should be enabled after enable()", preference.isEnabled());
    }
    
    @Test
    public void testDisable_WhenEnabled() {
        preference.setEnabled(true);
        assertTrue("Should be enabled", preference.isEnabled());
        preference.disable();
        assertFalse("Should be disabled after disable()", preference.isEnabled());
    }
    
    @Test
    public void testDisable_WhenAlreadyDisabled() {
        preference.setEnabled(false);
        preference.disable();
        assertFalse("Should remain disabled", preference.isEnabled());
    }
    
    // equals() and hashCode() Tests
    
    @Test
    public void testEquals_SameObject() {
        assertTrue("Same object should be equal", preference.equals(preference));
    }
    
    @Test
    public void testEquals_NullObject() {
        assertFalse("Should not equal null", preference.equals(null));
    }
    
    @Test
    public void testEquals_DifferentClass() {
        assertFalse("Should not equal different class", preference.equals("string"));
    }
    
    @Test
    public void testEquals_SameId() {
        NotificationPreference pref2 = new NotificationPreference("NP001", "U999", "PARKING", false);
        assertTrue("Same ID should be equal", preference.equals(pref2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        NotificationPreference pref2 = new NotificationPreference("NP002", "U001", "TRAFFIC", true);
        assertFalse("Different ID should not be equal", preference.equals(pref2));
    }
    
    @Test
    public void testEquals_BothNullIds() {
        NotificationPreference pref1 = new NotificationPreference();
        pref1.setPreferenceId(null);
        NotificationPreference pref2 = new NotificationPreference();
        pref2.setPreferenceId(null);
        assertTrue("Both null IDs should be equal", pref1.equals(pref2));
    }
    
    @Test
    public void testHashCode_SameId() {
        NotificationPreference pref2 = new NotificationPreference("NP001", "U999", "PARKING", false);
        assertEquals("Same ID should have same hash code", 
                    preference.hashCode(), pref2.hashCode());
    }
    
    @Test
    public void testHashCode_DifferentId() {
        NotificationPreference pref2 = new NotificationPreference("NP002", "U001", "TRAFFIC", true);
        assertNotEquals("Different ID should have different hash code", 
                       preference.hashCode(), pref2.hashCode());
    }
    
    @Test
    public void testHashCode_NullId() {
        preference.setPreferenceId(null);
        assertEquals(0, preference.hashCode());
    }
    
    // toString() Test
    
    @Test
    public void testToString() {
        String result = preference.toString();
        assertNotNull(result);
        assertTrue("Should contain preference ID", result.contains("NP001"));
        assertTrue("Should contain user ID", result.contains("U001"));
        assertTrue("Should contain notification type", result.contains("TRAFFIC"));
        assertTrue("Should contain enabled status", result.contains("enabled=true"));
    }
    
    @Test
    public void testToString_WhenDisabled() {
        preference.setEnabled(false);
        String result = preference.toString();
        assertTrue("Should show disabled status", result.contains("enabled=false"));
    }
    
    // Notification Type Tests
    
    @Test
    public void testNotificationType_Traffic() {
        preference.setNotificationType("TRAFFIC");
        assertEquals("TRAFFIC", preference.getNotificationType());
    }
    
    @Test
    public void testNotificationType_EventUpdate() {
        preference.setNotificationType("EVENT_UPDATE");
        assertEquals("EVENT_UPDATE", preference.getNotificationType());
    }
    
    @Test
    public void testNotificationType_Parking() {
        preference.setNotificationType("PARKING");
        assertEquals("PARKING", preference.getNotificationType());
    }
    
    @Test
    public void testNotificationType_TransportCrowd() {
        preference.setNotificationType("TRANSPORT_CROWD");
        assertEquals("TRANSPORT_CROWD", preference.getNotificationType());
    }
    
    @Test
    public void testNotificationType_RouteSuggestion() {
        preference.setNotificationType("ROUTE_SUGGESTION");
        assertEquals("ROUTE_SUGGESTION", preference.getNotificationType());
    }
    
    // Multiple Preferences for Same User Tests
    
    @Test
    public void testMultiplePreferencesForSameUser() {
        NotificationPreference trafficPref = new NotificationPreference("NP001", "U001", "TRAFFIC", true);
        NotificationPreference parkingPref = new NotificationPreference("NP002", "U001", "PARKING", true);
        NotificationPreference eventPref = new NotificationPreference("NP003", "U001", "EVENT_UPDATE", false);
        
        assertEquals("U001", trafficPref.getUserId());
        assertEquals("U001", parkingPref.getUserId());
        assertEquals("U001", eventPref.getUserId());
        
        assertNotEquals("Should have different IDs", 
                       trafficPref.getPreferenceId(), parkingPref.getPreferenceId());
        
        assertTrue("Traffic should be enabled", trafficPref.isEnabled());
        assertTrue("Parking should be enabled", parkingPref.isEnabled());
        assertFalse("Event should be disabled", eventPref.isEnabled());
    }
    
    // Edge Cases
    
    @Test
    public void testNullPreferenceId() {
        NotificationPreference pref = new NotificationPreference(null, "U001", "TRAFFIC", true);
        assertNull(pref.getPreferenceId());
    }
    
    @Test
    public void testNullUserId() {
        NotificationPreference pref = new NotificationPreference("NP001", null, "TRAFFIC", true);
        assertNull(pref.getUserId());
    }
    
    @Test
    public void testNullNotificationType() {
        NotificationPreference pref = new NotificationPreference("NP001", "U001", null, true);
        assertNull(pref.getNotificationType());
    }
    
    @Test
    public void testAllNullValues() {
        NotificationPreference pref = new NotificationPreference(null, null, null, false);
        assertNull(pref.getPreferenceId());
        assertNull(pref.getUserId());
        assertNull(pref.getNotificationType());
        assertFalse(pref.isEnabled());
    }
    
    @Test
    public void testEmptyStrings() {
        preference.setPreferenceId("");
        preference.setUserId("");
        preference.setNotificationType("");
        
        assertEquals("", preference.getPreferenceId());
        assertEquals("", preference.getUserId());
        assertEquals("", preference.getNotificationType());
    }
    
    @Test
    public void testSetSameValueMultipleTimes() {
        preference.setEnabled(true);
        preference.setEnabled(true);
        preference.setEnabled(true);
        assertTrue("Should remain true", preference.isEnabled());
        
        preference.setEnabled(false);
        preference.setEnabled(false);
        preference.setEnabled(false);
        assertFalse("Should remain false", preference.isEnabled());
    }
    
    @Test
    public void testChangeNotificationTypeWithSameId() {
        assertEquals("TRAFFIC", preference.getNotificationType());
        preference.setNotificationType("PARKING");
        assertEquals("NP001", preference.getPreferenceId());
        assertEquals("PARKING", preference.getNotificationType());
    }
    
    @Test
    public void testChangeUserIdWithSamePreferenceId() {
        assertEquals("U001", preference.getUserId());
        preference.setUserId("U002");
        assertEquals("NP001", preference.getPreferenceId());
        assertEquals("U002", preference.getUserId());
    }
    
    // State Transition Tests
    
    @Test
    public void testComplexStateTransitions() {
        // Start enabled
        assertTrue(preference.isEnabled());
        
        // Disable
        preference.disable();
        assertFalse(preference.isEnabled());
        
        // Toggle to enabled
        preference.toggle();
        assertTrue(preference.isEnabled());
        
        // Set to false
        preference.setEnabled(false);
        assertFalse(preference.isEnabled());
        
        // Enable
        preference.enable();
        assertTrue(preference.isEnabled());
        
        // Toggle to disabled
        preference.toggle();
        assertFalse(preference.isEnabled());
    }
}