package com.axity.renta.controller;

import com.axity.renta.dto.RentalRequest;
import com.axity.renta.dto.ReturnRequest;
import com.axity.renta.entity.Rental;
import com.axity.renta.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<Rental> getAll(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return rentalService.findByStatus(status.toUpperCase());
        }
        return rentalService.findAll();
    }

    @PostMapping
    public Rental create(@Valid @RequestBody RentalRequest request, Authentication auth) {
        return rentalService.createRental(request, auth.getName());
    }

    @PutMapping("/{id}/return")
    public Rental returnVehicle(@PathVariable Long id, @Valid @RequestBody ReturnRequest request) {
        return rentalService.returnVehicle(id, request);
    }
}