package com.marketplace.payment.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PaymentTransactionTest {

    @Test
    void createsTransactionWithExpectedValues() {
        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("24.99");

        PaymentTransaction transaction =
                new PaymentTransaction(
                        orderId,
                        buyerId,
                        amount,
                        PaymentProcessor.SIMULATED_STRIPE,
                        "stripe_sim_123"
                );

        assertEquals(orderId, transaction.getOrderId());
        assertEquals(buyerId, transaction.getBuyerId());
        assertEquals(amount, transaction.getAmount());
        assertEquals(
                PaymentProcessor.SIMULATED_STRIPE,
                transaction.getPaymentProcessor()
        );
        assertEquals(
                "stripe_sim_123",
                transaction.getProcessorReference()
        );
    }

    @Test
    void initializesCreatedAtWhenConstructed() {
        OffsetDateTime before =
                OffsetDateTime.now();

        PaymentTransaction transaction =
                new PaymentTransaction(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        new BigDecimal("10.00"),
                        PaymentProcessor.SIMULATED_PAYPAL,
                        "paypal_sim_123"
                );

        OffsetDateTime after =
                OffsetDateTime.now();

        assertNotNull(transaction.getCreatedAt());
        assertEquals(
                true,
                !transaction.getCreatedAt().isBefore(before)
                        && !transaction.getCreatedAt().isAfter(after)
        );
    }

    @Test
    void supportsSimulatedPaypal() {
        PaymentTransaction transaction =
                new PaymentTransaction(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        new BigDecimal("15.50"),
                        PaymentProcessor.SIMULATED_PAYPAL,
                        "paypal_sim_456"
                );

        assertEquals(
                PaymentProcessor.SIMULATED_PAYPAL,
                transaction.getPaymentProcessor()
        );
    }
}