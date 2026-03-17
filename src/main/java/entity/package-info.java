/**
 * Entity package for VenueVoyage - Event Traffic and Transport App.
 * 
 * This package contains all entity classes representing the data model
 * (persistent data layer) of the application. These classes encapsulate
 * the core objects and their relationships.
 * 
 * Entity Classes:
 * - Location: Geographic coordinates and address information
 * - Venue: Physical event locations (stadiums, concert halls)
 * - Event: Major events that attract crowds
 * - User: Application users with preferences and subscriptions
 * - Route: Travel routes with timing and congestion data
 * - TrafficData: Real-time traffic conditions
 * - TransportLoad: Public transport crowd levels (MRT/Bus)
 * - CarPark: Parking facility with availability data
 * - Notification: User notifications about events and conditions
 * - NotificationPreference: User notification settings
 * - Feedback: User feedback and ratings
 * 
 * Key Relationships:
 * - Event has-a Venue
 * - User has-many Notifications
 * - User has-many NotificationPreferences
 * - User has-many subscribed Events
 * - Event has-many Routes
 * - Venue has-many CarParks
 * - Feedback belongs-to User and Event
 * 
 * Design Principles:
 * - Encapsulation: All attributes are private with public getters/setters
 * - Immutability: Collections are defensively copied in getters/setters
 * - Single Responsibility: Each entity has one clear purpose
 * - Loose Coupling: Entities don't depend on control or boundary layers
 * 
 * Usage Example:
 * <pre>
 * // Create a venue
 * Location venueLocation = new Location(1.2897, 103.8503, "Singapore Indoor Stadium");
 * Venue venue = new Venue("V001", "Singapore Indoor Stadium", 
 *                         "2 Stadium Walk", venueLocation);
 * 
 * // Create an event
 * Event concert = new Event("E001", "Rock Concert 2025", venue, 
 *                          LocalDateTime.of(2025, 12, 15, 19, 0));
 * concert.setCapacity(10000);
 * concert.setEventType("Concert");
 * 
 * // Create a user and subscribe to event
 * User user = new User("U001", "john_doe", "john@example.com");
 * user.subscribeToEvent(concert.getEventId());
 * 
 * // Check distance to event
 * user.setCurrentLocation(new Location(1.2800, 103.8500));
 * double distance = user.distanceToEvent(concert);
 * System.out.println("Distance to event: " + distance + " km");
 * 
 * // Create a route
 * Route route = new Route("R001", user.getCurrentLocation(), 
 *                        venue.getCoordinates(), "MRT");
 * route.setEstimatedTimeMinutes(25);
 * route.setDistanceKm(3.5);
 * 
 * // Submit feedback
 * Feedback feedback = new Feedback("F001", user.getUserId(), 
 *                                  concert.getEventId(), 5, 
 *                                  "Great concert, easy to get there!");
 * </pre>
 * 
 * @author [David Memarnishvili]
 */
package entity;