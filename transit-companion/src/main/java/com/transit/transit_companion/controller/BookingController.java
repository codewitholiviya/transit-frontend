package com.transit.transit_companion.controller;

import com.transit.transit_companion.model.Booking;
import com.transit.transit_companion.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500"
})
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    // Save Booking
    @PostMapping
    public Booking saveBooking(@RequestBody Booking booking) {

        // Generate unique booking id
        booking.setBookingId(System.currentTimeMillis());

        System.out.println("========== NEW BOOKING ==========");
        System.out.println("Booking ID : " + booking.getBookingId());
        System.out.println("User Email : " + booking.getUserEmail());
        System.out.println("Route      : " + booking.getRoute());
        System.out.println("From       : " + booking.getFrom());
        System.out.println("To         : " + booking.getTo());
        System.out.println("Date       : " + booking.getTravelDate());
        System.out.println("Passengers : " + booking.getPassengers());
        System.out.println("Payment    : " + booking.getPaymentStatus());
        System.out.println("Amount     : " + booking.getAmount());

        Booking savedBooking = bookingRepository.save(booking);

        System.out.println("Saved Mongo ID : " + savedBooking.getId());
        System.out.println("Saved Booking ID : " + savedBooking.getBookingId());
        System.out.println("================================");

        return savedBooking;
    }

    // Get bookings by email
    @GetMapping("/{email}")
    public List<Booking> getBookings(
            @PathVariable String email) {

        System.out.println("Fetching bookings for: " + email);

        return bookingRepository.findByUserEmail(email);
    }

    // Get single booking by bookingId
    @GetMapping("/track/{bookingId}")
    public Booking getBookingByBookingId(
            @PathVariable Long bookingId) {

        System.out.println("Searching Booking ID : " + bookingId);

        Booking booking =
                bookingRepository.findByBookingId(bookingId);

        if (booking == null) {
            throw new RuntimeException("Booking Not Found");
        }

        return booking;
    }
}