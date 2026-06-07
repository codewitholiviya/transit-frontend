package com.transit.transit_companion.controller;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/journey")
@CrossOrigin(origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500"
})
public class JourneyController {

    private int progress = 0;

    @GetMapping("/{bookingId}")
    public Map<String, Object> getJourneyStatus(
            @PathVariable String bookingId) {

        Map<String, Object> data =
                new HashMap<>();

        progress += 10;

        if(progress > 100){
            progress = 100;
        }

        data.put(
                "currentStop",
                "Station " + (progress / 10)
        );

        data.put(
                "nextStop",
                "Station " + ((progress / 10) + 1)
        );

        data.put(
                "eta",
                (100 - progress) / 10 + " mins"
        );

        data.put(
                "progress",
                progress
        );

        return data;
    }
}