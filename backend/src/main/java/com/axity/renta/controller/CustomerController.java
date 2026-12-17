package com.axity.renta.controller;

import com.axity.renta.entity.Customer;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.repository.CustomerRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado"));
    }

    @PostMapping
    public Customer create(@RequestBody Customer customer) {
        return customerRepository.save(customer);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @RequestBody Customer details) {
        Customer customer = getById(id);
        customer.setFullName(details.getFullName());
        customer.setAddress(details.getAddress());
        customer.setBirthDate(details.getBirthDate());
        customer.setPhoneNumber(details.getPhoneNumber());
        return customerRepository.save(customer);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        customerRepository.deleteById(id);
    }
}