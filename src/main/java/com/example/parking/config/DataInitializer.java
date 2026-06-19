package com.example.parking.config;

import com.example.parking.model.ParkingSpot;
import com.example.parking.model.Tariff;
import com.example.parking.repository.ParkingSpotRepository;
import com.example.parking.repository.TariffRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Component
public class DataInitializer implements CommandLineRunner {

    private final ParkingSpotRepository spotRepository;
    private final TariffRepository tariffRepository;

    // Injecting dependencies via the constructor
    public DataInitializer(ParkingSpotRepository spotRepository, TariffRepository tariffRepository) {
        this.spotRepository = spotRepository;
        this.tariffRepository = tariffRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 2. Creation of 10 parking spaces (if they do not exist)
        if (tariffRepository.count() == 0) {
            Tariff standardTariff = new Tariff();
            standardTariff.setName("Standard");
            standardTariff.setPricePerHour(new BigDecimal("6.00"));
            tariffRepository.save(standardTariff);
            System.out.println(">>> Standard tariff created.");
        }


        if (spotRepository.count() == 0) {
            for (int i = 1; i <= 10; i++) {
                ParkingSpot spot = new ParkingSpot();
                spot.setNumber(i);
                spot.setOccupied(false);
                spotRepository.save(spot);
            }
            System.out.println(">>> 10 parking spots have been created");
        }
    }
}