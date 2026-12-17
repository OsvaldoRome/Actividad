package com.axity.renta.controller;

import com.axity.renta.entity.Vehicle;
import com.axity.renta.entity.VehicleCategory;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.repository.VehicleCategoryRepository;
import com.axity.renta.repository.VehicleRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class VehicleController {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;

    public VehicleController(VehicleRepository vehicleRepository,
                             VehicleCategoryRepository categoryRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/categories")
    public List<VehicleCategory> getCategories() {
        return categoryRepository.findAll();
    }

    @GetMapping("/vehicles")
    public List<Vehicle> getVehicles(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return vehicleRepository.findByStatus(status.toUpperCase());
        }
        return vehicleRepository.findAll();
    }

    @PostMapping("/vehicles")
    public Vehicle createVehicle(@RequestBody Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    @PutMapping("/vehicles/{id}")
    public Vehicle updateVehicle(@PathVariable Long id, @RequestBody Vehicle details) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Vehículo no encontrado"));
        vehicle.setBrand(details.getBrand());
        vehicle.setModel(details.getModel());
        vehicle.setYear(details.getYear());
        vehicle.setLicensePlate(details.getLicensePlate());
        vehicle.setCategory(details.getCategory());
        vehicle.setDailyRate(details.getDailyRate());
        vehicle.setStatus(details.getStatus());
        return vehicleRepository.save(vehicle);
    }
}