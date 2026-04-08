package com.ewallet.payment.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound DTO for wallet data.
 * We never return the raw Wallet entity to avoid leaking JPA internals
 * (lazy-load proxies, circular references, hidden fields).
 */
@Getter
@Builder
public class WalletResponse {
    private Long walletId;
    private Long customerId;
    private String customerName;
    private BigDecimal balance;
    private String currency;
    private LocalDateTime createdAt;
}
