package com.ewallet.payment.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO for adding funds (top-up) to an existing wallet.
 */
@Data
public class TopUpRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Top-up amount must be greater than zero")
    private BigDecimal amount;
}
