package com.marketplace.shipping.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record RequestShippingRatesRequest(
        @NotNull
        UUID listingId,

        @NotNull
        @Valid
        Address origin,

        @NotNull
        @Valid
        Address destination,

        @NotNull
        @Positive
        BigDecimal weightOz,

        @NotNull
        @Positive
        BigDecimal lengthIn,

        @NotNull
        @Positive
        BigDecimal widthIn,

        @NotNull
        @Positive
        BigDecimal heightIn
) {
    public record Address(
            @NotBlank
            String name,

            @NotBlank
            String city,

            @NotBlank
            String state,

            @NotBlank
            String zipCode
    ) {
    }
}