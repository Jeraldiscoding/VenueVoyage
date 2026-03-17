package com.example.data.api.datamall.client;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.dto.StationCrowdDensityResponse;
import com.example.data.api.datamall.dto.StationCrowdForecastResponse;
import com.google.gson.Gson;

public class StationCrowdDensityClient {
    private final DataMallClient base = new DataMallClient();
    private final Gson gson = new Gson();

    public List<StationCrowdDensityResponse.Value> getRealTime(String trainLine) throws IOException {
        String json = base.get("/PCDRealTime?TrainLine=" + trainLine);
        return gson.fromJson(json, StationCrowdDensityResponse.class).value;
    }

   
    public StationCrowdForecastResponse getForecast(String lineCode) throws IOException {
        String json = base.get("/PCDForecast?TrainLine=" + lineCode);
        return gson.fromJson(json, StationCrowdForecastResponse.class);
    }
}

