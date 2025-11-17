package com.flightapp.controller;

import com.flightapp.dto.*;
import com.flightapp.entity.Booking;
import com.flightapp.entity.FlightInventory;
import com.flightapp.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1.0/flight")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    // POST /airline/inventory/add
    @PostMapping("/airline/inventory/add")
    public ResponseEntity<FlightInventory> addInventory(
            @Valid @RequestBody InventoryRequest request) {
        FlightInventory saved = flightService.addInventory(request);
        return ResponseEntity.ok(saved);
    }

    // POST /search
    @PostMapping("/search")
    public ResponseEntity<List<FlightInventory>> searchFlights(@Valid @RequestBody FlightSearchRequest request)
 {
        List<FlightInventory> flights = flightService.searchFlights(request);
        return ResponseEntity.ok(flights);
    }

    // POST /booking/{flightid}
    @PostMapping("/booking/{flightId}")
    public ResponseEntity<Booking> bookTicket(
            @PathVariable Long flightId,
            @Valid @RequestBody BookRequest request) {
        Booking booking = flightService.bookTicket(flightId, request);
        return ResponseEntity.ok(booking);
    }

    // GET /ticket/{pnr}
    @GetMapping("/ticket/{pnr}")
    public ResponseEntity<Booking> getTicket(@PathVariable String pnr) {
        Booking booking = flightService.getTicketByPnr(pnr);
        return ResponseEntity.ok(booking);
    }

    // GET /booking/history/{emailId}
    @GetMapping("/booking/history/{emailId}")
    public ResponseEntity<List<Booking>> getHistory(@PathVariable String emailId) {
        List<Booking> bookings = flightService.getBookingHistory(emailId);
        return ResponseEntity.ok(bookings);
    }

    // DELETE /booking/cancel/{pnr}
    @DeleteMapping("/booking/cancel/{pnr}")
    public ResponseEntity<String> cancelTicket(@PathVariable String pnr) {
        flightService.cancelTicket(pnr);
        return ResponseEntity.ok("Ticket cancelled successfully");
    }
}
