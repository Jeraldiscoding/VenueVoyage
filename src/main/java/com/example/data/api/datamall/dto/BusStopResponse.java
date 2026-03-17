package com.example.data.api.datamall.dto;

import java.util.List;

public class BusStopResponse {
    public List<Value> value;

    public static class Value {
        public String BusStopCode;
        public String RoadName;
        public String Description;
        public double Latitude;
        public double Longitude;

        @Override
        public String toString() {
            return String.format("%s – %s (%.5f, %.5f)",
                    BusStopCode, Description, Latitude, Longitude);
        }
    }
}
