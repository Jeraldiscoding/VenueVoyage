package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.example.data.api.datamall.dto.BusStopResponse;
import com.google.gson.Gson;

public class BusStopClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

public List<BusStopResponse.Value> getAllStops() throws IOException {
    List<BusStopResponse.Value> results = new ArrayList<>();
    int skip = 0;
    while (true) {
        String json = base.get("/BusStops?$skip=" + skip);
        BusStopResponse resp = gson.fromJson(json, BusStopResponse.class);
        if (resp == null || resp.value == null || resp.value.isEmpty()) break;
        results.addAll(resp.value);
        skip += 500; // each page → next batch
    }
    return results;
}

}
