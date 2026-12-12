package com.marketplace.payment.strategy;

import com.marketplace.payment.domain.PaymentResult;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentStrategy {
    PaymentResult processPayment(
            UUID orderId,
            UUID buyerId,
            BigDecimal amount
    );
}