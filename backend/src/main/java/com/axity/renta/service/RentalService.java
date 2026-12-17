package com.axity.renta.service;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;

    public RentalService(RentalRepository rentalRepository,
                         CustomerRepository customerRepository,
                         VehicleRepository vehicleRepository,
                         EmployeeRepository employeeRepository) {
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Rental> findAll() {
        return rentalRepository.findAll();
    }

    public List<Rental> findByStatus(String status) {
        return rentalRepository.findByStatus(status);
    }

    @Transactional
    public Rental createRental(RentalRequest req, String employeeNumber) {
        if (req.expectedEndDate().isBefore(req.startDate())) {
            throw new BusinessException("La fecha de devolución no puede ser anterior a la fecha de inicio");
        }

        Customer customer = customerRepository.findById(req.customerId())
                .orElseThrow(() -> new BusinessException("Cliente no encontrado"));

        Vehicle vehicle = vehicleRepository.findById(req.vehicleId())
                .orElseThrow(() -> new BusinessException("Vehículo no encontrado"));

        if (!"AVAILABLE".equalsIgnoreCase(vehicle.getStatus())) {
            throw new BusinessException("El vehículo no está disponible. Estado actual: " + vehicle.getStatus());
        }

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new BusinessException("Empleado no encontrado"));

        long days = ChronoUnit.DAYS.between(req.startDate(), req.expectedEndDate());
        if (days == 0) days = 1; // Mínimo 1 día de renta

        BigDecimal totalCost = vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));

        vehicle.setStatus("RENTED");
        vehicleRepository.save(vehicle);

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(req.startDate());
        rental.setExpectedEndDate(req.expectedEndDate());
        rental.setTotalCost(totalCost);
        rental.setStatus("ACTIVE");
        rental.setNotes(req.notes());

        return rentalRepository.save(rental);
    }

    @Transactional
    public Rental returnVehicle(Long rentalId, ReturnRequest req) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new BusinessException("Renta no encontrada"));

        if (!"ACTIVE".equalsIgnoreCase(rental.getStatus())) {
            throw new BusinessException("La renta ya fue finalizada previamente");
        }

        String nextStatus = req.vehicleStatus().toUpperCase();
        if (!"AVAILABLE".equals(nextStatus) && !"MAINTENANCE".equals(nextStatus)) {
            throw new BusinessException("El estado final debe ser AVAILABLE o MAINTENANCE");
        }

        rental.setActualReturnDate(req.actualReturnDate());
        rental.setStatus("COMPLETED");
        if (req.notes() != null && !req.notes().isBlank()) {
            rental.setNotes(req.notes());
        }

        Vehicle vehicle = rental.getVehicle();
        vehicle.setStatus(nextStatus);
        vehicleRepository.save(vehicle);

        return rentalRepository.save(rental);
    }
}