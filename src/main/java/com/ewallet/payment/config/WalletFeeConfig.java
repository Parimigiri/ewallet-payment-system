package com.ewallet.payment.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Centralises wallet fee configuration.
 *
 * The fee percentage is read from application.properties so it can be
 * changed per environment without touching code.
 *
 * @Value injects the property value at startup.
 * e.g.  ewallet.fee.percentage=2.00  →  feePercentage = 2.00 (means 2%)
 */
@Configuration
@Getter
public class WalletFeeConfig {

    @Value("${ewallet.fee.percentage:2.00}")
    private BigDecimal feePercentage;

    /**
     * Calculates the fee for a given transaction amount.
     * fee = amount * (feePercentage / 100)
     */
    public BigDecimal calculateFee(BigDecimal amount) {
        return amount.multiply(feePercentage)
                .divide(BigDecimal.valueOf(100), 4, java.math.RoundingMode.HALF_UP);
    }
}
