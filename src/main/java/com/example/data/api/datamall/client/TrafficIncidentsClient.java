package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.TrafficIncidentResponse;
import com.google.gson.Gson;

public class TrafficIncidentsClient {

    private final DataMallClient baseClient = new DataMallClient();
    private final Gson gson = new Gson();

    public List<TrafficIncidentResponse.Value> getTrafficIncidents() throws IOException {
        String endpoint = "/TrafficIncidents";
        String json = baseClient.get(endpoint);

        TrafficIncidentResponse response = gson.fromJson(json, TrafficIncidentResponse.class);
        return response.value;
    }
}

