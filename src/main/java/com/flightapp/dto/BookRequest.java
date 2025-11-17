package com.flightapp.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class BookRequest {

    private String passengerName;
    private String userEmail;
    private LocalDate journeyDate;
    private Integer noOfSeats;
    private String mealType;
    private Integer age;
    private String passengerGender;
    private List<PassengerRequest> passengers;
}
