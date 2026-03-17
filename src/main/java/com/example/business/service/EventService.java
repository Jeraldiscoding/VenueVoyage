package com.example.business.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.business.entity.Event;
import com.example.business.entity.Location;
import com.example.business.entity.TrafficData;
import com.example.business.entity.TransportLoad;
import com.example.business.model.EventConditionsModel;
import com.example.business.model.EventModel;
import com.example.business.model.LocationModel;
import com.example.business.model.TrafficDataModel;
import com.example.business.model.TransportLoadModel;
import com.example.data.DAO.EventDAO;
import com.example.data.DAO.TrafficDataDAO;
import com.example.data.DAO.TransportDAO;
import com.example.data.api.datamall.client.BusStopClient;
import com.example.data.api.datamall.dto.BusStopResponse;
import com.example.data.api.geocoding.service.GeocodingService;
import com.example.data.api.serpapi.dto.SerpApiEvent;
import com.example.data.api.serpapi.service.SerpApiService;
import com.example.data.api.ticketmaster.service.TicketmasterService;

public class EventService {
    private final EventDAO eventDAO;
    private final TransportDAO transportDAO;
    private final TrafficDataDAO trafficDataDAO;

    // Ticketmaster service
    private final TicketmasterService ticketmasterService = new TicketmasterService();

        // SerpApi service
    private final SerpApiService serpApiService = new SerpApiService();

    private final GeocodingService geocodingService = new GeocodingService();

    public EventService() {
        this.eventDAO = new EventDAO();
        this.transportDAO = new TransportDAO();
        this.trafficDataDAO = new TrafficDataDAO();
    }
    
    /**
     * Fetch events that are filtered by name, type, date, or location.
     * @param name
     * @param type
     * @param date
     * @param location
     * @return Event
     */
public List<Event> getEvents(String name, String type, String date, LocationModel location) {

    // ────────────────────────────────────────────────────────────────
    // Always get ALL events from local database first
    // ────────────────────────────────────────────────────────────────
    List<Event> events = eventDAO.findAll();
    
    System.out.println("=== DATABASE RESULTS ===");
    System.out.println("Found " + events.size() + " events in local database");
    System.out.println("=== END DATABASE RESULTS ===");

    // ────────────────────────────────────────────────────────────────
    // If database is empty, then search external APIs
    // ────────────────────────────────────────────────────────────────
    if (events.isEmpty()) {
        System.out.println("Database is empty, searching external APIs...");
        
        List<Event> externalEvents = new ArrayList<>();

                    // Try Ticketmaster first
            try {
                var tmEvents = ticketmasterService.searchEvents(name, null, null);
                List<Event> fromTicketmaster = tmEvents.stream().map(tm -> {
                    Event e = convertTicketmasterToEvent(tm);
                    e.setSource("Ticketmaster");
                    return e;
                }).collect(Collectors.toList());
                externalEvents.addAll(fromTicketmaster);
            } catch (Exception ex) {
                System.err.println("Ticketmaster fetch failed: " + ex.getMessage());
            }
        
        // Try SerpApi with default search term
        try {
            List<SerpApiEvent> serpEvents = serpApiService.searchSingaporeConcerts("concert");
            List<Event> fromSerpApi = serpEvents.stream().map(serpEvent -> {
                Event e = convertSerpApiToEvent(serpEvent);
                e.setSource("SerpApi");
                return e;
            }).collect(Collectors.toList());
            externalEvents.addAll(fromSerpApi);
            System.out.println("Found " + fromSerpApi.size() + " events from SerpApi");
        } catch (Exception ex) {
            System.err.println("SerpApi fetch failed: " + ex.getMessage());
        }

        // Save external events to local database
        if (!externalEvents.isEmpty()) {
            saveExternalEventsToDatabase(externalEvents);
            events.addAll(externalEvents);
            System.out.println("Saved " + externalEvents.size() + " events to database");
        }
    }

    return events;
}

