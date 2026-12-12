package com.marketplace.user.domain;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    private final Validator validator =
            Validation
                    .buildDefaultValidatorFactory()
                    .getValidator();

    @Test
    void validUserHasNoValidationErrors() {
        User user = validUser();

        assertTrue(
                validator.validate(user).isEmpty()
        );
    }

    @Test
    void userStoresContactPreference() {
        User user = validUser();

        assertEquals(
                ContactMethod.EMAIL,
                user.getPreferredContactMethod()
        );
    }

    @Test
    void userStoresPaymentProcessorPreference() {
        User user = validUser();

        assertEquals(
                PaymentProcessor.SIMULATED_STRIPE,
                user.getPreferredPaymentProcessor()
        );
    }

    @Test
    void regularUserIsNotAnAdministrator() {
        User user = validUser();

        assertFalse(user.getAdmin());
    }

    @Test
    void blankNameIsRejected() {
        User user = new User(
                "",
                "buyer@example.com",
                "555-123-4567",
                ContactMethod.EMAIL,
                PaymentProcessor.SIMULATED_STRIPE,
                false
        );

        assertFalse(
                validator.validate(user).isEmpty()
        );
    }

    @Test
    void invalidEmailIsRejected() {
        User user = new User(
                "Hunter Swanson",
                "not-an-email",
                "555-123-4567",
                ContactMethod.EMAIL,
                PaymentProcessor.SIMULATED_STRIPE,
                false
        );

        assertFalse(
                validator.validate(user).isEmpty()
        );
    }

    @Test
    void missingContactMethodIsRejected() {
        User user = new User(
                "Hunter Swanson",
                "buyer@example.com",
                "555-123-4567",
                null,
                PaymentProcessor.SIMULATED_STRIPE,
                false
        );

        assertFalse(
                validator.validate(user).isEmpty()
        );
    }

    @Test
    void missingPaymentProcessorIsRejected() {
        User user = new User(
                "Hunter Swanson",
                "buyer@example.com",
                "555-123-4567",
                ContactMethod.EMAIL,
                null,
                false
        );

        assertFalse(
                validator.validate(user).isEmpty()
        );
    }

    private User validUser() {
        return new User(
                "Hunter Swanson",
                "buyer@example.com",
                "555-123-4567",
                ContactMethod.EMAIL,
                PaymentProcessor.SIMULATED_STRIPE,
                false
        );
    }
}