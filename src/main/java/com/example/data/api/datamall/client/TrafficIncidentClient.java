package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.TrafficIncidentResponse;
import com.google.gson.Gson;

public class TrafficIncidentClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public List<TrafficIncidentResponse.Value> getIncidents() throws IOException {
        String json = base.get("/TrafficIncidents");
        return gson.fromJson(json, TrafficIncidentResponse.class).value;
    }
}

