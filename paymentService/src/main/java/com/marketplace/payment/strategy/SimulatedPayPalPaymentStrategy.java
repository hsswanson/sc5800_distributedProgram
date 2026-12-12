package com.marketplace.payment.strategy;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.domain.PaymentResult;

import java.math.BigDecimal;
import java.util.UUID;

public class SimulatedPayPalPaymentStrategy
        implements PaymentStrategy {

    @Override
    public PaymentResult processPayment(
            UUID orderId,
            UUID buyerId,
            BigDecimal amount
    ) {
        return new PaymentResult(
                PaymentProcessor.SIMULATED_PAYPAL,
                "paypal_sim_" + UUID.randomUUID(),
                amount
        );
    }
}