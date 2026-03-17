package com.example.data.api.datamall.notification;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.data.api.datamall.client.CarparkClient;
import com.example.data.api.datamall.client.StationCrowdDensityClient;
import com.example.data.api.datamall.client.TrafficIncidentClient;
import com.example.data.api.datamall.dto.CarparkApiResponse;
import com.example.data.api.datamall.dto.StationCrowdDensityResponse;
import com.example.data.api.datamall.dto.TrafficIncidentResponse;

/**
 * Polls selected LTA DataMall APIs periodically and compares their results
 * to detect new changes. In this simple version, it prints notifications to console.
 */
public class PollScheduler {

    private final TrafficIncidentClient incidentClient = new TrafficIncidentClient();
    private final CarparkClient carparkClient = new CarparkClient();
    private final StationCrowdDensityClient crowdClient = new StationCrowdDensityClient();

    // Cached data from previous polling
    private List<TrafficIncidentResponse.Value> lastIncidents = new ArrayList<>();
    private List<CarparkApiResponse.Value> lastCarparks = new ArrayList<>();
    private List<StationCrowdDensityResponse.Value> lastCrowds = new ArrayList<>();

    /** Perform one polling cycle and print summaries */
    public void pollOnce() throws IOException {
        System.out.println("\n=== Polling LTA Data @ " + LocalDateTime.now() + " ===");

        // --- 1. TRAFFIC INCIDENTS ---
        List<TrafficIncidentResponse.Value> incidents = incidentClient.getIncidents();
        if (hasNewTrafficIncidents(incidents)) {
            System.out.println("[NOTIFY] New or changed traffic incidents detected!");
            incidents.stream().limit(3).forEach(System.out::println);
        }

        // --- 2. CARPARK AVAILABILITY ---
        List<CarparkApiResponse.Value> carparks = carparkClient.getCarparkAvailability();
        if (hasCarparkAvailabilityChanged(carparks)) {
            System.out.println("[NOTIFY] Carpark availability changed significantly.");
        }

        // --- 3. STATION CROWD DENSITY ---
        List<StationCrowdDensityResponse.Value> crowd = crowdClient.getRealTime("EWL");
        if (hasStationCrowdChanged(crowd)) {
            System.out.println("[NOTIFY] Station crowd level changed on EWL line.");
        }

        // update caches
        lastIncidents = incidents;
        lastCarparks = carparks;
        lastCrowds = crowd;
    }

    // ----- Internal comparison helpers -----

    private boolean hasNewTrafficIncidents(List<TrafficIncidentResponse.Value> current) {
        return current.size() != lastIncidents.size();
    }

    private boolean hasCarparkAvailabilityChanged(List<CarparkApiResponse.Value> current) {
        if (lastCarparks.isEmpty()) return true;
        int sumNow = current.stream().mapToInt(c -> c.AvailableLots).sum();
        int sumLast = lastCarparks.stream().mapToInt(c -> c.AvailableLots).sum();
        return Math.abs(sumNow - sumLast) > 50;
    }

    private boolean hasStationCrowdChanged(List<StationCrowdDensityResponse.Value> current) {
    Map<String,String> prev = lastCrowds.stream()
        .collect(Collectors.toMap(v -> v.Station, v -> v.CrowdLevel));
    for (var v : current) {
        String prevLevel = prev.get(v.Station);
        if (prevLevel != null && !prevLevel.equals(v.CrowdLevel)) {
            System.out.printf("Crowd changed at %s: %s -> %s%n",
                    v.Station, prevLevel, v.CrowdLevel);
            return true;
        }
    }
    return false;
}


}

