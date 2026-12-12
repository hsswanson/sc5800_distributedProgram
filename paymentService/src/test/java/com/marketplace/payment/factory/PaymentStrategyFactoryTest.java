package com.marketplace.payment.factory;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.strategy.PaymentStrategy;
import com.marketplace.payment.strategy.SimulatedPayPalPaymentStrategy;
import com.marketplace.payment.strategy.SimulatedStripePaymentStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentStrategyFactoryTest {

    private final PaymentStrategyFactory factory =
            new PaymentStrategyFactory();

    @Test
    void createsStripeStrategy() {
        PaymentStrategy strategy =
                factory.createStrategy(
                        PaymentProcessor.SIMULATED_STRIPE
                );

        assertInstanceOf(
                SimulatedStripePaymentStrategy.class,
                strategy
        );
    }

    @Test
    void createsPayPalStrategy() {
        PaymentStrategy strategy =
                factory.createStrategy(
                        PaymentProcessor.SIMULATED_PAYPAL
                );

        assertInstanceOf(
                SimulatedPayPalPaymentStrategy.class,
                strategy
        );
    }

    @Test
    void rejectsNullPaymentProcessor() {
        assertThrows(
                NullPointerException.class,
                () -> factory.createStrategy(null)
        );
    }
}