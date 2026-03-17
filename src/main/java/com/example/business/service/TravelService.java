package com.example.business.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import com.example.business.entity.Event;
import com.example.business.entity.Location;
import com.example.business.entity.Route;
import com.example.business.entity.TransportLoad;
import com.example.business.entity.User;
import com.example.business.model.CarparkModel;
import com.example.business.model.LocationModel;
import com.example.business.model.TransportTypeModel;
import com.example.business.model.TravelModeModel;
import com.example.data.DAO.CarParkDAO;
import com.example.data.DAO.TransportDAO;
import com.example.data.api.datamall.client.BusStopClient;
import com.example.data.api.datamall.client.CarparkClient;
import com.example.data.api.datamall.dto.BusStopResponse;
import com.example.data.api.datamall.dto.CarparkApiResponse;
import com.example.data.api.datamall.dto.MRTGeoJson;
import com.google.gson.Gson;



public class TravelService {
    private final TransportDAO transportDAO;
    private final CarParkDAO carparkDAO;
    private final BusStopClient busStopClient = new BusStopClient();
    private final CarparkClient carparkClient = new CarparkClient();

    private static final double EARTH_RADIUS_KM = 6371.0;
    
    private double distance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon/2) * Math.sin(dLon/2);
        return 2 * EARTH_RADIUS_KM * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

@SuppressWarnings("unchecked")
private double[] getStationLatLon(MRTGeoJson.Geometry geom) {
    if (geom == null || geom.coordinates == null)
        return new double[]{0, 0};

    try {
        Object coords = geom.coordinates;

        // Top level must be a List
        if (!(coords instanceof List)) return new double[]{0, 0};
        List<?> level1 = (List<?>) coords;

        if (level1.isEmpty()) return new double[]{0, 0};
        Object first1 = level1.get(0);

        // MultiPolygon  → [[[ [lon,lat], ... ]]]
        if (first1 instanceof List
                && !((List<?>) first1).isEmpty()
                && ((List<?>) ((List<?>) first1).get(0)).get(0) instanceof List) {
            List<?> level2 = (List<?>) first1;
            List<?> level3 = (List<?>) level2.get(0);
            List<Double> pair = (List<Double>) level3.get(0);
            double lon = pair.get(0);
            double lat = pair.get(1);
            return new double[]{lat, lon};
        }

        // Polygon  → [[ [lon,lat], ... ]]
        if (first1 instanceof List) {
            List<?> level2 = (List<?>) first1;
            List<Double> pair = (List<Double>) level2.get(0);
            double lon = pair.get(0);
            double lat = pair.get(1);
            return new double[]{lat, lon};
        }

    } catch (Exception e) {
        System.err.println("⚠️ [DEBUG] Failed parsing geometry: " + e.getMessage());
    }

    return new double[]{0, 0};
}




    /**
     * Constructor initializes DAO dependencies.
     */
    public TravelService() {
        this.transportDAO = new TransportDAO();
        this.carparkDAO = new CarParkDAO();
    }

    /**
     * Calculate the primary route for a user to an event, using the preferred mode.
     *
     * @param user          User entity
     * @param event         Event entity
     * @param preferredMode Preferred travel mode (enum)
     * @return Primary Route entity
     */
    public Route calculatePrimaryRoute(User user, Event event, TravelModeModel preferredMode) {
        Route route = new Route();
        route.setRouteId("primary-" + user.getUserId() + "-" + event.getEventId());
        route.setOrigin(user.getCurrentLocation());
        route.setDestination(event.getVenue().getCoordinates());
        route.setTravelMode(preferredMode.name());

        // DAO lookup based on mode
        List<TransportLoad> loads = new ArrayList<>();
        if (preferredMode == TravelModeModel.BUS) {
            loads = transportDAO.findAllBus();
        } else if (preferredMode == TravelModeModel.MRT) {
            loads = transportDAO.findAllMRT();
        }

        if (!loads.isEmpty()) {
            TransportLoad load = loads.get(0); //first record from DAO
            route.setCongestionLevel(load.getLoadPercentage());
            route.setRouteDescription(load.getLineName());
        }

        return route;
    }

    /**
     * Calculate alternative route(s) from a user's starting location to destination, using preferred travel mode.
     * @param origin
     * @param destination
     * @param preferredMode
     * @return An alternative route
     */
    public List<Route> calculateAlternativeRoutes(Location origin, Location destination, TravelModeModel preferredMode) {
        List<Route> alternatives = new ArrayList<>();

        //BUS alternative
        if (preferredMode != TravelModeModel.BUS) {
            for (TransportLoad load : transportDAO.findAllBus()) {
                Route route = new Route();
                route.setRouteId("alt-" + load.getLoadId());
                route.setOrigin(origin);
                route.setDestination(destination);
                route.setTravelMode("BUS");
                route.setCongestionLevel(load.getLoadPercentage());
                route.setRouteDescription(load.getLineName());
                alternatives.add(route);
            }
        }

        //MRT alternative
        if (preferredMode != TravelModeModel.MRT) {
            for (TransportLoad load : transportDAO.findAllMRT()) {
                Route route = new Route();
                route.setRouteId("alt-" + load.getLoadId());
                route.setOrigin(origin);
                route.setDestination(destination);
                route.setTravelMode("MRT");
                route.setCongestionLevel(load.getLoadPercentage());
                route.setRouteDescription(load.getLineName());
                alternatives.add(route);
            }
        }

        return alternatives;
    }

    //   Pull from LTA DataMall
