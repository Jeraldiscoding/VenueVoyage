package com.example.data.api.ticketmaster.dto;

import java.util.List;

/** Represents an event object in Discovery v2. */
public class Event {
    public String id;
    public String name;
    public String type;
    public String url;
    public String locale;
    public Dates dates;
    public List<Image> images;
    public EmbeddedVenues _embedded;
    public String pleaseNote;
    public PriceRange[] priceRanges;

    public static class Dates {
        public Start start;
        public static class Start {
            public String localDate;
            public String localTime;
            public String dateTime;
        }
    }

    public static class Image {
        public String ratio;
        public String url;
        public int width;
        public int height;
    }

    public static class EmbeddedVenues {
        public List<Venue> venues;
    }

    public static class PriceRange {
        public String type;
        public String currency;
        public double min;
        public double max;
    }

    @Override
    public String toString() {
        String date = (dates != null && dates.start != null && dates.start.localDate != null)
                ? dates.start.localDate : "unknown date";
        String venue = (_embedded != null && _embedded.venues != null && !_embedded.venues.isEmpty())
                ? _embedded.venues.get(0).name : "unknown venue";
        return String.format("%s (%s at %s)", name, date, venue);
    }
}
