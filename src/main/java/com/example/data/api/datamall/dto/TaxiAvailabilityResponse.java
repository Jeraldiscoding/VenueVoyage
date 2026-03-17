package com.example.data.api.datamall.dto;

import java.util.List;

public class TaxiAvailabilityResponse {
    public List<Value> value;

    public static class Value {
        public double Latitude;
        public double Longitude;

        @Override
        public String toString() {
            return String.format("Taxi at (%.5f, %.5f)", Latitude, Longitude);
        }
    }
}
