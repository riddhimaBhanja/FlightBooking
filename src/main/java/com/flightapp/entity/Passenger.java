package com.flightapp.entity;
import lombok.Data;
import jakarta.persistence.*;
@Data
@Entity
@Table(name = "passenger")
public class Passenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    private String name;
    private String gender;
    private Integer age;
    private String seatNumber;
}
