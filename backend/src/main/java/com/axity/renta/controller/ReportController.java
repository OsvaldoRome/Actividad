package com.axity.renta.controller;

import com.axity.renta.entity.Rental;
import com.axity.renta.entity.Vehicle;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public ReportController(RentalRepository rentalRepository,
                            VehicleRepository vehicleRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping("/completed-rentals")
    public List<Rental> getCompletedRentals() {
        return rentalRepository.findByStatus("COMPLETED");
    }

    @GetMapping("/active-rentals")
    public List<Rental> getActiveRentals() {
        return rentalRepository.findByStatus("ACTIVE");
    }

    @GetMapping("/vehicle-availability")
    public List<Vehicle> getVehicleAvailability() {
        return vehicleRepository.findAll();
    }
}