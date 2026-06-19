package com.example.parking.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Data
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // When he drove in
    private LocalDateTime startTime;

    // When did he leave (null if he is still standing there)
    private LocalDateTime endTime;

    // Calculated cost
    private BigDecimal cost;

    // Is it paid for?
    private boolean isPaid = false;

    // Relationship: One ticket belongs to one vehicle
    @ManyToOne
    @JoinColumn(name = "vehicle_id") // Column in the database that holds the vehicle ID
    private Vehicle vehicle;

    // Relationship: One ticket assigned to one seat
    @ManyToOne
    @JoinColumn(name = "spot_id")
    private ParkingSpot spot;
}