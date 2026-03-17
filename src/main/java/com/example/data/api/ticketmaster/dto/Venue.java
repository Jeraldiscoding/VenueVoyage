package com.example.data.api.ticketmaster.dto;

/** Venue model aligned with /discovery/v2/events/{id} response. */
public class Venue {
    public String id;
    public String name;
    public City city;
    public Country country;
    public Address address;
    public Location location;

    public static class City { public String name; }
    public static class Country { public String name; public String countryCode; }
    public static class Address { public String line1; }
    public static class Location { public Double latitude; public Double longitude; }

    @Override
    public String toString() {
        String cityName = city != null && city.name != null ? city.name : "";
        String countryName = country != null && country.name != null ? country.name : "";
        return name + " (" + cityName + ", " + countryName + ")";
    }
}
