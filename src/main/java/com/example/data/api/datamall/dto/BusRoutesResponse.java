package com.example.data.api.datamall.dto;

import java.util.List;

public class BusRoutesResponse {
    public List<Value> value;

    public static class Value {
        public String ServiceNo;
        public int Direction;
        public String BusStopCode;
        public double Distance;

        @Override
        public String toString() {
            return String.format("Service %s stop %s dist %.1f km",
                    ServiceNo, BusStopCode, Distance);
        }
    }
}
