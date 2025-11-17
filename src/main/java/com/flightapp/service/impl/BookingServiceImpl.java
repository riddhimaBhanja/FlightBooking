package com.flightapp.service.impl;

import java.time.LocalDateTime;
import java.util.Collections;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flightapp.dto.BookRequest;
import com.flightapp.entity.Booking;
import com.flightapp.entity.FlightInventory;
import com.flightapp.entity.Passenger;
import com.flightapp.exception.ResourceNotFoundException;
import com.flightapp.repository.BookingRepository;
import com.flightapp.repository.FlightInventoryRepository;
import com.flightapp.repository.PassengerRepository;
import com.flightapp.service.BookingService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final FlightInventoryRepository flightInventoryRepository;
    private final PassengerRepository passengerRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    @Override
    public String bookFlight(Long flightId, BookRequest request) {

        FlightInventory inventory = flightInventoryRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found"));

        if (inventory.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available");
        }

        // Create and save passenger entity
        Passenger passenger = new Passenger();
        passenger.setName(request.getPassengerName());
        passenger.setAge(request.getAge());
        passenger.setGender(request.getPassengerGender());
        passenger.setSeatNumber("AUTO"); // Optional - can generate dynamically
        Passenger savedPassenger = passengerRepository.save(passenger);

        // Create booking entity
        Booking booking = new Booking();
        booking.setFlight(inventory);
        booking.setBookingDateTime(LocalDateTime.now());
        booking.setJourneyDate(inventory.getDepartureDateTime().toLocalDate());
        booking.setNoOfSeats(1);
        booking.setUserName(request.getPassengerName());
        booking.setUserEmail(request.getUserEmail());
        booking.setMealType(Boolean.TRUE.equals(inventory.getMealAvailable()) ? "YES" : "NO");
        booking.setStatus("CONFIRMED");
        booking.setPassengers(Collections.singletonList(savedPassenger));

        Booking savedBooking = bookingRepository.save(booking);

        // Update seat availability
        inventory.setAvailableSeats(inventory.getAvailableSeats() - 1);
        flightInventoryRepository.save(inventory);

        return "Booking Successful. Booking ID: " + savedBooking.getId();
    }
}
