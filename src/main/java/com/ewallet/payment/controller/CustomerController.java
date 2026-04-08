package com.ewallet.payment.controller;

import com.ewallet.payment.dto.request.CustomerCreateRequest;
import com.ewallet.payment.dto.response.ApiResponse;
import com.ewallet.payment.dto.response.CustomerResponse;
import com.ewallet.payment.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for customer operations.
 *
 * Controllers are kept thin — no business logic here.
 * Their only job: receive the HTTP request, call the service, return the response.
 *
 * @Valid on @RequestBody triggers the Jakarta Validation annotations
 * defined in the DTO (e.g. @NotBlank, @Email). If validation fails,
 * GlobalExceptionHandler catches it and returns a 400 with field errors.
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Register and look up customers")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new customer")
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CustomerCreateRequest request) {

        CustomerResponse customer = customerService.createCustomer(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Customer registered successfully", customer));
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomer(
            @PathVariable Long customerId) {

        CustomerResponse customer = customerService.getCustomerById(customerId);
        return ResponseEntity.ok(ApiResponse.success("Customer fetched successfully", customer));
    }
}
