package com.ewallet.payment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Records the wallet service fee collected on every successful payment.
 *
 * HCL Spec: "Wallet fee must be collected after successful processing of payment;
 * merchant account must be credited with money AFTER deducting the wallet fee."
 *
 * Fee flow per payment:
 *   Customer wallet  →  deduct full amount
 *   WalletFee record →  fee = amount * feePercentage
 *   Merchant credit  →  amount - fee   (net amount)
 */
@Entity
@Table(name = "wallet_fee")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fee_id")
    private Long feeId;

    // The transaction this fee was collected for
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_wallet_fee_transaction"))
    private Transaction transaction;

    @Column(name = "fee_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal feePercentage;     // e.g. 2.00 means 2%

    @Column(name = "fee_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal feeAmount;         // actual fee in currency units

    @Column(name = "net_merchant_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal netMerchantAmount; // amount credited to merchant after fee

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "collected_at", nullable = false, updatable = false)
    private LocalDateTime collectedAt;

    @PrePersist
    protected void onCreate() {
        this.collectedAt = LocalDateTime.now();
    }
}
