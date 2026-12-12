package com.marketplace.order.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderCommand(

        @NotNull
        UUID listingId,

        @NotNull
        UUID buyerId,

        @NotBlank
        String shippingCarrier,

        @NotBlank
        String shippingService,

        @NotNull
        @PositiveOrZero
        BigDecimal shippingCost,

        @NotNull
        @Positive
        Integer expectedDeliveryDays,

        @NotBlank
        String receivingCustomerName,

        @NotBlank
        String paymentProcessor
) {
}