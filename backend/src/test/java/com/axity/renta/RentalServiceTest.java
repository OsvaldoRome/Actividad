package com.axity.renta;

import com.axity.renta.dto.RentalRequest;
import com.axity.renta.dto.ReturnRequest;
import com.axity.renta.entity.Customer;
import com.axity.renta.entity.Employee;
import com.axity.renta.entity.Rental;
import com.axity.renta.entity.Vehicle;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.repository.CustomerRepository;
import com.axity.renta.repository.EmployeeRepository;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleRepository;
import com.axity.renta.service.RentalService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock RentalRepository rentalRepository;
    @Mock CustomerRepository customerRepository;
    @Mock VehicleRepository vehicleRepository;
    @Mock EmployeeRepository employeeRepository;

    @InjectMocks RentalService rentalService;

    @Test
    void createRental_availableVehicle_setsRentedAndCalculatesCost() {
        Customer c = new Customer(); c.setId(1L);
        Vehicle v = new Vehicle(); v.setId(1L); v.setStatus("AVAILABLE"); v.setDailyRate(BigDecimal.valueOf(500));
        Employee e = new Employee(); e.setEmployeeNumber("EMP001");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(c));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(v));
        when(employeeRepository.findByEmployeeNumber("EMP001")).thenReturn(Optional.of(e));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalRequest req = new RentalRequest(1L, 1L, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 13), "Prueba");
        Rental result = rentalService.createRental(req, "EMP001");

        assertEquals("ACTIVE", result.getStatus());
        assertEquals("RENTED", v.getStatus());
        assertEquals(BigDecimal.valueOf(1500), result.getTotalCost());
    }

    @Test
    void createRental_maintenanceVehicle_throwsBusinessException() {
        Customer c = new Customer(); c.setId(1L);
        Vehicle v = new Vehicle(); v.setId(2L); v.setStatus("MAINTENANCE");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(c));
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(v));

        RentalRequest req = new RentalRequest(1L, 2L, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), null);
        assertThrows(BusinessException.class, () -> rentalService.createRental(req, "EMP001"));
    }

    @Test
    void returnVehicle_activeRental_setsCompletedAndReleasesVehicle() {
        Vehicle v = new Vehicle(); v.setStatus("RENTED");
        Rental r = new Rental(); r.setId(10L); r.setStatus("ACTIVE"); r.setVehicle(v);

        when(rentalRepository.findById(10L)).thenReturn(Optional.of(r));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        ReturnRequest req = new ReturnRequest(LocalDate.of(2026, 12, 13), "AVAILABLE", "Sin daños");
        Rental result = rentalService.returnVehicle(10L, req);

        assertEquals("COMPLETED", result.getStatus());
        assertEquals("AVAILABLE", v.getStatus());
    }
}