package com.example.data.api.datamall.dto;

import java.util.List;

public class TrafficIncidentResponse {
    public List<Value> value;

    public static class Value {
        public String Type;
        public String Latitude;
        public String Longitude;
        public String Message;

        @Override
        public String toString() {
            return String.format("[%s] %s (%s,%s)", 
                    Type, Message, Latitude, Longitude);
        }
    }
}
