package com.ewallet.payment.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Outbound DTO for customer data.
 */
@Getter
@Builder
public class CustomerResponse {
    private Long customerId;
    private String name;
    private String email;
    private String phone;
    private LocalDateTime createdAt;
}
