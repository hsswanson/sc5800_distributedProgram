package com.marketplace.shipping.domain;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShippingRateRequestTest {

    private final Validator validator =
            Validation
                    .buildDefaultValidatorFactory()
                    .getValidator();

    @Test
    void validShippingRateRequestHasNoErrors() {
        ShippingRateRequest request =
                validRequest();

        assertTrue(
                validator.validate(request).isEmpty()
        );
    }

    @Test
    void missingListingIdIsRejected() {
        ShippingRateRequest request =
                new ShippingRateRequest(
                        null,
                        "Hunter Swanson",
                        "Boston",
                        "MA",
                        "02115"
                );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }

    @Test
    void blankDestinationCityIsRejected() {
        ShippingRateRequest request =
                new ShippingRateRequest(
                        UUID.randomUUID(),
                        "Hunter Swanson",
                        "",
                        "MA",
                        "02115"
                );

        assertFalse(
                validator.validate(request).isEmpty()
        );
    }

    private ShippingRateRequest validRequest() {
        return new ShippingRateRequest(
                UUID.randomUUID(),
                "Hunter Swanson",
                "Boston",
                "MA",
                "02115"
        );
    }
}