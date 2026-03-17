# Entity Layer Documentation

## Overview
This document summarizes the entity classes (data layer) for the VenueVoyage Event Traffic & Transport App. It follows the same structure and tone as the existing entity README while focusing strictly on entity documentation.

---

## Package Structure

```
entity/
├── Location.java
├── Venue.java
├── Event.java
├── User.java
├── Route.java
├── TrafficData.java
├── TransportLoad.java
├── CarPark.java
├── Notification.java
├── NotificationPreference.java
├── Feedback.java
└── package-info.java
```

---

## Entity Class Descriptions

### 1. Location.java
**Purpose:** Represents geographical coordinates and address information.

**Key Attributes:**
- `latitude` (double): Latitude coordinate
- `longitude` (double): Longitude coordinate
- `address` (String): Human‑readable address

**Key Methods:**
- `distanceTo(Location other)`: Calculates distance (e.g., Haversine)
- `isWithinRadius(Location other, double radiusKm)`: Checks proximity

**Usage:**
```java
Location loc = new Location(1.2897, 103.8503, "Singapore Indoor Stadium");
double distance = loc.distanceTo(userLocation);
```

---

### 2. Venue.java
**Purpose:** Represents event locations (stadiums, concert halls, arenas).

**Key Attributes:**
- `venueId` (String): Unique identifier
- `name` (String): Venue name
- `address` (String): Street address
- `coordinates` (Location): Geographic location
- `parkingCapacity` (int): Number of parking spaces
- `facilities` (List<String>): Available facilities

**Key Methods:**
- `addFacility(String facility)`: Adds a facility
- `hasParkingAvailable()`: Checks if parking exists
- `distanceFrom(Location location)`: Distance from a location

**Usage:**
```java
Venue venue = new Venue("V001", "National Stadium", "1 Stadium Drive", coordinates);
venue.setParkingCapacity(500);
venue.addFacility("Parking");
```

---

### 3. Event.java
**Purpose:** Represents major events that attract large crowds.

**Key Attributes:**
- `eventId` (String): Unique identifier
- `name` (String): Event name
- `venue` (Venue): Where event takes place
- `dateTime` (LocalDateTime): Event start time
- `capacity` (int): Maximum attendees
- `expectedCrowdLevel` (double): Expected crowd (0.0‑1.0)

**Key Methods:**
- `isUpcoming()`: Checks if event is in the future
- `isOngoing()`: Checks if event is currently happening
- `hoursUntilEvent()`: Hours until event starts
- `hasHighCrowdExpectation()`: Whether crowd level > threshold

**Usage:**
```java
Event concert = new Event("E001", "Rock Concert", venue, LocalDateTime.of(2025, 12, 15, 19, 0));
concert.setCapacity(10000);
concert.setExpectedCrowdLevel(0.9);
```

---

### 4. User.java
**Purpose:** Represents application users with preferences and subscriptions.

**Key Attributes:**
- `userId` (String): Unique identifier
- `username` (String): Username
- `email` (String): Email address
- `currentLocation` (Location): User's current location
- `subscribedEventIds` (List<String>): Subscribed events
- `notificationPreferences` (List<NotificationPreference>): Notification settings

**Key Methods:**
- `subscribeToEvent(String eventId)`: Subscribe to an event
- `unsubscribeFromEvent(String eventId)`: Unsubscribe from an event
- `distanceToEvent(Event event)`: Calculate distance to an event
- `updateProfile(String username, String email)`: Update profile

**Usage:**
```java
User user = new User("U001", "john_doe", "john@example.com");
user.setCurrentLocation(new Location(1.2800, 103.8500));
user.subscribeToEvent("E001");
```

---

### 5. Route.java
**Purpose:** Represents travel routes with timing and congestion information.

**Key Attributes:**
- `routeId` (String): Unique identifier
- `origin` (Location): Starting point
- `destination` (Location): Ending point
- `travelMode` (String): Mode ("DRIVE", "MRT", "BUS", "WALK")
- `distanceKm` (double): Distance of the route
- `estimatedTimeMinutes` (double): Estimated travel time
- `congestionLevel` (double): Congestion (0.0‑1.0)

**Key Methods:**
- `isHighlyCongested()`: Whether congestion exceeds threshold
- `getFormattedEstimatedTime()`: Returns time like "1h 30m"
- `getAverageSpeedKmh()`: Average speed along the route
- `isPublicTransport()`: Whether mode is public (MRT/BUS)

**Usage:**
```java
Route route = new Route("R001", origin, destination, "MRT");
route.setEstimatedTimeMinutes(25);
route.setCongestionLevel(0.3);
```

---

### 6. TrafficData.java
**Purpose:** Represents real‑time traffic conditions for road segments.

**Key Attributes:**
- `dataId` (String): Unique identifier
- `location` (Location): Where data was collected
- `congestionLevel` (CongestionLevel): CLEAR, LIGHT, MODERATE, HEAVY, SEVERE
- `averageSpeedKmh` (double): Average speed
- `timestamp` (LocalDateTime): When recorded

