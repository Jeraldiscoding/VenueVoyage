package com.example.data.api.serpapi.dto;

import java.util.List;

/**
 * Represents a single event entry from SerpApi's events_results array.
 * JSON fields reference SerpApi's google_events output.
 */
public class SerpApiEvent {
    public String title;              // name of concert/event
    public DateInfo date;
    public List<String> address;
    public String link;
    public Venue venue;
    public List<Image> thumbnail_list;
    public String description;
    public List<TicketInfo> ticket_info;           

    // Nested data as SerpApi can embed these
    public static class Venue {
        public String name;
    }

    public static class Image {
        public String thumbnail;
    }

    public static class DateInfo {
        public String start_date;
        public String when;      
    }

    public static class TicketInfo {
        public String source;
        public String link;
        public String link_type;
    }

    @Override
    public String toString() {
        String titleStr = title != null ? title : "Untitled";
        String dateStr = (date != null)
                ? (date.when != null ? date.when : date.start_date)
                : "No date";
        String addrStr = (address != null && !address.isEmpty())
                ? String.join(", ", address)
                : "Unknown address";
        String venueStr = (venue != null && venue.name != null)
                ? venue.name
                : "Unknown venue";
        String descStr = (description != null && !description.isEmpty())
                ? description
                : "No description";

        return  titleStr + "\n" +
                "Date: " + dateStr + "\n" +
                "Address: " + addrStr + "\n" +
                "Venue: " + venueStr + "\n" +
                "Link: " + (link != null ? link : "No link") + "\n" +
                "Description: " + descStr + "\n";
    }
}
