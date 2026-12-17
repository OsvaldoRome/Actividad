package com.axity.renta.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "El número de empleado es obligatorio")
    String employeeNumber,
    @NotBlank(message = "La contraseña es obligatoria")
    String password
) {}