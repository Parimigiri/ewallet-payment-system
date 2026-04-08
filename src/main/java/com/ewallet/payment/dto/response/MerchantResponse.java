package com.ewallet.payment.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Outbound DTO for merchant data.
 */
@Getter
@Builder
public class MerchantResponse {
    private Long merchantId;
    private String merchantName;
    private String email;
    private LocalDateTime createdAt;
}
