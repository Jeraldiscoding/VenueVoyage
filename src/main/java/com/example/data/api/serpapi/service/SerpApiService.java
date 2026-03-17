package com.example.data.api.serpapi.service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import com.example.data.api.serpapi.client.SerpApiClient;
import com.example.data.api.serpapi.dto.SerpApiEvent;
import com.example.data.api.serpapi.dto.SerpApiResponse;
import com.google.gson.Gson;

/**
 * Wrapper service for UC‑01 & UC‑02 SerpApi integration.
 Handles encoding and parsing.
 */
public class SerpApiService {

    private final SerpApiClient client = new SerpApiClient();
    private final Gson gson = new Gson();

    /**
     * Searches for concert/music events in Singapore using SerpApi.
     * @param keyword typically "concerts" or any artist keyword
     * @return list of parsed SerpApiEvent objects
     */
    public List<SerpApiEvent> searchSingaporeConcerts(String keyword) throws IOException {
        String query = encode(keyword + " concerts in Singapore");
        String json = client.searchEvents(query);
        SerpApiResponse resp = gson.fromJson(json, SerpApiResponse.class);

        if (resp != null && resp.events_results != null) {
            return resp.events_results;
        }
        return Collections.emptyList();
    }

    /** Utility to safely URL‑encode a query. */
    private String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
