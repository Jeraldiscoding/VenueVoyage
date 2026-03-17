### Sequence diagrams for use cases.

#### UC-01: User Authentication and Profile Management
* **Entry Condition:** User launches the app and selects "Login" or "Sign Up" or accesses "Settings".
* **Exit Condition:** User is authenticated and directed to the home/map interface, or profile settings are saved.

**Main Flow:**
1. User selects login or signup.
2. System prompts for credentials like username and password.
3. System validates credentials via `UserService`.
4. If valid, user is logged in and home screen opens.
5. User is able to access settings to update personal information or preferences.

**Alternative Flow:**
* 3a. Invalid user credentials. System shows error message and returns to login screen.
* Network/API failure. System shows error message and retries option.

```mermaid
sequenceDiagram
    actor User
    participant App as VenueVoyage App
    participant UserService

    User->>App: Launch app, select Login or Sign Up
    App->>UserService: Validate credentials
    UserService-->>App: Return authentication result

    alt Credentials valid
        App-->>User: Open home/map interface
    else Credentials invalid
        App-->>User: Show error message, retry option
    end

    User->>App: Access Settings (optional)
    App-->>User: Update personal info/preferences
```


#### UC-02: Explore Interactive Map
* **Entry Condition:** User selects the map tab.
* **Exit Condition:** Map is displayed with transport nodes, and carparks within a radius.

**Main Flow:**
1. System obtains user’s current location or accepts manual location input.
2. System fetches events from Ticketmaster and SerpAPI.
3. System fetches transport data from LTA Datamall API.
4. System fetches carparks from CarparkDAO.
5. Map interface renders locations with markers for transport nodes and carparks.

**Alternative Flow:**
* No location detected. System prompts user to enter location manually.

```mermaid
sequenceDiagram
    actor User
    participant App as VenueVoyage App
    participant TicketmasterAPI
    participant SerpAPI

    User->>App: Open map or event search
    App->>TicketmasterAPI: Fetch events
    App->>SerpAPI: Fetch events
    TicketmasterAPI-->>App: Return event data
    SerpAPI-->>App: Return event data
    App-->>User: Display events on map/list

    User->>App: Apply filters (type, date, location)
    App->>TicketmasterAPI: Query with filter
    App->>SerpAPI: Query with filter
    TicketmasterAPI-->>App: Return filtered events
    SerpAPI-->>App: Return filtered events
    App-->>User: Show filtered results
```


#### UC-03: View Event Details
* **Entry Condition:** User selects event from the list of events or event search.
* **Exit Condition:** Event details are displayed with relevant information.

**Main Flow:**
1. System retrieves event details from Ticketmaster/SerpAPI via `EventService`.
2. System fetches additional event data like venue, location, timing.
3. System renders event information screen.
4. User can save/subscribe to event.

**Alternative Flow:**
* 1a. Event details unavailable. System shows message “Event details not found.”
* 1b. API failure. System shows cached event data if available.

```mermaid
sequenceDiagram
    actor User
    participant App as VenueVoyage App
    participant UserService

    User->>App: Open MyEvents dashboard
    App->>UserService: Fetch user's subscribed events
    UserService-->>App: Return list of events
    App-->>User: Display saved events

    User->>App: Subscribe to an event
    App->>UserService: subscribeToEvent(User, EventModel)
    UserService-->>App: Confirmation
    App-->>User: Update dashboard

    User->>App: Unsubscribe from an event
    App->>UserService: unsubscribeFromEvent(User, Event)
    UserService-->>App: Confirmation
    App-->>User: Update dashboard
```


#### UC-04: Subscribe and Manage MyEvents
* **Entry Condition:** User selects an event to save/subscribe.
* **Exit Condition:** Event is saved under user’s MyEvents dashboard.

**Main Flow:**
1. User clicks "Subscribe" on an event.
2. System maps `UserModel` and `EventModel` to entity classes.
3. System invokes `UserService.subscribeToEvent(user, event)`.
4. Event is added to the user’s saved events list.

**Alternative Flow:**
* User already subscribed. System notifies “Event already saved”.
* API failure or DB error. System shows message “Could not save event”.

**Remove Event (Unsubscribe):**
1. User clicks "Remove" on MyEvents dashboard.
2. System invokes `UserService.unsubscribeFromEvent(user, event)` using entity objects.
3. Event is removed from the user’s saved events.

