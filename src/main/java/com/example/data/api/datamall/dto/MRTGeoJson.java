package com.example.data.api.datamall.dto;

import java.util.List;

public class MRTGeoJson {
    public String type;
    public String name;
    public List<Feature> features;

    public static class Feature {
        public String type;
        public Properties properties;
        public Geometry geometry;
    }

    public static class Properties {
        public String TYP_CD_DES;   // MRT or LRT
        public String STN_NAM_DE;   // station name
    }

    public static class Geometry {
        public String type; // "Polygon" or "MultiPolygon"
        public Object coordinates;  // may be 3‑level or 4‑level list
    }
}
