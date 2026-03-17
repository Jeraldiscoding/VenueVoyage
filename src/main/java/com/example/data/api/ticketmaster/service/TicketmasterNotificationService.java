package com.example.data.api.ticketmaster.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.example.data.api.ticketmaster.dto.Event;

/**
 * UC‑06: Send Event Notifications
 * --------------------------------
 * Periodically polls the Ticketmaster Discovery API (v2)
 * for events and prints notifications when new events or
 * updated date/time values are detected.
 */
public class TicketmasterNotificationService {

    // Services & scheduler
    private final TicketmasterService service = new TicketmasterService();
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    // Cache of previously seen events: eventId -> lastKnownStartDateTime
    private final Map<String, String> lastKnownEventTimes = new ConcurrentHashMap<>();

    // --- PUBLIC METHODS -------------------------------------------------------

    /** Starts periodic polling every 5 minutes. */
    public void start() {
        Runnable task = () -> {
            try {
                System.out.println("\n[Poll] " + LocalDateTime.now()
                        + " Checking events via Ticketmaster Discovery API");
                checkForUpdates();
            } catch (IOException e) {
                System.err.println("[Error] Ticketmaster polling failed: " + e.getMessage());
            } catch (Exception ex) {
                System.err.println("[Error] Unexpected exception: " + ex);
                ex.printStackTrace();
            }
        };

        // Schedule initial run immediately, repeat every 5 minutes
        scheduler.scheduleAtFixedRate(task, 0, 5, TimeUnit.MINUTES);
    }

    /** Shuts down the scheduler safely. */
    public void stop() {
        System.out.println("\nStopping Ticketmaster Notification Service...");
        scheduler.shutdownNow();
    }

    // --- INTERNAL LOGIC -------------------------------------------------------

    /**
     * Polls the Discovery API and compares returned events with cached data.
     * If new or updated events are found, triggers notifications.
     */
    private void checkForUpdates() throws IOException {
        // For demonstration: look for music events in Singapore
        List<Event> events = service.searchEvents("music", "Singapore", "SG");

        if (events == null || events.isEmpty()) {
            System.out.println("No events retrieved in this cycle.");
            return;
        }

        for (Event ev : events) {
            // Build a unique time signature
            String dateStamp = (ev.dates != null && ev.dates.start != null)
                    ? (ev.dates.start.localDate + "T" + ev.dates.start.localTime)
                    : "unknown";
            String oldStamp = lastKnownEventTimes.get(ev.id);

            // If new event or changed start time → send notification
            if (oldStamp == null) {
                lastKnownEventTimes.put(ev.id, dateStamp);
                sendNotification("New event found: " + ev);
            } else if (!Objects.equals(oldStamp, dateStamp)) {
                lastKnownEventTimes.put(ev.id, dateStamp);
                sendNotification("Event updated: " + ev);
            }
        }

        // Optional: remove expired events from cache
        cleanupCache(events);
    }

// Remove events from cache that no longer appear in the latest poll.
    private void cleanupCache(List<Event> currentList) {
        Set<String> currentIds = new HashSet<>();
        for (Event e : currentList) currentIds.add(e.id);

        lastKnownEventTimes.keySet().removeIf(id -> !currentIds.contains(id));
    }

    /**
     * This acts as the notification emitter (currently console output).
     * Replace with email, WebSocket, or push later in your webapp.
     */
    private void sendNotification(String message) {
        System.out.println("[NOTIFY] " + message);
    }
}
