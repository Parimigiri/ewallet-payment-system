package com.ewallet.payment.service.impl;

import com.ewallet.payment.dto.request.CustomerCreateRequest;
import com.ewallet.payment.dto.response.CustomerResponse;
import com.ewallet.payment.entity.Customer;
import com.ewallet.payment.exception.ResourceNotFoundException;
import com.ewallet.payment.repository.CustomerRepository;
import com.ewallet.payment.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of CustomerService.
 *
 * @Slf4j        → Lombok injects a 'log' field (SLF4J logger) — no boilerplate.
 * @RequiredArgsConstructor → Lombok generates a constructor for all 'final' fields,
 *               which Spring uses for dependency injection (preferred over @Autowired).
 * @Transactional(readOnly = true) at class level → every method runs in a
 *               read-only transaction by default (faster, no dirty-check overhead).
 *               Write methods override this with @Transactional.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional   // write operation — overrides the class-level readOnly = true
    public CustomerResponse createCustomer(CustomerCreateRequest request) {
        log.info("Creating customer with email: {}", request.getEmail());

        // Map DTO → Entity (never pass the raw DTO or entity across layers)
        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        Customer saved = customerRepository.save(customer);
        log.info("Customer created successfully with ID: {}", saved.getCustomerId());

        return toResponse(saved);
    }

    @Override
    public CustomerResponse getCustomerById(Long customerId) {
        log.info("Fetching customer with ID: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

        return toResponse(customer);
    }

    // ---- Private mapper — keeps the controller and service clean ----

    private CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .createdAt(customer.getCreatedAt())
                .build();
    }
}
