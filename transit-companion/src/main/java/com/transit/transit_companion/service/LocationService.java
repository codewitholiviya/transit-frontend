package com.transit.transit_companion.service;

import com.transit.transit_companion.model.VehicleLocation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class LocationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;


    public void broadcastLocation(VehicleLocation vehicle) {

        messagingTemplate.convertAndSend(
                "/topic/location",
                vehicle
        );
    }
}