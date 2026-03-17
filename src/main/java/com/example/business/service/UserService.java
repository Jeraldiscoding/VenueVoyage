package com.example.business.service;

import com.example.business.entity.*;
import com.example.business.model.*;
import com.example.data.DAO.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class UserService {
    private final UserDAO userDAO;
    private final EventDAO eventDAO;
    private final NotificationDAO notificationDAO;
    private final FeedbackDAO feedbackDAO;

    //temporary
    private final EventService eventService;
    private final TravelService travelService;
    private final NotificationService notificationService;

    /**
     * Constructor initializes DAO dependencies.
     */
    public UserService() {
        this.userDAO = new UserDAO();
        this.eventDAO = new EventDAO();
        this.notificationDAO = new NotificationDAO();
        this.feedbackDAO = new FeedbackDAO();

        //intialise model dependencies while dao unavail
        this.eventService = new EventService();
        this.travelService = new TravelService();
        this.notificationService = new NotificationService();
    }

    /**
     * Authenticate the user during user login, using username and password
     * @param username
     * @param password
     * @return true if authentication successful, false otherwise
     */
    public boolean login(String username, String password) {
        // Check hardcoded demo accounts first (for backward compatibility)
        if ("admin".equals(username) && "1234".equals(password)) {
            System.out.println("Login successful for " + username + " (demo account)");
            return true;
        }
        if ("demo".equals(username) && "demo".equals(password)) {
            System.out.println("Login successful for " + username + " (demo account)");
            return true;
        }
        
        // Check database for registered users
        User user = userDAO.authenticate(username, password);
        if (user != null) {
            System.out.println("Login successful for " + username);
            return true;
        }
        
        System.out.println("Invalid credentials for " + username);
        return false;
    }

    /**
     * Authenticate and return the User object
     * @param username
     * @param password
     * @return User object if authentication successful, null otherwise
     */
    public User loginAndGetUser(String username, String password) {
        // Check hardcoded demo accounts first
        if ("admin".equals(username) && "1234".equals(password)) {
            User admin = new User("admin-id", "admin", "admin@venuevoyage.com");
            System.out.println("Login successful for " + username + " (demo account)");
            return admin;
        }
        if ("demo".equals(username) && "demo".equals(password)) {
            User demo = new User("demo-id", "demo", "demo@venuevoyage.com");
            System.out.println("Login successful for " + username + " (demo account)");
            return demo;
        }
        
        // Check database for registered users
        User user = userDAO.authenticate(username, password);
        if (user != null) {
            System.out.println("Login successful for " + username);
            return user;
        }
        
        System.out.println("Invalid credentials for " + username);
        return null;
    }

    /**
     * Create a new user account (registration)
     * @param username
     * @param email
     * @param password
     * @return Created User object, or null if username/email already exists
     */
    public User createUser(String username, String email, String password) {
        // Check if username already exists
        User existingUsername = userDAO.findByUsername(username);
        if (existingUsername != null) {
            System.out.println("Registration failed: Username already exists");
            return null;
        }
        
        // Check if email already exists
        User existingEmail = userDAO.findByEmail(email);
        if (existingEmail != null) {
            System.out.println("Registration failed: Email already exists");
            return null;
        }
        
        // Create new user
        User newUser = new User();
        newUser.setUserId(UUID.randomUUID().toString());
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPasswordHash(password); // TODO: Hash this in production!
        newUser.setEmailVerified(false);
        
        // Save to database
        User savedUser = userDAO.save(newUser);
        System.out.println("User created successfully: " + username);
        
        return savedUser;
    }


    /**
     * Update the user's profile
     * @param user
     */
    public void updateProfile(UserModel user) {
        //before dao is avail
        System.out.println("Profile updated for user: " + user.getUsername());
    }

    /**
     * Set user's current location.
     * @param user
     * @param location
     */
    public void setLocation(UserModel user, LocationModel location) {
        //before dao is avail
        user.setCurrentLocation(location);
        System.out.println("Updated location for " + user.getUsername() + ": " + location);
    }

    /**
     * Search events by name, type, date, or location.
     * @param name
     * @param type
     * @param date
     * @param location
     * @return TODO
     */
    public List<EventModel> searchEvents(String name, String type, String date, LocationModel location) {
        return null;
    }

    /**
     * Select an event by event ID.
     * @param eventId
     * @return Event
     */
    public Event selectEvent(String eventId) {
        return eventService.getEventDetails(eventId);
    }

    /**
     * Get a travel recommendation for a specific user and specific event, by preferred travel mode.
     * @param user
     * @param event
     * @param preferredMode
     * @return
     */
    public Route getTravelRecommendation(User user, Event event, TravelModeModel preferredMode) {
        return travelService.calculatePrimaryRoute(user, event, preferredMode);
    }

    /**
     * Allows user to subscribe to an event.
     * @param user
     * @param event
     */ 
    public void subscribeToEvent(User user, EventModel event) {
        System.out.println(user.getUsername() + " subscribed to event " + event.getName());
        Notification n = new Notification();
        n.setNotificationId(UUID.randomUUID().toString());
        n.setUserId(user.getUserId());
        n.setEventId(event.getEventId());
        n.setTitle("Subscription Confirmed");
        n.setMessage("You’ve successfully subscribed to " + event.getName());
        n.setSentDateTime(LocalDateTime.now());

        notificationService.sendNotification(user, n);
    }

    /**
     * Allows user to unsubscribe to an event.
     * @param user
     * @param event
     */
    public void unsubscribeFromEvent(User user, Event event) {
        System.out.println(user.getUsername() + " unsubscribed from event " + event.getName());
        Notification n = new Notification();
        n.setNotificationId(UUID.randomUUID().toString());
        n.setUserId(user.getUserId());
        n.setEventId(event.getEventId());
        n.setTitle("Unsubscribed");
        n.setMessage("You have unsubscribed from " + event.getName());
        n.setSentDateTime(LocalDateTime.now());

        notificationService.sendNotification(user, n);
    }

    /**
     * Allows user to submit feedback for an event. Feedback will include a rating and a comment.
     * @param user
     * @param event
     * @param rating
     * @param comment
     */
    public void submitFeedback(UserModel user, EventModel event, int rating, String comment) {
        System.out.println(user.getUsername() + " submitted feedback for " + event.getName());
        System.out.println("Rating: " + rating + "/5, Comment: " + comment);
        //todo: feedbackDAO.saveFeedback(user, event, rating, comment); or similar method call
    }
}
