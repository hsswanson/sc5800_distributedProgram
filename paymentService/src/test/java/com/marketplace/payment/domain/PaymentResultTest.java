package com.marketplace.payment.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentResultTest {

    @Test
    void storesPaymentResultValues() {
        BigDecimal amount = new BigDecimal("24.99");

        PaymentResult result =
                new PaymentResult(
                        PaymentProcessor.SIMULATED_STRIPE,
                        "stripe_sim_123",
                        amount
                );

        assertEquals(
                PaymentProcessor.SIMULATED_STRIPE,
                result.paymentProcessor()
        );
        assertEquals(
                "stripe_sim_123",
                result.processorReference()
        );
        assertEquals(amount, result.amount());
    }
}