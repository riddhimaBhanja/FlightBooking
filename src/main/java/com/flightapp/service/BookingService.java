package com.flightapp.service;

import com.flightapp.dto.BookRequest;

public interface BookingService {
    String bookFlight(Long flightId, BookRequest request);
}
