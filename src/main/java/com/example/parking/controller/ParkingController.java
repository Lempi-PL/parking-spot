package com.example.parking.controller;

import com.example.parking.model.Reservation;
import com.example.parking.model.Ticket;
import com.example.parking.service.ParkingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    // Endpoint 1: Vehicle entry
    // Example call: POST http://localhost:8080/api/parking/enter/WA12345
    @PostMapping("/enter/{licensePlate}")
    public ResponseEntity<String> enterParking(@PathVariable String licensePlate) {
        try {
            Ticket ticket = parkingService.enterParking(licensePlate);
            return ResponseEntity.ok("Entry successful. Location number: " + ticket.getSpot().getNumber() + ". Start: " + ticket.getStartTime() + "\n");
        } catch (RuntimeException e) {
            // Error 400 (Bad Request) returned with a message, e.g., “No seats available.”
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint 2: Vehicle departure
    // Example call: POST http://localhost:8080/api/parking/exit/WA12345
    @PostMapping("/exit/{licensePlate}")
    public ResponseEntity<String> exitParking(@PathVariable String licensePlate) {
        try {
            Ticket ticket = parkingService.exitParking(licensePlate);
            return ResponseEntity.ok("Departure completed. To be paid: " + ticket.getCost() + " $.\n");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint 3: Evacuation Management
    // Example call: POST http://localhost:8080/api/parking/emergency/true (enable)
    // or POST .../emergency/false (disable)
    @PostMapping("/emergency/{status}")
    public ResponseEntity<String> setEmergencyMode(@PathVariable boolean status) {
        parkingService.setEmergencyMode(status);
        String mode = status ? "ON" : "OFF";
        return ResponseEntity.ok("Evacuation mode: " + mode + "\n");
    }

    // Endpoint 4: Setting VIP status
    // Example: POST http://localhost:8080/api/parking/admin/vip/WA12345/true
    @PostMapping("/admin/vip/{licensePlate}/{status}")
    public ResponseEntity<String> setVip(@PathVariable String licensePlate, @PathVariable boolean status) {
        parkingService.setVipStatus(licensePlate, status);
        return ResponseEntity.ok("VIP status updated for " + licensePlate + " to: " + status + "\n");
    }

    // Endpoint 5: Setting Blacklist status
    // Example: POST http://localhost:8080/api/parking/admin/blacklist/WA12345/true
    @PostMapping("/admin/blacklist/{licensePlate}/{status}")
    public ResponseEntity<String> setBlacklist(@PathVariable String licensePlate, @PathVariable boolean status) {
        parkingService.setBlacklistStatus(licensePlate, status);
        return ResponseEntity.ok("Updated Blacklist for " + licensePlate + " to: " + status + "\n");
    }

    // Endpoint 6: Seat reservation
    // Example: POST http://localhost:8080/api/parking/admin/reserve/WA12345/1/60
    // (reserve seat no. 1 for WA12345 for 60 minutes)
    @PostMapping("/admin/reserve/{licensePlate}/{spotNumber}/{durationMinutes}")
    public ResponseEntity<String> reserveSpot(
            @PathVariable String licensePlate,
            @PathVariable int spotNumber,
            @PathVariable int durationMinutes) {
        try {
            Reservation res = parkingService.createReservation(licensePlate, spotNumber, durationMinutes);
            return ResponseEntity.ok("Reserved a spot " + res.getSpot().getNumber() + " until " + res.getEndTime() + "\n");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}