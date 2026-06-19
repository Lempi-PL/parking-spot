package com.example.parking.repository;

import com.example.parking.model.ParkingSpot;
import com.example.parking.model.Reservation;
import com.example.parking.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Finds a reservation for a specific vehicle that is still valid (endTime > now)
    Optional<Reservation> findByVehicleAndEndTimeAfterOrderByStartTimeDesc(Vehicle vehicle, LocalDateTime now);
    // Finds all currently valid reservations (to know which seats are occupied “on paper”)
    List<Reservation> findByEndTimeAfter(LocalDateTime now);

    // Searches for reservations assigned to a specific LOCATION (spot) that are still valid after the ‘now’ time.
    List<Reservation> findBySpotAndEndTimeAfter(ParkingSpot spot, LocalDateTime now);
}
