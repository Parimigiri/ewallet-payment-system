package com.ewallet.payment.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO for creating a new wallet for an existing customer.
 */
@Data
public class WalletCreateRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Initial balance is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Balance must be zero or positive")
    private BigDecimal initialBalance;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO 4217 code (e.g. INR, USD)")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be uppercase letters only (e.g. INR)")
    private String currency;
}
