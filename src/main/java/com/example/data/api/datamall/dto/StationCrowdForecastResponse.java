package com.example.data.api.datamall.dto;

import java.util.List;

public class StationCrowdForecastResponse {

    public List<ForecastDate> value;

    public static class ForecastDate {
        public String Date;
        public List<StationData> Stations;
    }

    public static class StationData {
        public String Station;
        public List<IntervalData> Interval;
    }

    public static class IntervalData {
        public String Start;
        public String CrowdLevel;
    }

    /** Helper for quickly printing summaries */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (value == null) return "No data";
        for (ForecastDate date : value) {
            sb.append("Date: ").append(date.Date).append('\n');
            if (date.Stations != null) {
                for (StationData st : date.Stations) {
                    sb.append("  ").append(st.Station).append(" -> ");
                    if (st.Interval != null && !st.Interval.isEmpty()) {
                        sb.append(st.Interval.get(0).CrowdLevel);
                        sb.append(" (").append(st.Interval.size())
                          .append(" intervals)\n");
                    } else {
                        sb.append("no intervals\n");
                    }
                }
            }
        }
        return sb.toString();
    }
}

