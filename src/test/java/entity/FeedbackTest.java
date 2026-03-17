package entity;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit test cases for Feedback entity class.
 * 
 * @author [David Memarnishvili]
 */
public class FeedbackTest {
    
    private Feedback feedback;
    
    @Before
    public void setUp() {
        feedback = new Feedback("F001", "U001", 5, "Great experience!");
        feedback.setEventId("E001");
        feedback.setFeedbackCategory("APP");
    }
    
    @Test
    public void testConstructor() {
        assertEquals("F001", feedback.getFeedbackId());
        assertEquals("U001", feedback.getUserId());
        assertEquals(5, feedback.getRating());
        assertEquals("Great experience!", feedback.getComment());
    }
    
    @Test
    public void testRatingBounds_Upper() {
        Feedback f = new Feedback("F002", "U001", 10, "test");
        assertEquals(5, f.getRating()); // Should clamp to 5
    }
    
    @Test
    public void testRatingBounds_Lower() {
        Feedback f = new Feedback("F003", "U001", -5, "test");
        assertEquals(1, f.getRating()); // Should clamp to 1
    }
    
    @Test
    public void testSetRating_Valid() {
        feedback.setRating(3);
        assertEquals(3, feedback.getRating());
    }
    
    @Test
    public void testSetRating_Clamping() {
        feedback.setRating(6);
        assertEquals(5, feedback.getRating());
        
        feedback.setRating(0);
        assertEquals(1, feedback.getRating());
    }
    
    @Test
    public void testIsPositive_5Stars() {
        feedback.setRating(5);
        assertTrue(feedback.isPositive());
    }
    
    @Test
    public void testIsPositive_4Stars() {
        feedback.setRating(4);
        assertTrue(feedback.isPositive());
    }
    
    @Test
    public void testIsPositive_3Stars() {
        feedback.setRating(3);
        assertFalse(feedback.isPositive());
    }
    
    @Test
    public void testIsNegative_1Star() {
        feedback.setRating(1);
        assertTrue(feedback.isNegative());
    }
    
    @Test
    public void testIsNegative_2Stars() {
        feedback.setRating(2);
        assertTrue(feedback.isNegative());
    }
    
    @Test
    public void testIsNegative_3Stars() {
        feedback.setRating(3);
        assertFalse(feedback.isNegative());
    }
    
    @Test
    public void testIsNeutral() {
        feedback.setRating(3);
        assertTrue(feedback.isNeutral());
        
        feedback.setRating(4);
        assertFalse(feedback.isNeutral());
    }
    
    @Test
    public void testHasComment_True() {
        assertTrue(feedback.hasComment());
    }
    
    @Test
    public void testHasComment_False() {
        Feedback f = new Feedback("F002", "U001", 5, null);
        assertFalse(f.hasComment());
        
        f.setComment("");
        assertFalse(f.hasComment());
        
        f.setComment("   ");
        assertFalse(f.hasComment());
    }
    
    @Test
    public void testIsEventRelated() {
        assertTrue(feedback.isEventRelated());
        
        Feedback f = new Feedback("F002", "U001", 5, "test");
        assertFalse(f.isEventRelated());
    }
    
    @Test
    public void testIsRouteRelated() {
        assertFalse(feedback.isRouteRelated());
        
        feedback.setRouteId("R001");
        assertTrue(feedback.isRouteRelated());
    }
    
    @Test
    public void testMarkAsProcessed() {
        assertFalse(feedback.isProcessed());
        feedback.markAsProcessed();
        assertTrue(feedback.isProcessed());
    }
    
    @Test
    public void testGetRatingAsStars() {
        feedback.setRating(3);
        assertEquals("★★★☆☆", feedback.getRatingAsStars());
        
        feedback.setRating(5);
        assertEquals("★★★★★", feedback.getRatingAsStars());
        
        feedback.setRating(1);
        assertEquals("★☆☆☆☆", feedback.getRatingAsStars());
    }
    
    @Test
    public void testGetSentiment() {
        feedback.setRating(1);
        assertEquals("Very Dissatisfied", feedback.getSentiment());
        
        feedback.setRating(2);
        assertEquals("Dissatisfied", feedback.getSentiment());
        
        feedback.setRating(3);
        assertEquals("Neutral", feedback.getSentiment());
        
        feedback.setRating(4);
        assertEquals("Satisfied", feedback.getSentiment());
        
        feedback.setRating(5);
        assertEquals("Very Satisfied", feedback.getSentiment());
    }
    
    @Test
    public void testGetFeedbackSummary() {
        String summary = feedback.getFeedbackSummary();
        assertNotNull(summary);
        assertTrue(summary.contains("Very Satisfied"));
        assertTrue(summary.contains("5/5"));
        assertTrue(summary.contains("APP"));
    }
    
    @Test
    public void testIsValid_True() {
        assertTrue(feedback.isValid());
    }
    
    @Test
    public void testIsValid_False_NullId() {
        Feedback f = new Feedback(null, "U001", 5, "test");
        assertFalse(f.isValid());
    }
    
    @Test
    public void testIsValid_False_EmptyId() {
        Feedback f = new Feedback("", "U001", 5, "test");
        assertFalse(f.isValid());
    }
    
    @Test
    public void testIsValid_False_NullUserId() {
        Feedback f = new Feedback("F001", null, 5, "test");
        assertFalse(f.isValid());
    }
    
    @Test
    public void testIsValid_False_InvalidRating() {
        // This shouldn't happen due to clamping, but test the logic
        Feedback f = new Feedback("F001", "U001", 3, "test");
        f.setRating(10); // Will be clamped to 5
        assertTrue(f.isValid()); // Should still be valid after clamping
    }
    
    @Test
    public void testEquals_SameId() {
        Feedback f2 = new Feedback("F001", "U002", 3, "different");
        assertTrue(feedback.equals(f2));
    }
    
    @Test
    public void testHashCode_SameId() {
        Feedback f2 = new Feedback("F001", "U002", 3, "different");
        assertEquals(feedback.hashCode(), f2.hashCode());
    }
    
    @Test
    public void testToString() {
        String result = feedback.toString();
        assertTrue(result.contains("F001"));
        assertTrue(result.contains("Very Satisfied"));
    }
}