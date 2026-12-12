package com.marketplace.payment.dto;

import com.marketplace.payment.domain.PaymentTransaction;

import java.math.BigDecimal;

public record PaymentResponse(
        String processorReference,
        String paymentProcessor,
        BigDecimal amount
) {
    public static PaymentResponse from(
            PaymentTransaction transaction
    ) {
        return new PaymentResponse(
                transaction.getProcessorReference(),
                transaction.getPaymentProcessor().name(),
                transaction.getAmount()
        );
    }
}