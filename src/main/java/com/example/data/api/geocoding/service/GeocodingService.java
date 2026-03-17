package com.example.data.api.geocoding.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Geocoding service using OpenStreetMap Nominatim
 */
public class GeocodingService {
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";
    
    // Add Singapore context to improve accuracy
    private static final String SINGAPORE_CONTEXT = ", Singapore";
    
    public GeocodingResult geocodeVenue(String venueName) {
        if (venueName == null || venueName.trim().isEmpty()) {
            return null;
        }
        
        try {
            // Clean and encode the venue name
            String cleanVenue = cleanVenueName(venueName) + SINGAPORE_CONTEXT;
            String encodedQuery = URLEncoder.encode(cleanVenue, StandardCharsets.UTF_8);
            
            String url = String.format("%s?q=%s&format=json&limit=1&countrycodes=sg", 
                NOMINATIM_URL, encodedQuery);
            
            System.out.println("Calling OpenStreetMap: " + url);
            
            Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "VenueVoyageApp/1.0") // Required by Nominatim
                .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.err.println("Geocoding failed: HTTP " + response.code());
                    return null;
                }
                
                String jsonResponse = response.body().string();
                System.out.println("OpenStreetMap response: " + jsonResponse);
                
                JsonNode results = objectMapper.readTree(jsonResponse);
                
                if (results.isArray() && results.size() > 0) {
                    JsonNode firstResult = results.get(0);
                    double lat = firstResult.get("lat").asDouble();
                    double lon = firstResult.get("lon").asDouble();
                    String displayName = firstResult.get("display_name").asText();
                    
                    System.out.println("Geocoded '" + venueName + "' to: " + lat + ", " + lon);
                    return new GeocodingResult(lat, lon, displayName);
                } else {
                    System.out.println("No geocoding results for: " + venueName);
                    return null;
                }
            }
            
        } catch (Exception e) {
            System.err.println("Geocoding error for '" + venueName + "': " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    private String cleanVenueName(String venueName) {
        // Remove common suffixes that might confuse geocoding
        return venueName.replaceAll("(?i)\\s*(?:@|at|theatre|theater|hall|stadium)\\s*$", "").trim();
    }
    
    public static class GeocodingResult {
        private final double latitude;
        private final double longitude;
        private final String fullAddress;
        
        public GeocodingResult(double latitude, double longitude, String fullAddress) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.fullAddress = fullAddress;
        }
        
        // Getters
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
        public String getFullAddress() { return fullAddress; }
    }

    /**
 * Geocode a full address to get coordinates
 */
public GeocodingResult geocodeAddress(String fullAddress) {
    if (fullAddress == null || fullAddress.trim().isEmpty()) {
        return null;
    }
    
    try {
        String encodedQuery = URLEncoder.encode(fullAddress, StandardCharsets.UTF_8);
        
        String url = String.format("%s?q=%s&format=json&limit=1&countrycodes=sg", 
            NOMINATIM_URL, encodedQuery);
        
        System.out.println("Geocoding address: " + url);
        
        Request request = new Request.Builder()
            .url(url)
            .header("User-Agent", "VenueVoyageApp/1.0")
            .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("Address geocoding failed: HTTP " + response.code());
                return null;
            }
            
            String jsonResponse = response.body().string();
            JsonNode results = objectMapper.readTree(jsonResponse);
            
            if (results.isArray() && results.size() > 0) {
                JsonNode firstResult = results.get(0);
                double lat = firstResult.get("lat").asDouble();
                double lon = firstResult.get("lon").asDouble();
                String displayName = firstResult.get("display_name").asText();
                
                System.out.println("Geocoded address to: " + lat + ", " + lon);
                return new GeocodingResult(lat, lon, displayName);
            } else {
                System.out.println("No geocoding results for address: " + fullAddress);
                return null;
            }
        }
        
    } catch (Exception e) {
        System.err.println("Address geocoding error: " + e.getMessage());
        return null;
    }
}
}