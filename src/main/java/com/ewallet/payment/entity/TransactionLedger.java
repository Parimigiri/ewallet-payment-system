package com.ewallet.payment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Double-entry bookkeeping record for every transaction.
 *
 * For each payment:
 *   - One DEBIT entry  → amount leaves the customer's wallet
 *   - One CREDIT entry → amount arrives at the merchant side
 *
 * This provides a full audit trail and is standard practice
 * in financial systems (banks, payment gateways, etc.).
 */
@Entity
@Table(name = "transaction_ledger")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ledger_id")
    private Long ledgerId;

    // The parent transaction this ledger line belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ledger_transaction"))
    private Transaction transaction;

    // Amount debited (taken) from the source wallet. Null for credit lines.
    @Column(name = "debit_amount", precision = 19, scale = 4)
    private BigDecimal debitAmount;

    // Amount credited (received) at destination. Null for debit lines.
    @Column(name = "credit_amount", precision = 19, scale = 4)
    private BigDecimal creditAmount;

    // Short label: "WALLET_DEBIT" or "MERCHANT_CREDIT" — makes reports readable
    @Column(name = "description", length = 100)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
