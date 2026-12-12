package com.marketplace.payment.strategy;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.domain.PaymentResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PaymentStrategyTest {

    @Test
    void stripeStrategyReturnsStripeResult() {
        PaymentStrategy strategy =
                new SimulatedStripePaymentStrategy();

        BigDecimal amount = new BigDecimal("24.99");

        PaymentResult result =
                strategy.processPayment(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        amount
                );

        assertNotNull(result);
        assertEquals(
                PaymentProcessor.SIMULATED_STRIPE,
                result.paymentProcessor()
        );
        assertEquals(amount, result.amount());
        assertNotNull(result.processorReference());
        assertFalse(result.processorReference().isBlank());
    }

    @Test
    void paypalStrategyReturnsPaypalResult() {
        PaymentStrategy strategy =
                new SimulatedPayPalPaymentStrategy();

        BigDecimal amount = new BigDecimal("35.50");

        PaymentResult result =
                strategy.processPayment(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        amount
                );

        assertNotNull(result);
        assertEquals(
                PaymentProcessor.SIMULATED_PAYPAL,
                result.paymentProcessor()
        );
        assertEquals(amount, result.amount());
        assertNotNull(result.processorReference());
        assertFalse(result.processorReference().isBlank());
    }
}