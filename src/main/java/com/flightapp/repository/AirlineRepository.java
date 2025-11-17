package com.flightapp.repository;

import com.flightapp.entity.Airline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AirlineRepository extends JpaRepository<Airline, Long> {

    @Query("SELECT a FROM Airline a WHERE UPPER(TRIM(a.code)) = UPPER(TRIM(:code))")
    Optional<Airline> findByCode(@Param("code") String code);
}