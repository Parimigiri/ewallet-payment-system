package com.ewallet.payment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a digital wallet owned by a customer.
 *
 * NOTE: BigDecimal is always used for monetary values — never Double/Float,
 * because floating-point arithmetic loses precision (e.g. 0.1 + 0.2 ≠ 0.3).
 */
@Entity
@Table(name = "wallet")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wallet_id")
    private Long walletId;

    // precision=19 digits total, scale=4 decimal places — handles large amounts accurately
    @Column(name = "balance", nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    // ISO 4217 currency code, e.g. "INR", "USD"
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    // Many wallets → one customer (FK: customer_id in wallet table)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_wallet_customer"))
    private Customer customer;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
