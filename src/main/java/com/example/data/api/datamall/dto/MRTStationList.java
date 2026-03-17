package com.example.data.api.datamall.dto;

import java.util.List;

public class MRTStationList {
    public List<MRTStation> stations;

    public static class MRTStation {
        public String code;
        public String name;
        public double latitude;
        public double longitude;
        public String line;
    }
}
