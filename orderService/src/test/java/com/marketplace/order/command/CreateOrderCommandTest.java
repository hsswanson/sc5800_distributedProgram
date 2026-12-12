package com.marketplace.order.command;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateOrderCommandTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();
    }

    @Test
    void validCommandHasNoValidationErrors() {
        CreateOrderCommand command =
                validCommand();

        Set<?> violations =
                validator.validate(command);

        assertTrue(violations.isEmpty());
    }

    @Test
    void missingListingIdIsInvalid() {
        CreateOrderCommand command =
                new CreateOrderCommand(
                        null,
                        UUID.randomUUID(),
                        "USPS",
                        "Priority",
                        new BigDecimal("12.50"),
                        3,
                        "Buyer Name",
                        "SIMULATED_STRIPE"
                );

        assertEquals(
                1,
                validator.validate(command).size()
        );
    }

    @Test
    void blankPaymentProcessorIsInvalid() {
        CreateOrderCommand command =
                new CreateOrderCommand(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "USPS",
                        "Priority",
                        new BigDecimal("12.50"),
                        3,
                        "Buyer Name",
                        ""
                );

        assertEquals(
                1,
                validator.validate(command).size()
        );
    }

    @Test
    void negativeShippingCostIsInvalid() {
        CreateOrderCommand command =
                new CreateOrderCommand(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "USPS",
                        "Priority",
                        new BigDecimal("-1.00"),
                        3,
                        "Buyer Name",
                        "SIMULATED_STRIPE"
                );

        assertEquals(
                1,
                validator.validate(command).size()
        );
    }

    @Test
    void zeroShippingCostIsValid() {
        CreateOrderCommand command =
                new CreateOrderCommand(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "USPS",
                        "Ground",
                        BigDecimal.ZERO,
                        5,
                        "Buyer Name",
                        "SIMULATED_PAYPAL"
                );

        assertTrue(
                validator.validate(command).isEmpty()
        );
    }

    @Test
    void zeroDeliveryDaysIsInvalid() {
        CreateOrderCommand command =
                new CreateOrderCommand(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "USPS",
                        "Priority",
                        new BigDecimal("12.50"),
                        0,
                        "Buyer Name",
                        "SIMULATED_STRIPE"
                );

        assertEquals(
                1,
                validator.validate(command).size()
        );
    }

    private CreateOrderCommand validCommand() {
        return new CreateOrderCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "USPS",
                "Priority",
                new BigDecimal("12.50"),
                3,
                "Buyer Name",
                "SIMULATED_STRIPE"
        );
    }
}