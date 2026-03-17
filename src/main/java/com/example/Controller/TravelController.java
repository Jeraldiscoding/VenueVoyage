package com.example.Controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.business.model.CarparkModel;
import com.example.business.model.TransportTypeModel;
import com.example.business.service.TravelService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class TravelController {

    private final TravelService travelService = new TravelService();

    /**
     * Provides nearby carparks
     * Endpoint: /api/carparks?lat=&lng=&radius=
     */
    @GetMapping("/carparks")
    public List<CarparkModel> getCarparks(@RequestParam double lat,
                                     @RequestParam double lng,
                                     @RequestParam(defaultValue = "1000") int radius) {
        return travelService.getNearbyCarparks(lat, lng, radius);
    }

    /**
     * Provides nearby MRT station
     * Endpoint: /api/nearby/mrt?lat=&lng=&radius=
     */
    @GetMapping("/nearby/mrt")
    public List<TransportTypeModel> getNearbyMRT(@RequestParam double lat,
                                            @RequestParam double lng,
                                            @RequestParam(defaultValue = "500") int radius) {
        return travelService.getNearbyMRT(lat, lng, radius);
    }

    /**
     * Provides nearby Bus stops 
     * Endpoint: /api/nearby/bus?lat=&lng=&radius=
     */
    @GetMapping("/nearby/bus")
    public List<TransportTypeModel> getNearbyBus(@RequestParam double lat,
                                            @RequestParam double lng,
                                            @RequestParam(defaultValue = "500") int radius) {
        return travelService.getNearbyBus(lat, lng, radius);
    }
}