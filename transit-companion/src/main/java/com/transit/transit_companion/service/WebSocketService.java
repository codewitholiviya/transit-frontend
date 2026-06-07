package com.transit.transit_companion.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendJourneyUpdate(Object data) {

        messagingTemplate.convertAndSend(
                "/topic/journey",
                data
        );
    }
}