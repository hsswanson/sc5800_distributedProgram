package com.marketplace.order.client;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentServiceClient {

    PaymentResult processPayment(
            UUID orderId,
            UUID buyerId,
            BigDecimal amount,
            String paymentProcessor
    );

    record PaymentResult(
            String processorReference,
            String paymentProcessor,
            BigDecimal amount
    ) {
    }
}