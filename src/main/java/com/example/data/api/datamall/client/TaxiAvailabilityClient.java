package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.TaxiAvailabilityResponse;
import com.google.gson.Gson;

public class TaxiAvailabilityClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public List<TaxiAvailabilityResponse.Value> getAvailableTaxis() throws IOException {
        String json = base.get("/Taxi-Availability");
        return gson.fromJson(json, TaxiAvailabilityResponse.class).value;
    }
}
