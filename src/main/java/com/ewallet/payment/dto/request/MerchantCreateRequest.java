package com.ewallet.payment.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for registering a new merchant.
 */
@Data
public class MerchantCreateRequest {

    @NotBlank(message = "Merchant name is required")
    @Size(max = 150, message = "Merchant name must not exceed 150 characters")
    private String merchantName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;
}
