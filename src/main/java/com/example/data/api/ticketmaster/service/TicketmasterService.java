package com.example.data.api.ticketmaster.service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import com.example.data.api.ticketmaster.TicketmasterConfig;
import com.example.data.api.ticketmaster.client.TicketmasterClient;
import com.example.data.api.ticketmaster.dto.Event;
import com.example.data.api.ticketmaster.dto.EventResponse;
import com.google.gson.Gson;

/** Provides UC‑01 (search) and UC‑02 (get details) for Discovery API. */
public class TicketmasterService {

    private final TicketmasterClient client = new TicketmasterClient();
    private final Gson gson = new Gson();

    /** UC‑01: Search for events by keyword, city, or classification. */
    public List<Event> searchEvents(String keyword, String city, String countryCode) throws IOException {
        StringBuilder sb = new StringBuilder("/events.json?");

        if (keyword != null && !keyword.isBlank())
            sb.append("keyword=").append(encode(keyword)).append("&");
        if (city != null && !city.isBlank())
            sb.append("city=").append(encode(city)).append("&");
        if (countryCode != null && !countryCode.isBlank())
            sb.append("countryCode=").append(encode(countryCode)).append("&");
            

        sb.append("sort=date,asc&size=10");
        System.out.println("DEBUG URL → " + TicketmasterConfig.BASE_URL + sb + "&apikey=" + TicketmasterConfig.API_KEY);
        String json = client.get(sb.toString());
        EventResponse resp = gson.fromJson(json, EventResponse.class);
        return (resp != null && resp._embedded != null)
                ? resp._embedded.events
                : Collections.emptyList();
    }

    /** UC‑02: Retrieve detailed information for a given Event ID. */
    public Event getEventDetails(String eventId) throws IOException {
        String json = client.get("/events/" + encode(eventId));
        return gson.fromJson(json, Event.class);
    }

    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