        private void saveExternalEventsToDatabase(List<Event> externalEvents) {
        for (Event event : externalEvents) {
            try {
                // Check if event already exists in database
                Event existingEvent = eventDAO.findById(event.getEventId());
                if (existingEvent == null) {
                    // Save new event to database
                    eventDAO.save(event);
                    System.out.println("Saved external event to database: " + event.getName());
                } else {
                    // Optional: Update existing event if needed
                    System.out.println("Event already exists in database: " + event.getName());
                }
            } catch (Exception e) {
                System.err.println("Failed to save event to database: " + event.getName() + " - " + e.getMessage());
            }
        }
    }

// Add these conversion methods to your EventService class:

/**
 * Convert SerpApiEvent to your internal Event entity
 */
private Event convertSerpApiToEvent(SerpApiEvent serpEvent) {
    System.out.println("=== SERPAPI CONVERSION DEBUG ===");
    System.out.println("Converting SerpApi event: " + serpEvent.title);
    System.out.println("Venue: " + (serpEvent.venue != null ? serpEvent.venue.name : "null"));
    System.out.println("Address from SerpApi: " + serpEvent.address);
    
    Event event = new Event();
    event.setEventId("serpapi-" + (serpEvent.title != null ? 
        Math.abs(serpEvent.title.hashCode()) : System.currentTimeMillis()));
    event.setName(serpEvent.title);
    event.setDescription(serpEvent.description != null ? serpEvent.description : "Concert event from SerpApi");
    event.setEventType("Concert");
    event.setDateTime(null);
    System.out.println("SerpApi event date omitted; using description only.");
    
    // Create venue
    if (serpEvent.venue != null && serpEvent.venue.name != null) {
        var venueEntity = new com.example.business.entity.Venue();
        String venueName = serpEvent.venue.name;
        venueEntity.setName(venueName);
        
        // SERPAPI ADDRESS FIRST, then geocode if needed
        if (serpEvent.address != null && !serpEvent.address.isEmpty()) {
            String fullAddress = String.join(", ", serpEvent.address);
            venueEntity.setAddress(fullAddress);
            System.out.println("Using SerpApi address: " + fullAddress);
            
            // GEOCODE THE ADDRESS TO GET COORDINATES
            System.out.println("Geocoding address to get coordinates: " + fullAddress);
            GeocodingService.GeocodingResult geocodeResult = geocodingService.geocodeAddress(fullAddress);
            
            if (geocodeResult != null) {
                // Create location with coordinates from geocoding
                Location location = new Location(geocodeResult.getLatitude(), geocodeResult.getLongitude());
                venueEntity.setCoordinates(location);
                System.out.println("Successfully geocoded address to coordinates: " + 
                    geocodeResult.getLatitude() + ", " + geocodeResult.getLongitude());
            } else {
                System.out.println("Geocoding failed for address: " + fullAddress);
                // Fallback: Try geocoding just the venue name
                System.out.println("Fallback: Geocoding venue name: " + venueName);
                GeocodingService.GeocodingResult venueGeocode = geocodingService.geocodeVenue(venueName);
                if (venueGeocode != null) {
                    Location location = new Location(venueGeocode.getLatitude(), venueGeocode.getLongitude());
                    venueEntity.setCoordinates(location);
                    System.out.println("Fallback geocoding successful: " + 
                        venueGeocode.getLatitude() + ", " + venueGeocode.getLongitude());
                } else {
                    System.out.println("Fallback geocoding also failed");
                }
            }
        } else {
            // No address from SerpApi, try geocoding the venue name
            System.out.println("No address from SerpApi, geocoding venue name: " + venueName);
            GeocodingService.GeocodingResult geocodeResult = geocodingService.geocodeVenue(venueName);
            
            if (geocodeResult != null) {
                Location location = new Location(geocodeResult.getLatitude(), geocodeResult.getLongitude());
                venueEntity.setCoordinates(location);
                venueEntity.setAddress(geocodeResult.getFullAddress());
                System.out.println("Geocoded venue name: " + geocodeResult.getFullAddress());
            } else {
                System.out.println("Geocoding failed, using known venue address");
                String fallbackAddress = getKnownVenueAddress(venueName);
                if (fallbackAddress != null) {
                    venueEntity.setAddress(fallbackAddress);
                }
            }
        }
        
        event.setVenue(venueEntity);
    } else {
        System.out.println("No venue information in SerpApi event");
    }
    
    System.out.println("Final event venue: " + (event.getVenue() != null ? 
        "Name: " + event.getVenue().getName() + 
        ", Address: " + event.getVenue().getAddress() +
        ", Coordinates: " + (event.getVenue().getCoordinates() != null ? 
            event.getVenue().getCoordinates().getLatitude() + "," + event.getVenue().getCoordinates().getLongitude() : "null")
        : "null"));
    System.out.println("=== END SERPAPI CONVERSION DEBUG ===");
    return event;
}

/**
 * Existing Ticketmaster conversion (refactored for reuse)
 */
private Event convertTicketmasterToEvent(com.example.data.api.ticketmaster.dto.Event tm) {
    Event e = new Event();
    e.setEventId(tm.id);
    e.setName(tm.name);
    e.setDescription("Ticketmaster event");
    e.setEventType(tm.type);
    
    if (tm.dates != null && tm.dates.start != null) {
        e.setDateTime(LocalDateTime.parse(
             tm.dates.start.localDate + "T" + 
             (tm.dates.start.localTime != null ? tm.dates.start.localTime : "00:00:00")
        ));
    }
    
    if (tm._embedded != null && tm._embedded.venues != null && !tm._embedded.venues.isEmpty()) {
        var v = tm._embedded.venues.get(0);
        var venueEntity = new com.example.business.entity.Venue();
        venueEntity.setVenueId(v.id);
        venueEntity.setName(v.name);
        if (v.location != null && v.location.latitude != null && v.location.longitude != null) {
            venueEntity.setCoordinates(
                new Location(v.location.latitude, v.location.longitude)
            );
        }
        e.setVenue(venueEntity);
    }
    
    return e;
}

    