**Key Methods:**
- `isRecent()`: Whether data is fresh (e.g., < 5 minutes)
- `isFavorable()`: Whether traffic conditions are good
- `getCongestionAsNumeric()`: Congestion as 0.0‑1.0
- `getTrafficStatusMessage()`: Human‑readable status

**Usage:**
```java
TrafficData td = new TrafficData("TD001", location, TrafficData.CongestionLevel.MODERATE, 45.0);
if (td.isRecent() && td.isFavorable()) {
    // recommend route
}
```

---

### 7. TransportLoad.java
**Purpose:** Represents passenger loads on public transport (MRT/Bus).

**Key Attributes:**
- `loadId` (String): Unique identifier
- `stationId` (String): Station or stop ID
- `vehicleType` (VehicleType): MRT or BUS
- `loadPercentage` (double): Load (0.0‑1.0)
- `loadLevel` (LoadLevel): LOW, MODERATE, HIGH, FULL

**Key Methods:**
- `isCrowded()`: Whether level is HIGH or FULL
- `hasAvailableSpace()`: Whether level is LOW or MODERATE
- `getLoadStatusMessage()`: User‑friendly status

**Usage:**
```java
TransportLoad mrt = new TransportLoad("TL001", "NS1", TransportLoad.VehicleType.MRT, 0.75);
if (mrt.isCrowded()) {
    // suggest alternative
}
```

---

### 8. CarPark.java
**Purpose:** Represents parking facilities with real‑time availability.

**Key Attributes:**
- `carparkId` (String): Unique identifier
- `carparkName` (String): Name
- `location` (Location): Geographic location
- `totalLots` (int): Total spaces
- `availableLots` (int): Currently available
- `lastUpdated` (LocalDateTime): Last update time

**Key Methods:**
- `hasAvailableParking()`: Whether spaces are available
- `isNearlyFull()`: Whether occupancy > threshold
- `getOccupancyPercentage()`: Returns 0–100
- `updateAvailability(int newAvailableLots)`: Update count
- `getAvailabilityStatusMessage()`: User‑friendly message

**Usage:**
```java
CarPark cp = new CarPark("CP001", "Stadium Carpark", location, 200, 45);
if (cp.hasAvailableParking()) {
    // show to user
}
```

---

### 9. Notification.java
**Purpose:** Represents notifications sent to users about events and transport/traffic conditions.

**Key Attributes:**
- `notificationId` (String): Unique identifier
- `userId` (String): Recipient user ID
- `eventId` (String): Related event ID (optional)
- `notificationType` (NotificationType): EVENT_UPDATE, TRAFFIC_ALERT, etc.
- `priority` (Priority): LOW, MEDIUM, HIGH, URGENT
- `title` (String): Notification title
- `message` (String): Notification body
- `timestamp` (LocalDateTime): When created
- `isRead` (boolean): Read status
- `actionUrl` (String): Optional action URL

**Key Methods:**
- `markAsRead()` / `markAsUnread()` / `isUnread()`
- `isUrgent()`
- `isRecent()` / `isOld()`
- `hasAction()`
- `getFormattedTimestamp()`
- `getMessagePreview()`
- `getPriorityValue()`
- `getNotificationIcon()`

**Usage:**
```java
Notification n = new Notification("N001", "U001", "E001",
    Notification.NotificationType.TRAFFIC_ALERT, Notification.Priority.HIGH,
    "Traffic Alert", "Heavy traffic near venue", "https://example.com");
n.markAsRead();
```

---

### 10. NotificationPreference.java
**Purpose:** Represents a user's notification settings per notification type.

**Key Attributes:**
- `preferenceId` (String): Unique identifier
- `userId` (String): User ID
- `notificationType` (String): Type of notification
- `enabled` (boolean): Whether enabled

**Key Methods:**
- `toggle()`
- `enable()` / `disable()`

**Usage:**
```java
NotificationPreference p = new NotificationPreference("NP001", "U001", "TRAFFIC_ALERT", true);
p.disable();
```

---

### 11. Feedback.java
**Purpose:** Represents user feedback and ratings for events or app experience.

**Key Attributes:**
- `feedbackId` (String): Unique identifier
- `userId` (String): Submitting user
- `eventId` (String): Related event (optional)
- `rating` (int): Rating 1–5
- `comment` (String): Feedback text
- `feedbackCategory` (String): Category

**Key Methods:**
- `isPositive()` / `isNegative()`
- `getRatingAsStars()`
- `getSentiment()`
- `markAsProcessed()`

**Usage:**
```java
Feedback fb = new Feedback("F001", "U001", "E001", 5, "Great event!");
fb.setFeedbackCategory("EVENT");
```

---

## Entity Relationships

```
User
  ├─ has-many → Notification
  ├─ has-many → NotificationPreference
  ├─ has-many → Feedback
  └─ subscribes-to-many → Event

Event
  ├─ has-one → Venue
  ├─ has-many → Route
  ├─ has-many → Notification
  └─ has-many → Feedback

Venue
  └─ has-one → Location

Route
  ├─ has-one → Location (origin)
  └─ has-one → Location (destination)

TrafficData
  └─ has-one → Location

TransportLoad
  └─ has-one → Location

CarPark
  └─ has-one → Location
```
