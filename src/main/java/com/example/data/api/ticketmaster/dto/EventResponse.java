package com.example.data.api.ticketmaster.dto;

import java.util.List;

/** Main wrapper returned by /events endpoint (Discovery v2). */
public class EventResponse {
    public Embedded _embedded;   // contains events
    public Page page;            // pagination info
    public Links _links;         // optional links to next/prev page

    public static class Embedded {
        public List<Event> events;
    }

    public static class Page {
        public int size;
        public int totalElements;
        public int totalPages;
        public int number;
    }

    public static class Links {
        public Href self;
        public static class Href { public String href; }
    }
}
