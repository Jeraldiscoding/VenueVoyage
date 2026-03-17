package com.example.data.api.datamall.dto;

import java.util.List;

public class TrafficSpeedBandsResponse {
    public List<Value> value;

    public static class Value {
        public String RoadName;
        public int RoadCategory;
        public int SpeedBand;
        public double StartLon;
        public double StartLat;
        public double EndLon;
        public double EndLat;
        public int MinimumSpeed;
        public int MaximumSpeed;

        @Override
        public String toString() {
            return String.format("%s - %dkm/h to %dkm/h (band %d)",
                    RoadName, MinimumSpeed, MaximumSpeed, SpeedBand);
        }
    }
}

