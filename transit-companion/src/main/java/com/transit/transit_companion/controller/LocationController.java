package com.transit.transit_companion.controller;

import com.transit.transit_companion.model.VehicleLocation;
import com.transit.transit_companion.repository.LocationRepository;
import com.transit.transit_companion.service.LocationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/location")
@CrossOrigin(origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500"
})
public class LocationController {

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationService locationService;

    @GetMapping("/{routeId}")
    public VehicleLocation getLocation(
            @PathVariable String routeId) {

        return locationRepository.findByRouteId(routeId);
    }

    // ===== UPDATE BY URL =====
    @PostMapping("/update/{routeId}")
    public VehicleLocation updateLocationByRoute(
            @PathVariable String routeId,
            @RequestParam double latitude,
            @RequestParam double longitude) {

        VehicleLocation vehicle =
                locationRepository.findByRouteId(routeId);

        if (vehicle == null) {
            vehicle = new VehicleLocation();
            vehicle.setRouteId(routeId);
        }

        vehicle.setLatitude(latitude);
        vehicle.setLongitude(longitude);
        vehicle.setTimestamp(System.currentTimeMillis());

        VehicleLocation saved =
                locationRepository.save(vehicle);

        locationService.broadcastLocation(saved);

        return saved;
    }

    // ===== JSON BODY UPDATE =====
    @PostMapping("/update")
    public VehicleLocation updateLocation(
            @RequestBody VehicleLocation location) {

        location.setTimestamp(
                System.currentTimeMillis());

        VehicleLocation saved =
                locationRepository.save(location);

        locationService.broadcastLocation(saved);

        return saved;
    }
}