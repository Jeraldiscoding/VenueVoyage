package com.example.data.api.datamall;

import java.io.IOException;
import java.util.List;

import com.example.data.api.datamall.client.BusArrivalClient;
import com.example.data.api.datamall.client.BusRoutesClient;
import com.example.data.api.datamall.client.BusServicesClient;
import com.example.data.api.datamall.client.BusStopClient;
import com.example.data.api.datamall.client.CarparkClient;
import com.example.data.api.datamall.client.EstimatedTravelTimeClient;
import com.example.data.api.datamall.client.StationCrowdDensityClient;
import com.example.data.api.datamall.client.TaxiAvailabilityClient;
import com.example.data.api.datamall.client.TrafficIncidentClient;
import com.example.data.api.datamall.client.TrafficSpeedBandsClient;
import com.example.data.api.datamall.dto.BusArrivalResponse;
import com.example.data.api.datamall.dto.BusRoutesResponse;
import com.example.data.api.datamall.dto.BusServicesResponse;
import com.example.data.api.datamall.dto.BusStopResponse;
import com.example.data.api.datamall.dto.CarparkApiResponse;
import com.example.data.api.datamall.dto.StationCrowdDensityResponse;
import com.example.data.api.datamall.dto.StationCrowdForecastResponse;
import com.example.data.api.datamall.dto.TaxiAvailabilityResponse;


public class AppMain {
    public static void main(String[] args) {

        
        try {
            CarparkClient carpark = new CarparkClient();
            TrafficSpeedBandsClient speeds = new TrafficSpeedBandsClient();
            TrafficIncidentClient incidents = new TrafficIncidentClient();
            StationCrowdDensityClient crowd = new StationCrowdDensityClient();
            EstimatedTravelTimeClient travel = new EstimatedTravelTimeClient();

            System.out.println("=== Carpark Availability ===");
            List<CarparkApiResponse.Value> carparks = carpark.getCarparkAvailability();
            carparks.stream().limit(3).forEach(System.out::println);

            System.out.println("\n=== Traffic Speed Bands ===");
            speeds.getSpeedBands().stream().limit(3).forEach(System.out::println);

            System.out.println("\n=== Traffic Incidents ===");
            incidents.getIncidents().stream().limit(3).forEach(System.out::println);

            System.out.println("\n=== Station Crowd Real-Time (EWL) ===");
            crowd.getRealTime("EWL").stream().limit(3).forEach(System.out::println);

            System.out.println("\n=== Estimated Travel Times ===");
            travel.getTravelTimes().stream().limit(3).forEach(System.out::println);

            String busStopCode = "83139"; // sample stop code (Bedok area)
            String trainLine     = "EWL";  // East West Line

            TaxiAvailabilityClient taxiClient = new TaxiAvailabilityClient();
            StationCrowdDensityClient crowdClient = new StationCrowdDensityClient();
            BusStopClient busStopClient = new BusStopClient();
            BusServicesClient busServicesClient = new BusServicesClient();
            BusRoutesClient busRoutesClient = new BusRoutesClient();
            BusArrivalClient busArrivalClient = new BusArrivalClient();

            System.out.println("\n===  Taxi Availability ===");
            List<TaxiAvailabilityResponse.Value> taxis = taxiClient.getAvailableTaxis();
            System.out.printf("Total taxis returned: %d%n", taxis.size());
            taxis.stream().limit(5).forEach(System.out::println);

            System.out.println("\n===  Station Crowd Density – Real-Time (" + trainLine + ") ===");
            List<StationCrowdDensityResponse.Value> crowdNow = crowdClient.getRealTime(trainLine);
            crowdNow.stream().limit(5).forEach(System.out::println);

            System.out.println("\n===  Station Crowd Density – Forecast (" + trainLine + ") ===");

            
            StationCrowdForecastResponse forecast = crowdClient.getForecast(trainLine);
            if (forecast.value != null) {
                forecast.value.stream().limit(1).forEach(day -> {
                    System.out.println("Date: " + day.Date);
                    if (day.Stations != null) {
                        day.Stations.stream().limit(3).forEach(st -> {
                            System.out.println("  " + st.Station + " intervals: " + st.Interval.size());
                            st.Interval.stream().limit(3).forEach(iv ->
                                    System.out.println("     " + iv.Start + " -> " + iv.CrowdLevel));
                        });
                    }
                });
            } else {
                System.out.println("No forecast data returned.");
            }


            System.out.println("\n===  Bus Arrival (" + busStopCode + ") ===");
            BusArrivalResponse arrivals = busArrivalClient.getArrivals(busStopCode);
            arrivals.Services.stream()
                    .limit(3)
                    .forEach(svc -> System.out.println(svc.ServiceNo + " -> " + svc.NextBus));

            System.out.println("\n===  Bus Stops (partial) ===");
            List<BusStopResponse.Value> stops = busStopClient.getAllStops();
            System.out.printf("Total stops: %d%n", stops.size());
            stops.stream().limit(5).forEach(System.out::println);

            System.out.println("\n===  Bus Services (partial) ===");
            List<BusServicesResponse.Value> services = busServicesClient.getAllServices();
            System.out.printf("Total services: %d%n", services.size());
            services.stream().limit(5).forEach(System.out::println);

            System.out.println("\n=== Bus Routes (partial) ===");
            List<BusRoutesResponse.Value> routes = busRoutesClient.getAllRoutes();
            System.out.printf("Total routes: %d%n", routes.size());
            routes.stream().limit(5).forEach(System.out::println);

        } catch (IOException e) {
            System.err.println("API call failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


