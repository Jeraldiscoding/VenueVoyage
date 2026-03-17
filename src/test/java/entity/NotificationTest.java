package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;

/**
 * JUnit test cases for Notification entity class.
 * 
 * @author [David Memarnishvili]
 */
public class NotificationTest {
    
    private Notification notification;
    private LocalDateTime testTimestamp;
    
    @Before
    public void setUp() {
        testTimestamp = LocalDateTime.of(2025, 10, 15, 14, 30);
        // Use the 8-arg constructor that matches Notification.java:
        // (id, userId, eventId, type, priority, title, message, actionUrl)
        notification = new Notification(
            "N001",
            "U001",
            "E001",
            Notification.NotificationType.TRAFFIC_ALERT,
            Notification.Priority.HIGH,
            "Heavy Traffic Alert",
            "Expect delays on Marina Bay area",
            "https://example.com/act"
        );
        // tests that care about time will set it explicitly,
        // otherwise leave the default (now).
        notification.setTimestamp(testTimestamp);
        notification.setRead(false);
    }
    
    // Constructor and basic getters
    
    @Test
    public void testConstructorAndGetters() {
        assertEquals("N001", notification.getNotificationId());
        assertEquals("U001", notification.getUserId());
        assertEquals("E001", notification.getEventId());
        assertEquals(Notification.NotificationType.TRAFFIC_ALERT, notification.getNotificationType());
        assertEquals("Heavy Traffic Alert", notification.getTitle());
        assertEquals("Expect delays on Marina Bay area", notification.getMessage());
        assertEquals(Notification.Priority.HIGH, notification.getPriority());
        assertFalse(notification.isRead());
    }
    
    // Getter and Setter Tests
    
    @Test
    public void testGetAndSetNotificationId() {
        notification.setNotificationId("N002");
        assertEquals("N002", notification.getNotificationId());
    }
    
    @Test
    public void testGetAndSetUserId() {
        notification.setUserId("U002");
        assertEquals("U002", notification.getUserId());
    }
    
    @Test
    public void testGetAndSetEventId() {
        notification.setEventId("E002");
        assertEquals("E002", notification.getEventId());
    }
    
    @Test
    public void testGetAndSetNotificationType() {
        notification.setNotificationType(Notification.NotificationType.PARKING_FULL);
        assertEquals(Notification.NotificationType.PARKING_FULL, notification.getNotificationType());
    }
    
    @Test
    public void testGetAndSetTitle() {
        notification.setTitle("Parking Alert");
        assertEquals("Parking Alert", notification.getTitle());
    }
    
    @Test
    public void testGetAndSetMessage() {
        notification.setMessage("Limited parking available");
        assertEquals("Limited parking available", notification.getMessage());
    }
    
    @Test
    public void testGetAndSetTimestamp() {
        LocalDateTime newTime = LocalDateTime.of(2025, 11, 1, 10, 0);
        notification.setTimestamp(newTime);
        assertEquals(newTime, notification.getTimestamp());
    }
    
    @Test
    public void testGetAndSetRead() {
        notification.setRead(true);
        assertTrue(notification.isRead());
        notification.setRead(false);
        assertFalse(notification.isRead());
    }
    
    @Test
    public void testGetAndSetPriority() {
        notification.setPriority(Notification.Priority.MEDIUM);
        assertEquals(Notification.Priority.MEDIUM, notification.getPriority());
    }
    
    @Test
    public void testMarkAsRead() {
        assertFalse("Should start as unread", notification.isRead());
        notification.markAsRead();
        assertTrue("Should be marked as read", notification.isRead());
    }
    
    @Test
    public void testMarkAsUnread() {
        notification.markAsRead();
        assertTrue("Should be read", notification.isRead());
        notification.markAsUnread();
        assertFalse("Should be marked as unread", notification.isRead());
    }
    
    @Test
    public void testIsUrgent_WithLowPriority() {
        notification.setPriority(Notification.Priority.LOW);
        assertFalse("LOW priority should not be urgent", notification.isUrgent());
    }
    
    @Test
    public void testIsUrgent_WithMediumPriority() {
        notification.setPriority(Notification.Priority.MEDIUM);
        assertFalse("MEDIUM priority should not be urgent", notification.isUrgent());
    }
    
    @Test
    public void testIsUrgent_WithHighPriority() {
        notification.setPriority(Notification.Priority.HIGH);
        assertTrue("HIGH priority should be urgent", notification.isUrgent());
    }
    
    @Test
    public void testIsUrgent_WithUrgentPriority() {
        notification.setPriority(Notification.Priority.URGENT);
        assertTrue("URGENT priority should be urgent", notification.isUrgent());
    }
    
    @Test
    public void testGetFormattedTimestamp() {
        LocalDateTime time = LocalDateTime.of(2025, 3, 15, 14, 30);
        notification.setTimestamp(time);
        assertEquals("Mar 15, 14:30", notification.getFormattedTimestamp());
    }
    
    @Test
    public void testGetFormattedTimestamp_WithSingleDigitDay() {
        LocalDateTime time = LocalDateTime.of(2025, 1, 5, 9, 5);
        notification.setTimestamp(time);
        assertEquals("Jan 05, 09:05", notification.getFormattedTimestamp());
    }
    
