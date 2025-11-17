package com.flightapp.repository;
import lombok.Data;
import com.flightapp.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnr(String pnr);

    List<Booking> findByUserEmailOrderByBookingDateTimeDesc(String email);
    
}