```mermaid
sequenceDiagram
    actor User
    participant App as VenueVoyage App
    participant OpenStreetMapAPI
    participant LTAAPI

    User->>App: Open map interface
    App->>OpenStreetMapAPI: Request map tiles
    OpenStreetMapAPI-->>App: Return map
    App->>LTAAPI: Request MRT/Bus congestion data
    LTAAPI-->>App: Return congestion info
    App-->>User: Display map with events and transport info
```


#### UC-05: Admin Event Management
* **Entry Condition:** Admin logs in and accesses event management panel.
* **Exit Condition:** Event listings are approved or removed.

**Main Flow:**
1. Admin views pending event listings.
2. Admin selects an event to approve or remove.
3. System updates event status in the database via `EventDAO`.
4. Changes are reflected in user-facing event listings.

**Alternative Flow:**
* Admin cancels action. Event status remains unchanged.
* DB error. System shows failure notification.

```mermaid
sequenceDiagram
    actor User
    participant App as VenueVoyage App
    participant TicketmasterAPI
    participant SerpAPI

    User->>App: Select event from map/list
    App->>TicketmasterAPI: Fetch event details
    App->>SerpAPI: Fetch event details
    TicketmasterAPI-->>App: Return event info
    SerpAPI-->>App: Return event info
    App-->>User: Display detailed event info
```


#### UC-06: Fetch Travel and Transport Data
* **Entry Condition:** User opens map or requests travel information for an event.
* **Exit Condition:** Transport nodes, congestion, and travel options are displayed.

**Main Flow:**
1. System queries LTA Datamall API for nearby MRT/bus stations and congestion.
2. System queries `TransportDAO` for current load levels.
3. System shows travel recommendations based on user-preferred mode (MRT, Bus, Car, Walk).

**Alternative Flow:**
* No transport data. Show nearby nodes only with estimated travel info.
* API failure. Use last cached data.

```mermaid
sequenceDiagram
    actor User
    participant App as VenueVoyage App
    participant CarparkDAO

    User->>App: Request nearby carparks
    App->>CarparkDAO: findNearbyCarparks(lat, lng, radius)
    CarparkDAO-->>App: Return list of carparks
    App-->>User: Display carparks on map with availability
```


#### UC-07: Search and Filter Events
* **Entry Condition:** User is on the event search tab.
* **Exit Condition:** Filtered list of events is displayed according to user criteria.

**Main Flow:**
1. User enters search terms (keywords, type, location).
2. System queries Ticketmaster and SerpAPI for matching events.
3. System filters results according to criteria.
4. Filtered events are displayed on the map and/or list interface.

**Alternative Flow:**
* No events match search criteria. System shows “No events found.”
* API failure. System shows cached events or a message indicating temporary unavailability.

```mermaid
sequenceDiagram
    actor User
    participant App as VenueVoyage App
    participant TransportDAO

    User->>App: Request travel details to event
    App->>TransportDAO: findNearbyMRT(lat, lng, radius)
    App->>TransportDAO: findNearbyBus(lat, lng, radius)
    TransportDAO-->>App: Return public transport info
    App-->>User: Show travel recommendations including congestion
```

#### UC-08: View Real-Time Carpark Availability
* **Entry Condition:** User opens map or selects an event and requests parking info.
* **Exit Condition:** Carpark availability is displayed with color-coded indicators.

**Main Flow:**
1. System queries `CarparkDAO` or external APIs for carpark data.
2. System calculates availability percentage and determines load level.
3. Carparks are displayed on the map near the event location.
4. Color coding indicates availability (e.g., green = available, red = full).

**Alternative Flow:**
* Carpark data unavailable. System shows default parking options or message.
* API/DB failure. System displays last known data with a notification.

```mermaid
sequenceDiagram
    actor Admin
    participant App as VenueVoyage App
    participant EventService

    Admin->>App: Submit new event for approval
    App->>EventService: createEvent(Event)
    EventService-->>App: Confirmation
    App-->>Admin: Event added (pending approval)

    Admin->>App: Approve or remove event
    App->>EventService: updateEventStatus(Event, status)
    EventService-->>App: Confirmation
    App-->>Admin: Updated event status
```