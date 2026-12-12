package com.marketplace.payment.repository;

import com.marketplace.payment.PaymentApplication;
import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.domain.PaymentTransaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@ContextConfiguration(classes = PaymentApplication.class)
class PaymentTransactionRepositoryTest {

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Test
    void savesAndFindsPaymentTransaction() {
        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();

        PaymentTransaction transaction =
                new PaymentTransaction(
                        orderId,
                        buyerId,
                        new BigDecimal("24.99"),
                        PaymentProcessor.SIMULATED_STRIPE,
                        "stripe_sim_123"
                );

        PaymentTransaction saved =
                paymentTransactionRepository.save(transaction);

        assertNotNull(saved.getId());

        PaymentTransaction found =
                paymentTransactionRepository.findById(
                        saved.getId()
                ).orElseThrow();

        assertEquals(orderId, found.getOrderId());
        assertEquals(buyerId, found.getBuyerId());
        assertEquals(
                new BigDecimal("24.99"),
                found.getAmount()
        );
        assertEquals(
                PaymentProcessor.SIMULATED_STRIPE,
                found.getPaymentProcessor()
        );
    }

    @Test
    void storesPayPalTransactions() {
        PaymentTransaction transaction =
                new PaymentTransaction(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        new BigDecimal("35.50"),
                        PaymentProcessor.SIMULATED_PAYPAL,
                        "paypal_sim_456"
                );

        PaymentTransaction saved =
                paymentTransactionRepository.save(transaction);

        PaymentTransaction found =
                paymentTransactionRepository.findById(
                        saved.getId()
                ).orElseThrow();

        assertEquals(
                PaymentProcessor.SIMULATED_PAYPAL,
                found.getPaymentProcessor()
        );
    }
}