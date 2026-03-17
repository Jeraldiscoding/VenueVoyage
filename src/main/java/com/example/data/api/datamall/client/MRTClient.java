package com.example.data.api.datamall.client;

import java.io.IOException;

import com.example.data.api.datamall.dto.MRTRawResponse;
import com.google.gson.Gson;

/**
 * Fetches all MRT stations from DataMall Geospatial Whole Island API layer.
 */
public class MRTClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public MRTRawResponse getTrainStations() throws IOException {
        String json = base.get("/GeospatialWholeIsland?ID=TrainStation");
        return gson.fromJson(json, MRTRawResponse.class);
    }
}
