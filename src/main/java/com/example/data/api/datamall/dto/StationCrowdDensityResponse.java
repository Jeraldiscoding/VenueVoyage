package com.example.data.api.datamall.dto;

import java.util.List;

public class StationCrowdDensityResponse {
    public List<Value> value;

    public static class Value {
        public String Station;
        public String StartTime;
        public String EndTime;
        public String CrowdLevel; // l, m, h

        @Override
        public String toString() {
            return String.format("%s (%s -> %s): %s",
                    Station, StartTime, EndTime, CrowdLevel);
        }
    }
}
