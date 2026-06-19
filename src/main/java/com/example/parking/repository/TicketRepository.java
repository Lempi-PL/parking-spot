package com.example.parking.repository;

import com.example.parking.model.Ticket;
import com.example.parking.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByVehicleAndIsPaidFalse(Vehicle vehicle);
}
