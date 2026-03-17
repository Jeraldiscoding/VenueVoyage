package com.example.data.api.datamall.client;

import java.io.IOException;

import com.example.data.api.datamall.dto.BusArrivalResponse;
import com.google.gson.Gson;

public class BusArrivalClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public BusArrivalResponse getArrivals(String busStopCode) throws IOException {
        String json = base.get("/v3/BusArrival?BusStopCode=" + busStopCode);
        return gson.fromJson(json, BusArrivalResponse.class);
    }
}
