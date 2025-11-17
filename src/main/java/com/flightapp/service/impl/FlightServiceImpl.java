package com.flightapp.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flightapp.dto.BookRequest;
import com.flightapp.dto.FlightSearchRequest;
import com.flightapp.dto.InventoryRequest;
import com.flightapp.entity.Airline;
import com.flightapp.entity.Booking;
import com.flightapp.entity.FlightInventory;
import com.flightapp.entity.Passenger;
import com.flightapp.exception.BusinessException;
import com.flightapp.exception.ResourceNotFoundException;
import com.flightapp.repository.AirlineRepository;
import com.flightapp.repository.BookingRepository;
import com.flightapp.repository.FlightInventoryRepository;
import com.flightapp.service.FlightService;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Service
public class FlightServiceImpl implements FlightService {

    private final AirlineRepository airlineRepository;
    private final FlightInventoryRepository flightInventoryRepository;
    private final BookingRepository bookingRepository;

    public FlightServiceImpl(AirlineRepository airlineRepository,
                             FlightInventoryRepository flightInventoryRepository,
                             BookingRepository bookingRepository) {
        this.airlineRepository = airlineRepository;
        this.flightInventoryRepository = flightInventoryRepository;
        this.bookingRepository = bookingRepository;
    }

    // ----------------- ADD INVENTORY -----------------
    @Override
    @Transactional
    public FlightInventory addInventory(InventoryRequest request) {
    	System.out.println("DEBUG AirlineCode = [" + request.getAirlineCode() + "]");
        Airline airline = airlineRepository.findByCode(request.getAirlineCode())
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found with code: " + request.getAirlineCode()));

        FlightInventory inventory = new FlightInventory();
        inventory.setAirline(airline);
        inventory.setFlightNumber(request.getFlightNumber());
        inventory.setFromPlace(request.getFromPlace());
        inventory.setToPlace(request.getToPlace());
        inventory.setDepartureDateTime(request.getDepartureDateTime());
        inventory.setArrivalDateTime(request.getArrivalDateTime());
        inventory.setTotalSeats(request.getTotalSeats());
        inventory.setAvailableSeats(request.getTotalSeats());
        inventory.setOneWayPrice(request.getOneWayPrice());
        inventory.setRoundTripPrice(request.getRoundTripPrice());
        inventory.setMealAvailable(request.getMealAvailable());

        return flightInventoryRepository.save(inventory);
    }

    // ----------------- SEARCH FLIGHTS -----------------
    @Override
    public List<FlightInventory> searchFlights(FlightSearchRequest request) {
        LocalDate journeyDate = request.getJourneyDate();
        LocalDateTime start = journeyDate.atStartOfDay();
        LocalDateTime end = journeyDate.plusDays(1).atStartOfDay();

        return flightInventoryRepository.findByFromPlaceAndToPlaceAndDepartureDateTimeBetween(
                request.getFromPlace(),
                request.getToPlace(),
                start,
                end
        );
    }

    // ----------------- BOOK TICKET -----------------
    @Override
    @Transactional
    public Booking bookTicket(Long flightId, BookRequest request) {
        FlightInventory flight = flightInventoryRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + flightId));

        if (flight.getAvailableSeats() < request.getNoOfSeats()) {
            throw new BusinessException("Not enough seats available");
        }

        String pnr = generatePnr();

        Booking booking = new Booking();
        booking.setPnr(pnr);
        booking.setFlight(flight);
        booking.setUserName(request.getPassengerName());
        booking.setUserEmail(request.getUserEmail());
        booking.setJourneyDate(request.getJourneyDate());
        booking.setNoOfSeats(request.getNoOfSeats());
        booking.setMealType(request.getMealType());
        booking.setStatus("CONFIRMED");
        booking.setBookingDateTime(LocalDateTime.now());

        List<Passenger> passengers = request.getPassengers().stream().map(p -> {
                    Passenger passenger = new Passenger();
                    passenger.setBooking(booking);
                    passenger.setName(p.getName());
                    passenger.setGender(p.getGender());
                    passenger.setAge(p.getAge());
                    passenger.setSeatNumber(p.getSeatNumber());
                    return passenger;
                }).toList();
                

        booking.setPassengers(passengers);

        // reduce available seats
        flight.setAvailableSeats(flight.getAvailableSeats() - request.getNoOfSeats());

        bookingRepository.save(booking);
        flightInventoryRepository.save(flight);

        return booking;
    }

    // ----------------- GET TICKET BY PNR -----------------
    @Override
    public Booking getTicketByPnr(String pnr) {
        return bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with PNR: " + pnr));
    }

    // ----------------- BOOKING HISTORY -----------------
    @Override
    public List<Booking> getBookingHistory(String emailId) {
        return bookingRepository.findByUserEmailOrderByBookingDateTimeDesc(emailId);
    }

    // ----------------- CANCEL TICKET -----------------
    @Override
    @Transactional
    public void cancelTicket(String pnr) {
        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with PNR: " + pnr));

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new BusinessException("Ticket is already cancelled");
        }

        LocalDate journeyDate = booking.getJourneyDate();
        // simple 24-hour rule based on dates
        if (!journeyDate.isAfter(LocalDate.now().plusDays(1))) {
            throw new BusinessException("Ticket can be cancelled only 24 hours before journey date");
        }

        booking.setStatus("CANCELLED");

        FlightInventory flight = booking.getFlight();
        flight.setAvailableSeats(flight.getAvailableSeats() + booking.getNoOfSeats());

        bookingRepository.save(booking);
        flightInventoryRepository.save(flight);
    }

    // ----------------- HELPER -----------------
    private String generatePnr() {
        int num = (int) (Math.random() * 900000) + 100000; // 6 digits
        return "PNR" + num;
        
    }
}