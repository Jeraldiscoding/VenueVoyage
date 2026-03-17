package com.example.data.api.datamall.client;

import java.io.IOException;

import static com.example.data.api.datamall.DataMallConfig.ACCOUNT_KEY;
import static com.example.data.api.datamall.DataMallConfig.BASE_URL;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class DataMallClient {

    private final OkHttpClient httpClient = new OkHttpClient();

    // Generic GET helper
    public String get(String endpoint) throws IOException {
        String url = BASE_URL + endpoint;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("AccountKey", ACCOUNT_KEY)
                .addHeader("accept", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("LTA API error: " + response);
            }
            return response.body().string();
        }
    }
}
