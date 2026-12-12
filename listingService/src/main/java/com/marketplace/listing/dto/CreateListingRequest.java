package com.marketplace.listing.dto;

import com.marketplace.listing.domain.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateListingRequest(
        @NotNull UUID sellerId,

        @NotBlank String name,

        @NotBlank String description,

        @NotNull Category category,

        @NotBlank String city,

        @NotBlank String state,

        @NotBlank String zipCode,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal price,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal weightOz,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal lengthIn,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal widthIn,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal heightIn
) {
}