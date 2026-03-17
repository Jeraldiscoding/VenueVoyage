package com.example.data.api.datamall.dto;

import java.util.List;

public class BusServicesResponse {
    public List<Value> value;

    public static class Value {
        public String ServiceNo;
        public String Operator;
        public int Direction;
        public String Category;
        public String OriginCode;
        public String DestinationCode;
        @Override
        public String toString() {
            return String.format("Service %s (%s)", ServiceNo, Operator);
        }
    }
}
