package com.transit.transit_companion.service;

import com.transit.transit_companion.model.Stop;
import com.transit.transit_companion.model.TransitRoute;
import com.transit.transit_companion.model.VehicleLocation;
import com.transit.transit_companion.repository.LocationRepository;
import com.transit.transit_companion.repository.TransitRouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransitService {

    private final TransitRouteRepository routeRepository;
    private final LocationRepository locationRepository;
    private final WebSocketService webSocketService;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");

    public List<TransitRoute> getAllRoutes() {

        List<TransitRoute> routes = routeRepository.findAll();

        for (TransitRoute route : routes) {

            if (route.getStops() == null ||
                    route.getStops().isEmpty()) {
                continue;
            }

            VehicleLocation vehicle =
                    locationRepository.findByRouteId(
                            route.getRouteNumber()
                    );

            int currentIndex = findCurrentStopIndex(
                    route,
                    vehicle
            );

            updateStops(
                    route,
                    currentIndex
            );

            updateProgress(
                    route,
                    currentIndex
            );

            updateArrivalTime(route);
            webSocketService.sendJourneyUpdate(
                    route
            );
        }

        return routes;
    }

    public List<TransitRoute> getByType(
            String type) {

        return routeRepository.findByType(
                type.toUpperCase()
        );
    }

    public Optional<TransitRoute> getByRouteNumber(
            String routeNumber) {

        return routeRepository.findByRouteNumber(
                routeNumber
        );
    }

    public TransitRoute saveRoute(
            TransitRoute route) {

        TransitRoute saved =
                routeRepository.save(route);

        webSocketService.sendJourneyUpdate(saved);

        return saved;
    }


    public TransitRoute updateDelay(
            String id,
            int delayMinutes) {

        TransitRoute route =
                routeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Route not found"
                                ));

        route.setDelayMinutes(
                delayMinutes
        );

        route.setStatus(
                delayMinutes > 0
                        ? "DELAYED"
                        : "ON_TIME"
        );

        TransitRoute updated =
                routeRepository.save(route);

        webSocketService.sendJourneyUpdate(
                updated
        );

        return updated;
    }
    public void deleteRoute(
            String id) {

        routeRepository.deleteById(id);
    }

    private int findCurrentStopIndex(
            TransitRoute route,
            VehicleLocation vehicle) {

        if (vehicle == null) {
            return 0;
        }

        int currentIndex = 0;

        double minDistance =
                Double.MAX_VALUE;

        for (int i = 0;
             i < route.getStops().size();
             i++) {

            Stop stop =
                    route.getStops().get(i);

            double distance =
                    calculateDistance(
                            vehicle.getLatitude(),
                            vehicle.getLongitude(),
                            stop.getLatitude(),
                            stop.getLongitude()
                    );

            if (distance < minDistance) {

                minDistance = distance;
                currentIndex = i;
            }
        }

        return currentIndex;
    }

    private void updateStops(
            TransitRoute route,
            int currentIndex) {

        LocalTime now =
                LocalTime.now();

        List<Stop> stops =
                route.getStops();

        for (int i = 0;
             i < stops.size();
             i++) {

            Stop stop =
                    stops.get(i);

            try {

                LocalTime scheduled =
                        LocalTime.parse(
                                stop.getScheduledTime(),
                                FORMATTER
                        );

                if (i < currentIndex) {

                    stop.setStatus("PASSED");

                    stop.setActualTime(
                            scheduled
                                    .plusMinutes(
                                            route.getDelayMinutes()
                                    )
                                    .format(FORMATTER)
                    );
                }

                else if (i == currentIndex) {

                    stop.setStatus("CURRENT");

                    stop.setActualTime(
                            now.format(
                                    FORMATTER
                            )
                    );
                }

                else {

                    stop.setStatus("UPCOMING");

                    int etaMinutes =
                            (i - currentIndex) * 2;

                    stop.setActualTime(
                            now.plusMinutes(
                                            etaMinutes +
                                                    route.getDelayMinutes()
                                    )
                                    .format(
                                            FORMATTER
                                    )
                    );
                }

            } catch (Exception e) {

                stop.setActualTime(
                        stop.getScheduledTime()
                );
            }
        }
    }

    private void updateProgress(
            TransitRoute route,
            int currentIndex) {

        int totalStops =
                route.getStops().size();

        int progress =
                Math.min(
                        100,
                        (int) (
                                ((double) currentIndex
                                        / (totalStops - 1))
                                        * 100
                        )
                );

        route.setProgressPercent(
                progress
        );
    }

    private void updateArrivalTime(
            TransitRoute route) {

        try {

            Stop lastStop =
                    route.getStops().get(
                            route.getStops().size() - 1
                    );

            LocalTime arrival =
                    LocalTime.parse(
                            lastStop.getScheduledTime(),
                            FORMATTER
                    );

            route.setActualArrival(
                    arrival.plusMinutes(
                                    route.getDelayMinutes()
                            )
                            .format(
                                    FORMATTER
                            )
            );

        } catch (Exception e) {

            route.setActualArrival(
                    route.getStops()
                            .get(
                                    route.getStops().size() - 1
                            )
                            .getActualTime()
            );
        }
    }

    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        double x = lat1 - lat2;
        double y = lon1 - lon2;

        return Math.sqrt(
                (x * x) +
                        (y * y)
        );
    }
}