public List<CarparkModel> getNearbyCarparks(double lat, double lng, int radiusMeters) {
    List<CarparkModel> result = new ArrayList<>();
    double radiusKm = radiusMeters / 1000.0;

    System.out.printf("  [DEBUG] Searching carparks near %.6f, %.6f (%.1f m)%n",
                      lat, lng, (double) radiusMeters);

    try {
        List<CarparkApiResponse.Value> all = carparkClient.getCarparkAvailability();
        System.out.println(" [DEBUG] Received from LTA: " + 
                           (all == null ? 0 : all.size()) + " carparks");

        for (CarparkApiResponse.Value v : all) {
            if (v.Location == null || v.Location.isBlank()) {
                System.out.println("  [DEBUG] Skipping (no Location): " + v.Development);
                continue;
            }

            String[] parts = v.Location.trim().split(" ");
            if (parts.length != 2) continue;

            double cpLat = Double.parseDouble(parts[0]);
            double cpLon = Double.parseDouble(parts[1]);
            double dist = distance(lat, lng, cpLat, cpLon);

            if (dist <= radiusKm) {
                System.out.printf(" [DEBUG] MATCH: %s %.6f/%.6f dist=%.3f km%n",
                                  v.Development, cpLat, cpLon, dist);

                CarparkModel cp = new CarparkModel();
                cp.setCarparkId(v.CarParkID);
                cp.setName(v.Development);
                cp.setTotalLots(0);
                cp.setAvailableLots(v.AvailableLots);
                cp.setCoordinates(new LocationModel(cpLat, cpLon));
                result.add(cp);
            } else if (dist < radiusKm * 3) {   // optional: short-range trace
                System.out.printf("… [DEBUG] Nearby < %.1fm but outside radius: %s (%.3f km)%n",
                                  (radiusKm * 1000), v.Development, dist);
            }
        }

    } catch (IOException e) {
        System.err.println(" [DEBUG] LTA Carpark error: " + e.getMessage());
        e.printStackTrace();
    }

    System.out.println(" [DEBUG] Nearby matches = " + result.size());
    return result;
}