    @Test
    public void testGetMessagePreview_ShortMessage() {
        notification.setMessage("Short message"); 
        assertEquals("Short message", notification.getMessagePreview());
    }
    
    @Test
    public void testGetMessagePreview_LongMessage() {
        String longMessage = "This is a very long notification message that exceeds fifty characters in length";
        notification.setMessage(longMessage);
        String preview = notification.getMessagePreview();
        assertEquals(50, preview.length());
        assertTrue("Should end with ellipsis", preview.endsWith("..."));
        assertEquals("This is a very long notification message that e...", preview);
    }
    
    @Test
    public void testGetMessagePreview_EmptyMessage() {
        notification.setMessage(""); 
        assertEquals("", notification.getMessagePreview());
    }
    
    @Test
    public void testGetMessagePreview_NullMessage() {
        notification.setMessage(null); 
        assertEquals("", notification.getMessagePreview());
    }
    
    @Test
    public void testGetPriorityValue_Low() {
        notification.setPriority(Notification.Priority.LOW);
        assertEquals(0, notification.getPriorityValue());
    }
    
    @Test
    public void testGetPriorityValue_Medium() {
        notification.setPriority(Notification.Priority.MEDIUM);
        assertEquals(1, notification.getPriorityValue());
    }
    
    @Test
    public void testGetPriorityValue_High() {
        notification.setPriority(Notification.Priority.HIGH);
        assertEquals(2, notification.getPriorityValue());
    }
    
    @Test
    public void testGetPriorityValue_Urgent() {
        notification.setPriority(Notification.Priority.URGENT);
        assertEquals(3, notification.getPriorityValue());
    }
    
    @Test
    public void testGetNotificationIcon_EventUpdate() {
        notification.setNotificationType(Notification.NotificationType.EVENT_UPDATE);
        assertEquals("calendar", notification.getNotificationIcon());
    }
    
    @Test
    public void testGetNotificationIcon_TrafficAlert() {
        notification.setNotificationType(Notification.NotificationType.TRAFFIC_ALERT);
        assertEquals("traffic", notification.getNotificationIcon());
    }
    
    @Test
    public void testGetNotificationIcon_TransportCrowd() {
        notification.setNotificationType(Notification.NotificationType.TRANSPORT_CROWD);
        assertEquals("people", notification.getNotificationIcon());
    }
    
    @Test
    public void testGetNotificationIcon_ParkingFull() {
        notification.setNotificationType(Notification.NotificationType.PARKING_FULL);
        assertEquals("parking", notification.getNotificationIcon());
    }
    
    @Test
    public void testGetNotificationIcon_RouteSuggestion() {
        notification.setNotificationType(Notification.NotificationType.ROUTE_SUGGESTION);
        assertEquals("route", notification.getNotificationIcon());
    }
    
    @Test
    public void testGetNotificationIcon_EventReminder() {
        notification.setNotificationType(Notification.NotificationType.EVENT_REMINDER);
        assertEquals("alarm", notification.getNotificationIcon());
    }
    
    @Test
    public void testGetNotificationIcon_General() {
        notification.setNotificationType(Notification.NotificationType.GENERAL);
        assertEquals("bell", notification.getNotificationIcon());
    }
    
    // equals & hashCode
    
    @Test
    public void testEquals_SameObject() {
        assertTrue("Same object should be equal", notification.equals(notification));
    }
    
    @Test
    public void testEquals_NullObject() {
        assertFalse("Should not equal null", notification.equals(null));
    }
    
    @Test
    public void testEquals_DifferentClass() {
        assertFalse("Should not equal different class", notification.equals("string"));
    }
    
    @Test
    public void testEquals_SameId() {
        Notification notification2 = new Notification(
            "N001", "U999", "E999",
            Notification.NotificationType.EVENT_UPDATE, Notification.Priority.LOW,
            "Different title", "Different message", null
        );
        assertTrue("Same ID should be equal", notification.equals(notification2));
    }
    
    @Test
    public void testEquals_DifferentId() {
        Notification notification2 = new Notification(
            "N002", "U001", "E001",
            Notification.NotificationType.TRAFFIC_ALERT, Notification.Priority.HIGH,
            "Heavy Traffic Alert", "Expect delays on Marina Bay area", null
        );
        assertFalse("Different ID should not be equal", notification.equals(notification2));
    }
    
    // Edge cases
    
    @Test
    public void testNullTitleAndMessage() {
        notification.setTitle(null);
        notification.setMessage(null);
        assertNull(notification.getTitle());
        assertNull(notification.getMessage());
        assertEquals("", notification.getMessagePreview());
    }
    
    @Test
    public void testVeryLongMessage() {
        String longMessage = new String(new char[1000]).replace('\0', 'A');
        notification.setMessage(longMessage);
        assertEquals(longMessage, notification.getMessage());
        assertEquals(1000, notification.getMessage().length());
        assertEquals(50, notification.getMessagePreview().length());
    }
    
    @Test
    public void testMultipleMarkAsReadCalls() {
        notification.markAsRead();
        notification.markAsRead();
        assertTrue("Should remain read after multiple calls", notification.isRead());
    }
    
    @Test
    public void testMultipleMarkAsUnreadCalls() {
        notification.markAsRead();
        notification.markAsUnread();
        notification.markAsUnread();
        assertFalse("Should remain unread after multiple calls", notification.isRead());
    }
}
