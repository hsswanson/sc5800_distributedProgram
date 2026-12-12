package com.marketplace.shipping.domain;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShippingRateTest {

    private final Validator validator =
            Validation
                    .buildDefaultValidatorFactory()
                    .getValidator();

    @Test
    void validShippingRateHasNoErrors() {
        ShippingRate rate = validRate();

        assertTrue(
                validator.validate(rate).isEmpty()
        );
    }

    @Test
    void negativePriceIsRejected() {
        ShippingRate rate =
                new ShippingRate(
                        UUID.randomUUID(),
                        "external-123",
                        "USPS",
                        "Ground Advantage",
                        new BigDecimal("-1.00"),
                        3
                );

        assertFalse(
                validator.validate(rate).isEmpty()
        );
    }

    @Test
    void negativeDeliveryDaysIsRejected() {
        ShippingRate rate =
                new ShippingRate(
                        UUID.randomUUID(),
                        "external-123",
                        "USPS",
                        "Ground Advantage",
                        new BigDecimal("8.75"),
                        -1
                );

        assertFalse(
                validator.validate(rate).isEmpty()
        );
    }

    @Test
    void blankCarrierIsRejected() {
        ShippingRate rate =
                new ShippingRate(
                        UUID.randomUUID(),
                        "external-123",
                        "",
                        "Ground Advantage",
                        new BigDecimal("8.75"),
                        3
                );

        assertFalse(
                validator.validate(rate).isEmpty()
        );
    }

    private ShippingRate validRate() {
        return new ShippingRate(
                UUID.randomUUID(),
                "external-123",
                "USPS",
                "Ground Advantage",
                new BigDecimal("8.75"),
                3
        );
    }
}