package com.ewallet.payment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Structured audit trail for every significant event in the payment lifecycle.
 *
 * HCL Spec: "Audit information must be captured throughout the transaction."
 *
 * An audit entry is written at each stage:
 *   PAYMENT_INITIATED → BALANCE_CHECKED → CURRENCY_VALIDATED →
 *   AMOUNT_DEDUCTED   → FEE_COLLECTED   → MERCHANT_CREDITED  →
 *   LEDGER_UPDATED    → NOTIFICATION_SENT → PAYMENT_COMPLETED
 *
 * On failure:
 *   PAYMENT_FAILED → COMPENSATION_TRIGGERED
 */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;

    // Which transaction this audit entry belongs to (nullable for pre-transaction events)
    @Column(name = "transaction_id")
    private Long transactionId;

    // The step/event that occurred (e.g. "PAYMENT_INITIATED", "FEE_COLLECTED")
    @Column(name = "event", nullable = false, length = 60)
    private String event;

    // Human-readable description of what happened
    @Column(name = "description", nullable = false, length = 500)
    private String description;

    // PASS, FAIL, INFO
    @Column(name = "status", nullable = false, length = 10)
    private String status;

    // Which service/class generated this audit entry
    @Column(name = "source", length = 100)
    private String source;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
