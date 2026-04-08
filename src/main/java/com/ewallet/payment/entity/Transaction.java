package com.ewallet.payment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Records every payment made from a wallet to a merchant.
 *
 * Updated per HCL Spec to include:
 * - Product details (HCL: "capture product details, product cost, currency")
 * - Wallet fee (HCL: "wallet fee collected after successful payment")
 * - Net amount to merchant = amount - walletFee
 */
@Entity
@Table(name = "transaction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;

    // Full amount deducted from customer wallet
    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    // Fee collected by the e-wallet platform (e.g. 2% of amount)
    @Column(name = "wallet_fee", precision = 19, scale = 4)
    private BigDecimal walletFee;

    // Net amount credited to merchant = amount - walletFee
    @Column(name = "net_amount", precision = 19, scale = 4)
    private BigDecimal netAmount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransactionStatus status;

    // HCL Spec: "Initiation phase: capture product details, product cost, currency"
    @Column(name = "product_name", length = 200)
    private String productName;

    @Column(name = "product_cost", precision = 19, scale = 4)
    private BigDecimal productCost;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_transaction_wallet"))
    private Wallet wallet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_transaction_merchant"))
    private Merchant merchant;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
