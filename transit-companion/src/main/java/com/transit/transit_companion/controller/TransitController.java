package com.transit.transit_companion.controller;

import com.transit.transit_companion.model.TransitRoute;
import com.transit.transit_companion.service.TransitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
@CrossOrigin(origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500"
})
@RequiredArgsConstructor
public class TransitController {

    private final TransitService service;

    @GetMapping

    public ResponseEntity<?> getAllRoutes() {
        try {
            return ResponseEntity.ok(service.getAllRoutes());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<TransitRoute>> getByType(
            @PathVariable String type) {

        return ResponseEntity.ok(
                service.getByType(type)
        );
    }

    @GetMapping("/{routeNumber}")
    public ResponseEntity<TransitRoute> getByRouteNumber(
            @PathVariable String routeNumber) {

        return service.getByRouteNumber(routeNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TransitRoute> createRoute(
            @RequestBody TransitRoute route) {

        return ResponseEntity.ok(
                service.saveRoute(route)
        );
    }

    @PatchMapping("/{id}/delay")
    public ResponseEntity<TransitRoute> updateDelay(
            @PathVariable String id,
            @RequestParam int minutes) {

        return ResponseEntity.ok(
                service.updateDelay(id, minutes)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoute(
            @PathVariable String id) {

        service.deleteRoute(id);

        return ResponseEntity.noContent().build();
    }
}