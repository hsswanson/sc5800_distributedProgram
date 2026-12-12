package com.marketplace.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record ProcessPaymentRequest(
        @NotNull
        UUID orderId,

        @NotNull
        UUID buyerId,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotBlank
        String paymentProcessor
) {
}