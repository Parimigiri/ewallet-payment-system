package com.ewallet.payment.dto.response;

import com.ewallet.payment.entity.TransactionStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound DTO for a completed payment transaction.
 *
 * Shows the full financial breakdown per HCL Spec:
 *   amount        = full amount deducted from wallet
 *   walletFee     = fee collected by the platform
 *   netAmount     = amount credited to merchant (amount - walletFee)
 */
@Getter
@Builder
public class TransactionResponse {
    private Long transactionId;
    private Long walletId;
    private Long merchantId;
    private String merchantName;

    // Product details
    private String productName;
    private BigDecimal productCost;

    // Financial breakdown
    private BigDecimal amount;          // deducted from customer wallet
    private BigDecimal walletFee;       // platform fee collected
    private BigDecimal netAmount;       // credited to merchant
    private String currency;

    private TransactionStatus status;
    private LocalDateTime createdAt;
}
