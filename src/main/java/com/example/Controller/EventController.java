package com.example.Controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.business.entity.Event;
import com.example.business.entity.Location;
import com.example.business.model.EventConditionsModel;
import com.example.business.model.EventModel;
import com.example.business.model.LocationModel;
import com.example.business.model.VenueModel;
import com.example.business.service.EventService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService = new EventService();

    // location mapping that handles multiple coordinate sources
    private EventModel mapEvent(Event entity) {
        if (entity == null) return null;

        EventModel model = new EventModel();
        model.setEventId(entity.getEventId());
        model.setName(entity.getName());
        model.setDescription(entity.getDescription());
        model.setType(entity.getEventType());
        model.setStartDateTime(entity.getDateTime());
        model.setEndDateTime(entity.getEndDateTime());
        model.setExpectedAttendance(entity.getCapacity());

    
        LocationModel loc = null;
        
        // First try: Direct location on event
        if (entity.getLocation() != null) {
            loc = new LocationModel(entity.getLocation().getLatitude(), entity.getLocation().getLongitude());
        }
        // Second try: Venue coordinates
        else if (entity.getVenue() != null && entity.getVenue().getCoordinates() != null) {
            Location vLoc = entity.getVenue().getCoordinates();
            loc = new LocationModel(vLoc.getLatitude(), vLoc.getLongitude());
        }
        // Third try: If no coordinates but we have address, we could geocode here
        // (but for now, we'll rely on the service layer to handle this)
        
        model.setLocation(loc);

        // VENUE INFO with address
        if (entity.getVenue() != null) {
            VenueModel venueModel = new VenueModel();
            venueModel.setVenueId(entity.getVenue().getVenueId());
            venueModel.setName(entity.getVenue().getName());
            
            // Set venue coordinates if available
            if (entity.getVenue().getCoordinates() != null) {
                Location vLoc = entity.getVenue().getCoordinates();
                venueModel.setCoordinates(new LocationModel(vLoc.getLatitude(), vLoc.getLongitude()));
            }
            
            // ADD VENUE ADDRESS if available
            if (entity.getVenue().getAddress() != null) {
                venueModel.setAddress(entity.getVenue().getAddress());
            }
            
            model.setVenue(venueModel);
        }   

        return model;
    }

    // GET /api/events?name=&type=&date=&lat=&lng=
    @GetMapping
    public List<EventModel> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng
    ){
        LocationModel loc = (lat != null && lng != null) ? new LocationModel(lat, lng) : null;
        
        List<Event> events = eventService.getEvents(name, type, date, loc);
        System.out.println("=== EVENTS FROM SERVICE ===");
        events.forEach(event -> {
            System.out.println("Event: " + event.getName());
            System.out.println("  - Has direct location: " + (event.getLocation() != null));
            if (event.getVenue() != null) {
                System.out.println("  - Venue: " + event.getVenue().getName());
                System.out.println("  - Venue has coordinates: " + (event.getVenue().getCoordinates() != null));
                if (event.getVenue().getCoordinates() != null) {
                    System.out.println("  - Coordinates: " + event.getVenue().getCoordinates().getLatitude() + 
                                     ", " + event.getVenue().getCoordinates().getLongitude());
                }
                System.out.println("  - Venue address: " + event.getVenue().getAddress());
            }
            System.out.println("---");
        });
        
        return events.stream().map(this::mapEvent).collect(Collectors.toList());
    }

    // GET /api/events/{eventId}
    @GetMapping("/{eventId}")
    public EventModel details(@PathVariable String eventId){
        Event entity = eventService.getEventDetails(eventId);
        return mapEvent(entity);
    }

    // GET /api/events/{eventId}/conditions
    @GetMapping("/{eventId}/conditions")
    public EventConditionsModel conditions(@PathVariable String eventId){
        Event entity = eventService.getEventDetails(eventId);
        EventModel model = mapEvent(entity);
        return eventService.getEventConditions(model);
    }

    // GET /api/events/single/{eventId} - Get just ONE event by ID
    @GetMapping("/single/{eventId}")
    public EventModel getSingleEvent(@PathVariable String eventId) {
        System.out.println("Fetching single event: " + eventId);
        Event entity = eventService.getEventDetails(eventId);
        return mapEvent(entity);
    }
}