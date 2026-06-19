package com.example.parking;

import com.example.parking.model.Ticket;
import com.example.parking.service.ParkingService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
// @Transactional ensures that after each test, the database returns to its state prior to the test (test purity).
@Transactional
public class ParkingSpotApplicationTests {

	@Autowired
	private ParkingService parkingService;

	// --- TEST 1: Attempting to enter twice with the same car ---
	@Test
	public void testEnterTwice_shouldThrowException() {
		String plate = "DOUBLE_CAR";

		// 1. First entry (should be successful)
		parkingService.enterParking(plate);

		// 2. Attempt to enter a second time (should throw an error)
		Exception exception = Assertions.assertThrows(RuntimeException.class, () -> {
			parkingService.enterParking(plate);
		});

		// 3. Verification of the error message
		Assertions.assertTrue(exception.getMessage().contains("Vehicle is already in the parking lot!"));
		System.out.println("Test 1 passed: The system does not allow double entry.");
	}

	// --- TEST 2: Attempt to enter a car from the blacklist ---
	@Test
	public void testEnterBlacklisted_shouldThrowException() {
		String plate = "BAD_CAR";

		// 1. Adding a car to the blacklist (by the service, simulating the admin's action)
		parkingService.setBlacklistStatus(plate, true);

		// 2. Attempt to enter
		Exception exception = Assertions.assertThrows(RuntimeException.class, () -> {
			parkingService.enterParking(plate);
		});

		// 3. Verification
		Assertions.assertTrue(exception.getMessage().contains("The vehicle is on the blacklist!"));
		System.out.println("Test 2 passed: The system blocks cars from the blacklist.");
	}

	// --- TEST 3: Attempt to reserve an occupied seat ---
	@Test
	public void testReserveOccupiedSpot_shouldThrowException() {

		// Scenario: Car A pulls in. The admin tries to reserve the same spot where Car A is parked.

		String carA = "CAR_A";
		String carB = "CAR_B";

		// 1. Car A enters
		Ticket ticket = parkingService.enterParking(carA);

		// 2. Get the number of the spot that car A actually took
		int occupiedSpotNumber = ticket.getSpot().getNumber();

		// 3. The administrator attempts to reserve the SAME spot for Car B.
		Exception exception = Assertions.assertThrows(RuntimeException.class, () -> {
			parkingService.createReservation(carB, occupiedSpotNumber, 60);
		});

		// 4. Verification
		Assertions.assertTrue(exception.getMessage().contains("Another vehicle is currently occupying the parking space!"));
		System.out.println("Test 3 passed: The system does not allow you to reserve an occupied spot.");
	}

	// --- TEST 4: Attempt to drive a car that is not in the database ---
	@Test
	public void testExitWithoutEntering_shouldThrowException() {
		String plate = "GHOST_CAR";

		// Attempt to leave the "ghost"
		Exception exception = Assertions.assertThrows(RuntimeException.class, () -> {
			parkingService.exitParking(plate);
		});

		//  Check in the system whether the vehicle exists at all.
		//  The message is “Vehicle not found,” not “No active ticket”
		Assertions.assertTrue(exception.getMessage().contains("Vehicle not found!"));
		System.out.println("Test 4 passed: The system does not allow a vehicle that is not in the database to leave.");
	}
}