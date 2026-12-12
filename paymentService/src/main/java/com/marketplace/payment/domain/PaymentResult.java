package com.marketplace.payment.domain;

import java.math.BigDecimal;

public record PaymentResult(
        PaymentProcessor paymentProcessor,
        String processorReference,
        BigDecimal amount
) {
}