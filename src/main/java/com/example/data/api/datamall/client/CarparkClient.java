package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.CarparkApiResponse;
import com.google.gson.Gson;

public class CarparkClient {

    private final DataMallClient baseClient = new DataMallClient();
    private final Gson gson = new Gson();

    public List<CarparkApiResponse.Value> getCarparkAvailability() throws IOException {
        String endpoint = "/CarParkAvailabilityv2";
        String json = baseClient.get(endpoint);

        CarparkApiResponse response = gson.fromJson(json, CarparkApiResponse.class);
        return response.value;
    }
}

