package com.axity.renta.dto;

public record LoginResponse(
    String token,
    String employeeNumber,
    String fullName,
    String role
) {}