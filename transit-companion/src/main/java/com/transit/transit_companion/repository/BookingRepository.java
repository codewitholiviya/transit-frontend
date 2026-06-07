package com.transit.transit_companion.repository;

import com.transit.transit_companion.model.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BookingRepository
        extends MongoRepository<Booking, String> {

    List<Booking> findByUserEmail(String userEmail);

    Booking findByBookingId(Long bookingId);
}