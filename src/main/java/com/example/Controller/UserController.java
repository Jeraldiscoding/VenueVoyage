package com.example.Controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.business.entity.Event;
import com.example.business.entity.Location;
import com.example.business.entity.User;
import com.example.business.model.EventModel;
import com.example.business.model.LocationModel;
import com.example.business.model.UserModel;
import com.example.business.model.VenueModel;
import com.example.business.service.EventService;
import com.example.business.service.UserService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService = new UserService();
    private final EventService eventService = new EventService();

    // simple in-memory store to back the star/unstar UX until DAOs are ready
    private static final Map<String, Set<String>> SAVED = new ConcurrentHashMap<>();

    // ---- auth ----
    static class LoginRequest { public String username; public String password; }

    static class LoginResponse { 
        public String token; 
        public String userId;
        public String username;
        public String email;
        
        public LoginResponse(String token, String userId, String username, String email) {
            this.token = token;
            this.userId = userId;
            this.username = username;
            this.email = email;
        }
    }
    
    static class RegisterRequest { 
        public String username; 
        public String email; 
        public String password; 
    }

    // POST /api/auth/login  -> {token, userId, username, email}
    @PostMapping("/auth/login")
    public Object login(@RequestBody LoginRequest req){
        // Try to authenticate
        User user = userService.loginAndGetUser(req.username, req.password);
        
        if (user == null) {
            return Map.of("error", "Invalid credentials");
        }
        
        return new LoginResponse(
            "demo-token", 
            user.getUserId(), 
            user.getUsername(), 
            user.getEmail()
        );
    }

    // POST /api/auth/register  -> {userId, username}
    @PostMapping("/auth/register")
    public Object register(@RequestBody RegisterRequest req) {
        // Validate input
        if (req.username == null || req.username.trim().isEmpty()) {
            return Map.of("error", "Username is required");
        }
        if (req.email == null || req.email.trim().isEmpty()) {
            return Map.of("error", "Email is required");
        }
        if (req.password == null || req.password.trim().isEmpty()) {
            return Map.of("error", "Password is required");
        }
        
        // Create user
        User newUser = userService.createUser(req.username, req.email, req.password);
        
        if (newUser == null) {
            return Map.of("error", "Username or email already exists");
        }
        
        return Map.of(
            "message", "Account created successfully",
            "userId", newUser.getUserId(),
            "username", newUser.getUsername()
        );
    }

    // pretend current user (replace with real auth later)
    private UserModel currentUser(){
        UserModel u = new UserModel();
        u.setUserId("demo");
        u.setUsername("demo");
        u.setCurrentLocation(new LocationModel(1.3521, 103.8198));
        return u;
    }

    // ---- My Events ----

    // GET /api/user/me/events
    @GetMapping("/user/me/events")
    public List<EventModel> myEvents(){
        String uid = currentUser().getUserId();
        Set<String> ids = SAVED.getOrDefault(uid, Collections.emptySet());
        List<EventModel> out = new ArrayList<>();
        for(String id : ids){
            Event entity = eventService.getEventDetails(id);      //returns event (the entity)
            if(entity != null) out.add(mapEvent(entity));        //map to event (the model)
        }
        return out;
    }

    // POST /api/user/me/events/{eventId}
    @PostMapping("/user/me/events/{eventId}")
    public void save(@PathVariable String eventId){
        UserModel meModel = currentUser();
        User meEntity = mapUser(meModel);

        Event evEntity = eventService.getEventDetails(eventId);
        if(evEntity != null){
            EventModel evModel = mapEvent(evEntity);
            userService.subscribeToEvent(meEntity, evModel);
            SAVED.computeIfAbsent(meModel.getUserId(), k -> ConcurrentHashMap.newKeySet()).add(eventId);
        }
    }

    // DELETE /api/user/me/events/{eventId}
    @DeleteMapping("/user/me/events/{eventId}")
    public void remove(@PathVariable String eventId){
        // Map current user model to entity
        UserModel meModel = currentUser();
        User meEntity = mapUser(meModel);

        // Fetch the Event entity
        Event evEntity = eventService.getEventDetails(eventId);
        if(evEntity != null){
            // Call service directly with entity
            userService.unsubscribeFromEvent(meEntity, evEntity);

            // Update in-memory store
            SAVED.computeIfAbsent(meModel.getUserId(), k -> ConcurrentHashMap.newKeySet()).remove(eventId);
        }
    }
    
    //mapping from entity to model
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

        // Location map (derived from the venue's coordinates)
        Location loc = null;
        if (entity.getVenue() != null && entity.getVenue().getCoordinates() != null) {
            Location vLoc = entity.getVenue().getCoordinates();
            loc = new Location(vLoc.getLatitude(), vLoc.getLongitude());
        }
        if (loc != null) {
            model.setLocation(new LocationModel(loc.getLatitude(), loc.getLongitude()));
        }


        //venue info
        if (entity.getVenue() != null) {
            VenueModel venueModel = new VenueModel();
            venueModel.setVenueId(entity.getVenue().getVenueId());
            venueModel.setName(entity.getVenue().getName());
            if (entity.getVenue().getCoordinates() != null) {
                Location vLoc = entity.getVenue().getCoordinates();
                venueModel.setCoordinates(new LocationModel(vLoc.getLatitude(), vLoc.getLongitude()));
            }
            model.setVenue(venueModel);
        }   

        return model;
    }

    //mapping from model to entity (user)
    private User mapUser(UserModel model) {
        if (model == null) return null;

        User user = new User();
        user.setUserId(model.getUserId());
        user.setUsername(model.getUsername());

        // if User entity has Location, convert LocationModel → Location
        if (model.getCurrentLocation() != null) {
            Location loc = new Location();
            loc.setLatitude(model.getCurrentLocation().getLatitude());
            loc.setLongitude(model.getCurrentLocation().getLongitude());
            user.setCurrentLocation(loc);
        }

        return user;
    }
}