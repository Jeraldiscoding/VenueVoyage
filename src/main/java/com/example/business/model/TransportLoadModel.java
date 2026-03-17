package com.example.business.model;

import java.time.LocalDateTime;
import java.util.List;
import com.example.business.entity.*;

public class TransportLoadModel {
    private String loadId;
    private TravelModeModel travelMode;
    private double currentLoad;
    private double predictedLoad;
    private List<TransportLoad> transportLoads;
    private LocalDateTime timestamp;

    //get and set
    public String getLoadId() { return loadId; }
    public void setLoadId(String loadId) { this.loadId = loadId; }

    public TravelModeModel getTravelMode() { return travelMode; }
    public void setTravelMode(TravelModeModel travelMode) { this.travelMode = travelMode; }

    public double getCurrentLoad() { return currentLoad; }
    public void setCurrentLoad(double currentLoad) { this.currentLoad = currentLoad; }

    public double getPredictedLoad() { return predictedLoad; }
    public void setPredictedLoad(double predictedLoad) { this.predictedLoad = predictedLoad; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public List<TransportLoad> getTransportLoads() { return transportLoads; }
    public void setTransportLoads(List<TransportLoad> transportLoads) { this.transportLoads = transportLoads; }
}

