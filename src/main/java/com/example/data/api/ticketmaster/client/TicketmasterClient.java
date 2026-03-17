package com.example.data.api.ticketmaster.client;

import java.io.IOException;

import static com.example.data.api.ticketmaster.TicketmasterConfig.API_KEY;
import static com.example.data.api.ticketmaster.TicketmasterConfig.BASE_URL;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/** Generic OkHttp client for Ticketmaster Discovery API (v2). */
public class TicketmasterClient {
    private final OkHttpClient httpClient = new OkHttpClient();

    public String get(String endpointWithParams) throws IOException {
        String prefix = endpointWithParams.startsWith("/") ? "" : "/";
        if (!endpointWithParams.contains(".json")) {
            int qIndex = endpointWithParams.indexOf('?');
            if (qIndex > 0)
                endpointWithParams = endpointWithParams.substring(0, qIndex) + ".json" + endpointWithParams.substring(qIndex);
            else
                endpointWithParams = endpointWithParams + ".json";
        }
        String url = BASE_URL + prefix + endpointWithParams +
                    (endpointWithParams.contains("?") ? "&" : "?") + "apikey=" + API_KEY;



        Request req = new Request.Builder()
                .url(url)
                .addHeader("Accept", "application/json")
                .get()
                .build();

        try (Response res = httpClient.newCall(req).execute()) {
            if (!res.isSuccessful() || res.body() == null)
                throw new IOException("Ticketmaster API error: HTTP " + res.code());
            return res.body().string();
        }
    }
}
