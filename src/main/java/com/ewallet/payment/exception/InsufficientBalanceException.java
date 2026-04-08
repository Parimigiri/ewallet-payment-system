package com.ewallet.payment.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a wallet does not have enough funds to complete a payment.
 * Maps automatically to HTTP 422 Unprocessable Entity — semantically correct
 * because the request is valid but cannot be fulfilled due to business logic.
 */
@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(Long walletId, double available, double requested) {
        super(String.format(
                "Wallet [%d] has insufficient balance. Available: %.2f, Requested: %.2f",
                walletId, available, requested));
    }
}
