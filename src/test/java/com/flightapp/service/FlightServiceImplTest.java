package com.flightapp.service;

import com.flightapp.dto.BookRequest;
import com.flightapp.dto.PassengerRequest;
import com.flightapp.entity.FlightInventory;
import com.flightapp.exception.BusinessException;
import com.flightapp.repository.AirlineRepository;
import com.flightapp.repository.BookingRepository;
import com.flightapp.repository.FlightInventoryRepository;
import com.flightapp.service.impl.FlightServiceImpl;
import org.junit.jupiter.api.Test;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class FlightServiceImplTest {

    @Test
    void bookTicket_shouldThrowWhenNotEnoughSeats() {

        AirlineRepository airlineRepository = mock(AirlineRepository.class);
        FlightInventoryRepository flightRepo = mock(FlightInventoryRepository.class);
        BookingRepository bookingRepo = mock(BookingRepository.class);

        FlightServiceImpl service = new FlightServiceImpl(airlineRepository, flightRepo, bookingRepo);

        FlightInventory flight = new FlightInventory();
        flight.setId(1L);
        flight.setAvailableSeats(1);

        when(flightRepo.findById(1L)).thenReturn(Optional.of(flight));

        BookRequest req = new BookRequest();
        req.setPassengerName("Test User");
        req.setUserEmail("test@example.com");
        req.setJourneyDate(LocalDate.now().plusDays(5));
        req.setNoOfSeats(2);
        req.setMealType("VEG");

        PassengerRequest p = new PassengerRequest();
        p.setName("P1");
        p.setGender("F");
        p.setAge(22);
        p.setSeatNumber("1A");
        req.setPassengers(List.of(p));

        assertThrows(BusinessException.class, () -> service.bookTicket(1L, req));
    }
}
