package com.axity.renta.controller;

import com.axity.renta.dto.LoginRequest;
import com.axity.renta.dto.LoginResponse;
import com.axity.renta.entity.Employee;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.repository.EmployeeRepository;
import com.axity.renta.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(EmployeeRepository employeeRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Employee employee = employeeRepository.findByEmployeeNumber(request.employeeNumber())
                .orElseThrow(() -> new BusinessException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.password(), employee.getPasswordHash())) {
            throw new BusinessException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(employee.getEmployeeNumber(), employee.getRole());
        return new LoginResponse(token, employee.getEmployeeNumber(), employee.getFullName(), employee.getRole());
    }
}