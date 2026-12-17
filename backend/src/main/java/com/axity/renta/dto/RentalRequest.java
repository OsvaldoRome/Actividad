package com.axity.renta.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RentalRequest(
    @NotNull(message = "El ID del cliente es obligatorio")
    Long customerId,
    @NotNull(message = "El ID del vehículo es obligatorio")
    Long vehicleId,
    @NotNull(message = "La fecha de inicio es obligatoria")
    LocalDate startDate,
    @NotNull(message = "La fecha esperada de devolución es obligatoria")
    LocalDate expectedEndDate,
    String notes
) {}