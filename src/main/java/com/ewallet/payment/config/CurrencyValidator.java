package com.ewallet.payment.config;

import com.ewallet.payment.exception.InvalidCurrencyException;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Validates currencies at the initiation phase of a payment.
 *
 * HCL Spec: "Initiation phase: Check if it is valid currency to trade."
 *
 * Two checks are performed:
 *   1. The requested currency is in the supported list (ISO 4217 subset)
 *   2. The wallet's currency matches the payment currency (no cross-currency
 *      payments without explicit FX conversion — out of scope for now)
 */
@Component
public class CurrencyValidator {

    // Supported tradeable currencies — extend this list as needed
    private static final Set<String> SUPPORTED_CURRENCIES = Set.of(
            "INR", "USD", "EUR", "GBP", "AED", "SGD", "JPY", "AUD", "CAD"
    );

    /**
     * Validates that the given currency code is supported for trading.
     * @throws InvalidCurrencyException if currency is not supported
     */
    public void validateSupported(String currency) {
        if (!SUPPORTED_CURRENCIES.contains(currency.toUpperCase())) {
            throw new InvalidCurrencyException(
                    "Currency '" + currency + "' is not supported for trading. " +
                    "Supported currencies: " + SUPPORTED_CURRENCIES);
        }
    }

    /**
     * Validates that the payment currency matches the wallet's currency.
     * A customer cannot pay in USD from an INR wallet without conversion.
     * @throws InvalidCurrencyException if currencies don't match
     */
    public void validateCurrencyMatch(String walletCurrency, String paymentCurrency) {
        if (!walletCurrency.equalsIgnoreCase(paymentCurrency)) {
            throw new InvalidCurrencyException(
                    "Currency mismatch: Wallet currency is '" + walletCurrency +
                    "' but payment currency is '" + paymentCurrency + "'. " +
                    "Cross-currency payments are not supported.");
        }
    }
}
