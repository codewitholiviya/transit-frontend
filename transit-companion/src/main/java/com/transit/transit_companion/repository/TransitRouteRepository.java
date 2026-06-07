package com.transit.transit_companion.repository;

import com.transit.transit_companion.model.TransitRoute;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransitRouteRepository
        extends MongoRepository<TransitRoute, String> {


    List<TransitRoute> findByType(String type);

    List<TransitRoute> findByStatus(String status);

    Optional<TransitRoute> findByRouteNumber(String routeNumber);


}
