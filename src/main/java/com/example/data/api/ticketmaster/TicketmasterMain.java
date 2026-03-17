package com.example.data.api.ticketmaster;

import java.io.IOException;
import java.util.List;

import com.example.data.api.serpapi.dto.SerpApiEvent;
import com.example.data.api.serpapi.service.SerpApiService;
import com.example.data.api.ticketmaster.dto.Event;
import com.example.data.api.ticketmaster.service.TicketmasterService;

/**
 * Simple demo combining Ticketmaster and SerpApi sequentially,
 * without using the aggregator service.
 */
public class TicketmasterMain {

    public static void main(String[] args) {

        // create service instances
        TicketmasterService ticketmasterService = new TicketmasterService();
        SerpApiService serpApiService = new SerpApiService();

        try {
            // === UC‑01 / UC‑02 : Ticketmaster section ===
            System.out.println(" Ticketmaster Concerts in Singapore ===");
            List<Event> ticketmasterEvents = ticketmasterService.searchEvents("singapore", null, null);
            ticketmasterEvents.stream().limit(10).forEach(System.out::println);

            // optional: get detailed info for first event (UC‑02)
            if (!ticketmasterEvents.isEmpty()) {
                String firstEventId = ticketmasterEvents.get(0).id;
                System.out.println("\n=== First Ticketmaster Event Details ===");
                Event detailed = ticketmasterService.getEventDetails(firstEventId);
                System.out.println(detailed);
            }

            // === UC‑01 / UC‑02 : SerpApi section ===
            System.out.println("\n=== SerpApi Concerts in Singapore ===");
            List<SerpApiEvent> serpEvents =
                    serpApiService.searchSingaporeConcerts("music");
            serpEvents.stream().limit(10).forEach(System.out::println);

            System.out.println("\nDone.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
