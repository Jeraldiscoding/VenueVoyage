package com.example.data.api.serpapi.client;

import java.io.IOException;

import static com.example.data.api.serpapi.SerpApiConfig.API_KEY;
import static com.example.data.api.serpapi.SerpApiConfig.BASE_URL;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Handles HTTPS calls to SerpApi's Google Events engine.
 * Requires SERP_API_KEY in environment variables.
 */
public class SerpApiClient {

    private final OkHttpClient httpClient = new OkHttpClient();

    /**
     * Executes a Google Events search on SerpApi.
     * @param query  Search text, already URL‑encoded by caller
     * @return       Raw JSON string from SerpApi
     * @throws IOException if HTTP request fails or response invalid
     */
    public String searchEvents(String query) throws IOException {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IOException("Missing SERP_API_KEY environment variable.");
        }

        // Build SerpApi request URL
        String url = BASE_URL
                + "?engine=google_events"
                + "&q=" + query
                + "&gl=sg"
                + "&hl=en"
                + "&api_key=" + API_KEY;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Accept", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("SerpApi HTTP error " + response.code());
            }
            return response.body().string();
        }
    }
}