@SuppressWarnings("unchecked")
public List<TransportTypeModel> getNearbyMRT(double lat, double lng, int radiusMeters) {
    List<TransportTypeModel> results = new ArrayList<>();
    double radiusKm = radiusMeters / 1000.0;

    try (InputStream is = getClass().getResourceAsStream("/mrt_stations.geojson");
         InputStreamReader reader = new InputStreamReader(is)) {

        MRTGeoJson geo = new Gson().fromJson(reader, MRTGeoJson.class);
        if (geo == null || geo.features == null) {
            System.err.println("[DEBUG] Could not load GeoJSON or features missing");
            return results;
        }

        for (MRTGeoJson.Feature f : geo.features) {
            if (f.geometry == null || f.geometry.coordinates == null) continue;

            double[] coord = extractLatLon(f.geometry);
            double latF = coord[0];
            double lon = coord[1];

            double dist = distance(lat, lng, latF, lon);
            if (dist <= radiusKm) {
                TransportTypeModel model = new TransportTypeModel();
                model.setHubId(f.properties != null ? f.properties.STN_NAM_DE : "Unknown");
                model.setName(f.properties != null ? f.properties.STN_NAM_DE : "Unknown");
                model.setType(f.properties != null ? f.properties.TYP_CD_DES : "MRT");
                model.setCoordinates(new LocationModel(latF, lon));
                results.add(model);
            }
        }

        System.out.printf("[DEBUG] Found %s stations within %.0fm%n",
                results.size(), (double) radiusMeters);

    } catch (Exception ex) {
        ex.printStackTrace();
    }

    return results;
}

@SuppressWarnings("unchecked")
private double[] extractLatLon(MRTGeoJson.Geometry geom) {
    if (geom == null || geom.coordinates == null) {
        return new double[]{0, 0};
    }

    try {
        Object coords = geom.coordinates;

        // Case 1: Point [lon, lat]
        if (coords instanceof List<?> list && list.size() >= 2 && list.get(0) instanceof Double) {
            double lon = (Double) list.get(0);
            double lat = (Double) list.get(1);
            return new double[]{lat, lon};
        }

        // Case 2: Polygon [[[lon, lat], ...]]
        if (coords instanceof List<?> polyList) {
            Object firstRing = !polyList.isEmpty() ? polyList.get(0) : null;
            if (firstRing instanceof List<?> ring && !ring.isEmpty()) {
                Object firstPair = ring.get(0);
                if (firstPair instanceof List<?> pair && pair.size() >= 2 && pair.get(0) instanceof Double) {
                    double lon = (Double) pair.get(0);
                    double lat = (Double) pair.get(1);
                    return new double[]{lat, lon};
                }
            }
        }

        // Case 3: MultiPolygon [[[[lon, lat], ...]]]
        if (coords instanceof List<?> list1 && !list1.isEmpty()) {
            Object firstPoly = list1.get(0);
            if (firstPoly instanceof List<?> list2 && !list2.isEmpty()) {
                Object firstRing = list2.get(0);
                if (firstRing instanceof List<?> ring && !ring.isEmpty()) {
                    Object firstPair = ring.get(0);
                    if (firstPair instanceof List<?> pair && pair.size() >= 2 && pair.get(0) instanceof Double) {
                        double lon = (Double) pair.get(0);
                        double lat = (Double) pair.get(1);
                        return new double[]{lat, lon};
                    }
                }
            }
        }

    } catch (Exception e) {
        System.err.println("[DEBUG] extractLatLon failed: " + e.getMessage());
    }

    return new double[]{0, 0};
}





public List<TransportTypeModel> getNearbyBus(double lat, double lng, int radiusMeters) {
    List<TransportTypeModel> results = new ArrayList<>();
    double radiusKm = radiusMeters / 1000.0;

    try {
        // ① fetch all bus stops (DataMall paginates 500 records per call)
        List<BusStopResponse.Value> allStops = busStopClient.getAllStops();

        // ② filter those within the radius
        List<BusStopResponse.Value> nearby = allStops.stream()
                .filter(s -> distance(lat, lng, s.Latitude, s.Longitude) <= radiusKm)
                .toList();

        // ③ convert each stop to your TransportTypeModel
        for (BusStopResponse.Value stop : nearby) {
            TransportTypeModel model = new TransportTypeModel();
            model.setHubId(stop.BusStopCode);
            model.setName(stop.Description);
            model.setType("BUS");
            LocationModel loc = new LocationModel(stop.Latitude, stop.Longitude);
            model.setCoordinates(loc);
            // optionally: model.setServices(busServiceNos(stop.BusStopCode));
            results.add(model);
        }

    } catch (IOException e) {
        e.printStackTrace();
    }

    return results;
}



}
