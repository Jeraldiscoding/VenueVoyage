package com.example.business.model;

import java.time.LocalDateTime;
import java.util.List;

public class EventConditionsModel {
    private String conditionsId;
    private String eventId;
    private LocalDateTime timestamp;
    private List<TrafficDataModel> trafficDataList;
    private List<TransportLoadModel> publicTransportLoadList;

    //get and set
    public String getConditionsId() { return conditionsId; }
    public void setConditionsId(String conditionsId) { this.conditionsId = conditionsId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public List<TrafficDataModel> getTrafficDataList() { return trafficDataList; }


    public void setTrafficDataList(List<TrafficDataModel> trafficDataList) {
        this.trafficDataList = trafficDataList;
    }


    public List<TransportLoadModel> getPublicTransportLoadList() { return publicTransportLoadList; }
    public void setPublicTransportLoadList(List<TransportLoadModel> publicTransportLoadList) {
        this.publicTransportLoadList = publicTransportLoadList;
    }
}

