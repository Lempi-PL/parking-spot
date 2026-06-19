package com.example.parking.model;

import jakarta.persistence.*;
import lombok.Data; // Automatycznie generuje gettery, settery, toString


@Entity
@Table(name = "vehicles")
@Data
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Autoinkrementacja ID
    private Long id;

    @Column(nullable = false, unique = true) // The registration number must be unique.
    private String licensePlate;

    private boolean isVip = false; // False by default
    private boolean isBlacklisted = false; // False by default
}