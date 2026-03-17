package com.example.data.api.datamall.dto;

import java.util.List;

public class BusArrivalResponse {
    public String BusStopCode;
    public List<Service> Services;

    public static class Service {
        public String ServiceNo;
        public String Operator;
        public Bus NextBus;
        public Bus NextBus2;
        public Bus NextBus3;

        @Override
        public String toString() {
            return String.format("Service %s (%s)", ServiceNo, Operator);
        }
    }

    public static class Bus {
        public String EstimatedArrival;
        public String OriginCode;
        public String DestinationCode;
        public int Monitored;
        public String Latitude;
        public String Longitude;
        public String Load;      // SEA / SDA / LSD
        public String Feature;   // WAB
        public String Type;      // SD / DD / BD

    @Override
    public String toString() {
        return String.format(
                "ETA %s | Load:%s | Type:%s | Lat:%s | Lon:%s",
                EstimatedArrival, Load, Type, Latitude, Longitude);
    }
    }
}

