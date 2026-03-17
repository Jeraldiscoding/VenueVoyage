package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.BusServicesResponse;
import com.google.gson.Gson;

public class BusServicesClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public List<BusServicesResponse.Value> getAllServices() throws IOException {
        String json = base.get("/BusServices");
        return gson.fromJson(json, BusServicesResponse.class).value;
    }
}
