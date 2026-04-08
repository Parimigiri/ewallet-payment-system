package com.ewallet.payment.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO for creating a new customer.
 * Using a dedicated DTO (not the entity directly) keeps the API
 * decoupled from the database schema.
 */
@Data
public class CustomerCreateRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "Phone must be 7-15 digits")
    private String phone;
}
