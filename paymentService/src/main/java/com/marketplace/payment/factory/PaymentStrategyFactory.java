package com.marketplace.payment.factory;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.strategy.PaymentStrategy;
import com.marketplace.payment.strategy.SimulatedPayPalPaymentStrategy;
import com.marketplace.payment.strategy.SimulatedStripePaymentStrategy;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PaymentStrategyFactory {

    public PaymentStrategy createStrategy(
            PaymentProcessor paymentProcessor
    ) {
        Objects.requireNonNull(
                paymentProcessor,
                "Payment processor is required"
        );

        return switch (paymentProcessor) {
            case SIMULATED_STRIPE ->
                    new SimulatedStripePaymentStrategy();

            case SIMULATED_PAYPAL ->
                    new SimulatedPayPalPaymentStrategy();
        };
    }
}