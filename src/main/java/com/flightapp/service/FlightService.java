package com.flightapp.service;

import com.flightapp.dto.*;
import com.flightapp.entity.Booking;
import com.flightapp.entity.FlightInventory;
import java.util.List;

public interface FlightService {

    FlightInventory addInventory(InventoryRequest request);

    List<FlightInventory> searchFlights(FlightSearchRequest request);

    Booking bookTicket(Long flightId, BookRequest request);

    Booking getTicketByPnr(String pnr);

    List<Booking> getBookingHistory(String emailId);
    

    void cancelTicket(String pnr);
}
