package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.BusRoutesResponse;
import com.google.gson.Gson;

public class BusRoutesClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    /** Returns all bus route entries (each stop for each service/direction). */
    public List<BusRoutesResponse.Value> getAllRoutes() throws IOException {
        String json = base.get("/BusRoutes");
        BusRoutesResponse response = gson.fromJson(json, BusRoutesResponse.class);
        return response.value;   
    }
}

