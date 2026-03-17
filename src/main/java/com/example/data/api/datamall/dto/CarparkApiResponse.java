package com.example.data.api.datamall.dto;

import java.util.List;

public class CarparkApiResponse {
    public List<Value> value;

    public static class Value {
        public String CarParkID;
        public String Area;
        public String Development;
        public String Location;
        public int AvailableLots;
        public String LotType;
        public String Agency;
        @Override
        public String toString() {
            return String.format("%s (%s) : %d lots [%s]", 
                    Development, Area, AvailableLots, Agency);
        }
    }
}