    /**
     * Fetch an event's details by event ID.
     * @param eventId
     * @return An event's details
     */
    public Event getEventDetails(String eventId) {
        // Try local database first
        Event local = eventDAO.findById(eventId);
        if (local != null) {
            System.out.println("Found event in local database: " + local.getName());
            return local;
        }

        // If not found locally, try external APIs
        System.out.println("🔍 Event not in local database, trying external APIs: " + eventId);
        
        // Try Ticketmaster
        if (eventId.startsWith("tm_") || eventId.startsWith("ticketmaster-")) {
            try {
                var tm = ticketmasterService.getEventDetails(eventId);
                if (tm != null) {
                    Event e = convertTicketmasterToEvent(tm);
                    e.setSource("Ticketmaster");
                    // Save to database for future use
                    eventDAO.save(e);
                    return e;
                }
            } catch (Exception ex) {
                System.err.println("Ticketmaster details lookup failed: " + ex.getMessage());
            }
        }

        // Try SerpApi (we can't get details by ID from SerpApi, but we can search)
        if (eventId.startsWith("serpapi-")) {
            try {
                // Since SerpApi doesn't support direct ID lookup, we'd need to search
                // This is a limitation - we can only get SerpApi events during search
                System.out.println("Cannot fetch SerpApi event by ID directly");
            } catch (Exception ex) {
                System.err.println("SerpApi details lookup failed: " + ex.getMessage());
            }
        }

        return null;
    }
    // Known Singapore venue addresses as fallback
    private String getKnownVenueAddress(String venueName) {
        Map<String, String> venueAddresses = Map.of(
            "Singapore Indoor Stadium", "2 Stadium Walk, Singapore 397691",
            "Esplanade Concert Hall", "1 Esplanade Drive, Singapore 038981",
            "Gateway Theatre", "3615 Jalan Bukit Merah, Singapore 159461",
            "Capitol Theatre", "17 Stamford Rd, Singapore 178907",
            "SOTA Concert Hall", "1 Zubir Said Drive, Singapore 227968",
            "The Theatre at Mediacorp", "1 Stars Avenue, Singapore 138507",
            "Foochow Building", "149 Rochor Rd, Singapore 188425"
        );
        return venueAddresses.get(venueName);
    }

