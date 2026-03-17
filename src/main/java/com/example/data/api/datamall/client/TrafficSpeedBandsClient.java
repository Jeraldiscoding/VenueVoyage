package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.TrafficSpeedBandsResponse;
import com.google.gson.Gson;

public class TrafficSpeedBandsClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public List<TrafficSpeedBandsResponse.Value> getSpeedBands() throws IOException {
        String json = base.get("/v4/TrafficSpeedBands");
        return gson.fromJson(json, TrafficSpeedBandsResponse.class).value;
    }
}

