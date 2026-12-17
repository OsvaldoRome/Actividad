package com.axity.renta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ReturnRequest(
    @NotNull(message = "La fecha real de devolución es obligatoria")
    LocalDate actualReturnDate,
    @NotBlank(message = "El estado final del vehículo es obligatorio (AVAILABLE o MAINTENANCE)")
    String vehicleStatus,
    String notes
) {}