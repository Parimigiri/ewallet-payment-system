package com.ewallet.payment.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO for initiating a payment from a wallet to a merchant.
 *
 * HCL Spec (Initiation phase):
 *   - Capture product details, product cost, currency, and merchant details
 *   - Validate wallet balance is sufficient
 *   - Check if it is a valid currency to trade
 *   - Invoke Payment Service if validations pass
 */
@Data
public class PaymentRequest {

    @NotNull(message = "Wallet ID is required")
    private Long walletId;

    @NotNull(message = "Merchant ID is required")
    private Long merchantId;

    // ------- Product details (HCL Spec) -------

    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    private String productName;

    @NotNull(message = "Product cost is required")
    @DecimalMin(value = "0.01", message = "Product cost must be greater than zero")
    private BigDecimal productCost;

    // ISO 4217 currency code — validated against supported currencies list
    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO 4217 code (e.g. INR, USD)")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be uppercase letters (e.g. INR)")
    private String currency;
}
