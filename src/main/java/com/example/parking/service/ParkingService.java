package com.example.parking.service;

import com.example.parking.model.ParkingSpot;
import com.example.parking.model.Reservation;
import com.example.parking.model.Tariff;
import com.example.parking.model.Ticket;
import com.example.parking.model.Vehicle;
import com.example.parking.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
@Service
public class ParkingService {

    private final VehicleRepository vehicleRepository;
    private final ParkingSpotRepository spotRepository;
    private final TicketRepository ticketRepository;
    private final TariffRepository tariffRepository;

    // Global flag for evacuation
    private boolean emergencyMode = false;

    private final ReservationRepository reservationRepository;

    public ParkingService(VehicleRepository vehicleRepository, ParkingSpotRepository spotRepository,
                          TicketRepository ticketRepository, TariffRepository tariffRepository,
                          ReservationRepository reservationRepository) {
        this.vehicleRepository = vehicleRepository;
        this.spotRepository = spotRepository;
        this.ticketRepository = ticketRepository;
        this.tariffRepository = tariffRepository;
        this.reservationRepository = reservationRepository;
    }

    // --- EVACUATION LOGIC ---
    public void setEmergencyMode(boolean active) {
        this.emergencyMode = active;
    }

    public boolean isEmergencyMode() {
        return emergencyMode;
    }

    // --- ENTRY LOGIC ---
    @Transactional
    public Ticket enterParking(String licensePlate) {
        if (emergencyMode) {
            throw new RuntimeException("Evacuation! No entry!\n");
        }

        LocalDateTime now = LocalDateTime.now();

        // 1. Znajdź lub utwórz pojazd
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseGet(() -> {
                    Vehicle v = new Vehicle();
                    v.setLicensePlate(licensePlate);
                    return vehicleRepository.save(v);
                });

        if (vehicle.isBlacklisted()) {
            throw new RuntimeException("The vehicle is on the blacklist!\n");
        }

        if (ticketRepository.findByVehicleAndIsPaidFalse(vehicle).isPresent()) {
            throw new RuntimeException("Vehicle is already in the parking lot!\n");
        }

        // --- RESERVATION LOGIC ---
        ParkingSpot spot;

        // Check if I have an active reservation
        Optional<Reservation> myReservation = reservationRepository.findByVehicleAndEndTimeAfterOrderByStartTimeDesc(vehicle, now);

        if (myReservation.isPresent()) {
            // I'm taking my reserved spot
            spot = myReservation.get().getSpot();
            if (spot.isOccupied()) {
                throw new RuntimeException("The spot is currently occupied!\n");
            }
        }
        else {
            // I don't have a reservation -> I'm looking for any available spot THAT IS NOT RESERVED
            List<ParkingSpot> freeSpots = spotRepository.findByIsOccupiedFalse();

            // Find all active reservations made by others
            List<Reservation> activeReservations = reservationRepository.findByEndTimeAfter(now);

            // Extract the IDs of spots occupied by reservations
            java.util.Set<Long> reservedSpotIds = activeReservations.stream()
                    .map(r -> r.getSpot().getId())
                    .collect(java.util.stream.Collectors.toSet());

            // Filter out the reserved spots from the list of available spots
            java.util.List<ParkingSpot> actuallyFreeSpots = freeSpots.stream()
                    .filter(s -> !reservedSpotIds.contains(s.getId()))
                    .collect(java.util.stream.Collectors.toList());

            if (actuallyFreeSpots.isEmpty()) {
                throw new RuntimeException("No spots available (all are occupied or reserved)!\n");
            }

            spot = actuallyFreeSpots.get(0); // Take the first available
        }

        // Take your spot and create a ticket
        spot.setOccupied(true);
        spotRepository.save(spot);

        Ticket ticket = new Ticket();
        ticket.setVehicle(vehicle);
        ticket.setSpot(spot);
        ticket.setStartTime(now);
        ticket.setPaid(false);

        return ticketRepository.save(ticket);
    }