    /**
     * Fetch real time conditions for an event.
     * @param event
     * @return Event's conditions
     */
    public EventConditionsModel getEventConditions(EventModel event) {
        if (event == null || event.getEventId() == null) {
            return null;
        }

        EventConditionsModel conditions = new EventConditionsModel();
        conditions.setConditionsId("cond-" + event.getEventId());
        conditions.setEventId(event.getEventId());
        conditions.setTimestamp(LocalDateTime.now());

        //transport load
        //TransportDAO returns List<TransportLoad> (entities, not model)
        List<TransportLoad> allLoads = transportDAO.findAll();

        //include the TransportLoad objects directly in the TransportLoadModel list
        TransportLoadModel loadModel = new TransportLoadModel();
        loadModel.setTransportLoads(allLoads);
        loadModel.setTimestamp(LocalDateTime.now());

        conditions.setPublicTransportLoadList(List.of(loadModel));

        //traffic data
        List<TrafficData> nearbyTraffic = new ArrayList<>();
        if (event.getLocation() != null) {
            //convert location model to entity
            Location loc = new Location(
                    event.getLocation().getLatitude(),
                    event.getLocation().getLongitude()
            );
            TrafficDataDAO trafficDAO = new TrafficDataDAO();
            nearbyTraffic = trafficDAO.findNearLocation(loc, 2.0); // 2 km radius
        }
        // convert entity TrafficData → model TrafficDataModel
        List<TrafficDataModel> trafficModels = nearbyTraffic.stream().map(entity -> {
            TrafficDataModel model = new TrafficDataModel();
            model.setDataId(entity.getDataId());
            model.setAverageSpeed(entity.getAverageSpeedKmh());
            model.setExpectedTravelTime(entity.getExpectedTravelTimeMinutes());
            model.setTimestamp(entity.getTimestamp());

            // convert enum to readable string
            model.setCongestionLevel(entity.getCongestionLevel() != null
                    ? entity.getCongestionLevel().name()
                    : "UNKNOWN");

            return model;
        }).collect(Collectors.toList());

        conditions.setTrafficDataList(trafficModels);


        return conditions;
    }

    private static final double EARTH_RADIUS_KM = 6371.0;

    private double distance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon/2) * Math.sin(dLon/2);
        return 2 * EARTH_RADIUS_KM * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }


    public List<BusStopResponse.Value> getNearbyBusStops(double lat, double lon, double radiusKm) {
    try {
        BusStopClient client = new BusStopClient();
        List<BusStopResponse.Value> allStops = client.getAllStops();
        return allStops.stream()
                .filter(s -> distance(lat, lon, s.Latitude, s.Longitude) <= radiusKm)
                .toList();
    } catch (IOException e) {
        e.printStackTrace();
        return List.of();
    }
}

    public List<BusStopResponse.Value> getNearbyBusStopsForEvent(Event event) {
        if (event.getVenue() == null || event.getVenue().getCoordinates() == null) {
            return List.of();
        }
        double lat = event.getVenue().getCoordinates().getLatitude();
        double lon = event.getVenue().getCoordinates().getLongitude();
        return getNearbyBusStops(lat, lon, 0.5); // 0.5 km radius
    }


    
}
