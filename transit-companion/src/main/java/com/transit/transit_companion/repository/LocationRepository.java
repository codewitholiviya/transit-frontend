package com.transit.transit_companion.repository;

import com.transit.transit_companion.model.VehicleLocation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LocationRepository
        extends MongoRepository<VehicleLocation, String> {

    VehicleLocation findByRouteId(String routeId);
}