    // --- LOGIC OF DEPARTURE AND PAYMENT ---
    @Transactional
    public Ticket exitParking(String licensePlate) {
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseThrow(() -> new RuntimeException("Vehicle not found!\n"));

        Ticket ticket = ticketRepository.findByVehicleAndIsPaidFalse(vehicle)
                .orElseThrow(() -> new RuntimeException("No active ticket!\n"));

        // Set the end time
        ticket.setEndTime(LocalDateTime.now());

        // Calculate the cost
        long hours = Duration.between(ticket.getStartTime(), ticket.getEndTime()).toHours();
        if (hours == 0) hours = 1; // Minimum 1 godzina

        // Download the tariff
        Tariff tariff = tariffRepository.findAll().get(0);
        BigDecimal cost = tariff.getPricePerHour().multiply(BigDecimal.valueOf(hours));

        // If VIP, 50% discount
        if (vehicle.isVip()) {
            cost = cost.multiply(BigDecimal.valueOf(0.5));
        }

        ticket.setCost(cost);
        ticket.setPaid(true);

        // Free Spot
        ParkingSpot spot = ticket.getSpot();
        spot.setOccupied(false);
        spotRepository.save(spot);

        return ticketRepository.save(ticket);
    }

    // --- VEHICLE MANAGEMENT ---

    @Transactional
    public void setVipStatus(String licensePlate, boolean isVip) {
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseGet(() -> {
                    Vehicle v = new Vehicle();
                    v.setLicensePlate(licensePlate);
                    return v;
                });
        vehicle.setVip(isVip);
        vehicleRepository.save(vehicle);
    }

    @Transactional
    public void setBlacklistStatus(String licensePlate, boolean isBlacklisted) {
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseGet(() -> {
                    Vehicle v = new Vehicle();
                    v.setLicensePlate(licensePlate);
                    return v;
                });
        vehicle.setBlacklisted(isBlacklisted);
        vehicleRepository.save(vehicle);
    }

    // --- RESERVATIONS ---
    @Transactional
    public Reservation createReservation(String licensePlate, int spotNumber, int durationMinutes) {
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseGet(() -> {
                    Vehicle v = new Vehicle();
                    v.setLicensePlate(licensePlate);
                    return vehicleRepository.save(v);
                });

        ParkingSpot spot = spotRepository.findByNumber(spotNumber)
                .orElseThrow(() -> new RuntimeException("The place does not exist!\n"));

        // --- PHYSICAL CHECK OF OCCUPANCY  ---
        if (spot.isOccupied()) {
            throw new RuntimeException("Another vehicle is currently occupying the parking space!\n");
        }

        // --- CHECKING AVAILABILITY BY OTHER RESERVATIONS (NEW) ---
        // Retrieving a list of all reservations for this location that have not yet expired (endTime > now)
        List<Reservation> conflictingReservations = reservationRepository.findBySpotAndEndTimeAfter(spot, LocalDateTime.now());

        // If the list is not empty, it means that someone else has already reserved this spot for that time.
        if (!conflictingReservations.isEmpty()) {
            throw new RuntimeException("This spot is already reserved by someone else for that time!\n");
        }
        // --- CHECKING IF THE VEHICLE HAS ANOTHER RESERVATION  ---
        if (reservationRepository.findByVehicleAndEndTimeAfterOrderByStartTimeDesc(vehicle, LocalDateTime.now()).isPresent()) {
            throw new RuntimeException("The vehicle already has an active reservation!\n");
        }

        LocalDateTime now = LocalDateTime.now();
        Reservation reservation = new Reservation();
        reservation.setVehicle(vehicle);
        reservation.setSpot(spot);
        reservation.setStartTime(now);
        reservation.setEndTime(now.plusMinutes(durationMinutes));

        return reservationRepository.save(reservation);
    }
}