package com.example.data.api.datamall.dto;

import java.util.List;

public class EstimatedTravelTimeResponse {
    public List<Value> value;

    public static class Value {
        public String Name;
        public int Direction;
        public String StartPoint;
        public String EndPoint;
        public int EstTime;

        @Override
        public String toString() {
            return String.format("%s (%s -> %s): %d min",
                    Name, StartPoint, EndPoint, EstTime);
        }
    }
}

