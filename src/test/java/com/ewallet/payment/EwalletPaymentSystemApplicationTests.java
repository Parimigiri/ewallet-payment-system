package com.ewallet.payment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test — verifies that the Spring application context loads
 * without errors. If any bean wiring is broken (missing dependency,
 * config error, etc.) this test fails immediately.
 *
 * Think of it as a compile-time + runtime health check for your
 * entire dependency tree.
 */
@SpringBootTest
@ActiveProfiles("test")
class EwalletPaymentSystemApplicationTests {

    @Test
    void contextLoads() {
        // If Spring context starts successfully, this test passes.
        // No assertions needed — the test itself is the assertion.
    }
}
