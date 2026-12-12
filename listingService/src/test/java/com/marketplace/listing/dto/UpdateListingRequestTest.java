package com.marketplace.listing.dto;

import com.marketplace.listing.domain.Category;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateListingRequestTest {

    private final Validator validator =
            Validation
                    .buildDefaultValidatorFactory()
                    .getValidator();

    @Test
    void validRequestHasNoValidationErrors() {
        UpdateListingRequest request =
                validRequest();

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }

    @Test
    void blankNameIsRejected() {
        UpdateListingRequest request =
                new UpdateListingRequest(
                        "",
                        "Solid oak dining table",
                        Category.FURNITURE,
                        "Boston",
                        "MA",
                        "02115",
                        new BigDecimal("45.00"),
                        new BigDecimal("32.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("8.00"),
                        new BigDecimal("4.00")
                );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }

    @Test
    void nullCategoryIsRejected() {
        UpdateListingRequest request =
                new UpdateListingRequest(
                        "Wooden Table",
                        "Solid oak dining table",
                        null,
                        "Boston",
                        "MA",
                        "02115",
                        new BigDecimal("45.00"),
                        new BigDecimal("32.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("8.00"),
                        new BigDecimal("4.00")
                );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }

    @Test
    void zeroWeightIsRejected() {
        UpdateListingRequest request =
                new UpdateListingRequest(
                        "Wooden Table",
                        "Solid oak dining table",
                        Category.FURNITURE,
                        "Boston",
                        "MA",
                        "02115",
                        new BigDecimal("45.00"),
                        BigDecimal.ZERO,
                        new BigDecimal("10.00"),
                        new BigDecimal("8.00"),
                        new BigDecimal("4.00")
                );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }

    @Test
    void negativeDimensionIsRejected() {
        UpdateListingRequest request =
                new UpdateListingRequest(
                        "Wooden Table",
                        "Solid oak dining table",
                        Category.FURNITURE,
                        "Boston",
                        "MA",
                        "02115",
                        new BigDecimal("45.00"),
                        new BigDecimal("32.00"),
                        new BigDecimal("-10.00"),
                        new BigDecimal("8.00"),
                        new BigDecimal("4.00")
                );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }

    private UpdateListingRequest validRequest() {
        return new UpdateListingRequest(
                "Wooden Table",
                "Solid oak dining table",
                Category.FURNITURE,
                "Boston",
                "MA",
                "02115",
                new BigDecimal("45.00"),
                new BigDecimal("32.00"),
                new BigDecimal("10.00"),
                new BigDecimal("8.00"),
                new BigDecimal("4.00")
        );
    }
}