package com.flightapp.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class InventoryRequest {
    private String airlineCode;
    private String flightNumber;
    private String fromPlace;
    private String toPlace;
    private LocalDateTime departureDateTime;
    private LocalDateTime arrivalDateTime;
    private Integer totalSeats;
    private Double oneWayPrice;
    private Double roundTripPrice;
    private Boolean mealAvailable;
}
