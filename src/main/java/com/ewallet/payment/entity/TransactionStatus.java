package com.ewallet.payment.entity;

/**
 * Lifecycle states of a payment transaction.
 *
 * Using an enum (stored as VARCHAR) is cleaner and type-safe
 * compared to raw String constants like "SUCCESS" / "FAILED".
 */
public enum TransactionStatus {
    PENDING,
    SUCCESS,
    FAILED
}
