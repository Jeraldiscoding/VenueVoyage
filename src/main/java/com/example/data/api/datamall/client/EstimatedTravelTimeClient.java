package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.EstimatedTravelTimeResponse;
import com.google.gson.Gson;

public class EstimatedTravelTimeClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public List<EstimatedTravelTimeResponse.Value> getTravelTimes() throws IOException {
        String json = base.get("/EstTravelTimes");
        return gson.fromJson(json, EstimatedTravelTimeResponse.class).value;
    }
}

