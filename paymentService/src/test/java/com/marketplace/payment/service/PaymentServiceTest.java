package com.marketplace.payment.service;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.domain.PaymentResult;
import com.marketplace.payment.domain.PaymentTransaction;
import com.marketplace.payment.factory.PaymentStrategyFactory;
import com.marketplace.payment.repository.PaymentTransactionRepository;
import com.marketplace.payment.strategy.PaymentStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentStrategyFactory paymentStrategyFactory;

    @Mock
    private PaymentTransactionRepository
            paymentTransactionRepository;

    @Mock
    private PaymentStrategy paymentStrategy;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(
                paymentStrategyFactory,
                paymentTransactionRepository
        );
    }

    @Test
    void processesAndSavesPaymentTransaction() {
        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("24.99");

        PaymentProcessor processor =
                PaymentProcessor.SIMULATED_STRIPE;

        PaymentResult result =
                new PaymentResult(
                        processor,
                        "stripe_sim_123",
                        amount
                );

        when(paymentStrategyFactory.createStrategy(processor))
                .thenReturn(paymentStrategy);

        when(paymentStrategy.processPayment(
                orderId,
                buyerId,
                amount
        )).thenReturn(result);

        when(paymentTransactionRepository.save(any(
                PaymentTransaction.class
        ))).thenAnswer(invocation ->
                invocation.getArgument(0)
        );

        PaymentTransaction transaction =
                paymentService.processPayment(
                        orderId,
                        buyerId,
                        amount,
                        processor
                );

        assertEquals(orderId, transaction.getOrderId());
        assertEquals(buyerId, transaction.getBuyerId());
        assertEquals(amount, transaction.getAmount());
        assertEquals(
                processor,
                transaction.getPaymentProcessor()
        );
        assertEquals(
                "stripe_sim_123",
                transaction.getProcessorReference()
        );

        verify(paymentStrategyFactory)
                .createStrategy(processor);

        verify(paymentStrategy)
                .processPayment(
                        orderId,
                        buyerId,
                        amount
                );

        verify(paymentTransactionRepository)
                .save(any(PaymentTransaction.class));
    }

    @Test
    void doesNotSaveTransactionWhenPaymentFails() {
        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("50.00");

        PaymentProcessor processor =
                PaymentProcessor.SIMULATED_PAYPAL;

        when(paymentStrategyFactory.createStrategy(processor))
                .thenReturn(paymentStrategy);

        when(paymentStrategy.processPayment(
                orderId,
                buyerId,
                amount
        )).thenThrow(new IllegalStateException(
                "Simulated payment failed"
        ));

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class,
                () -> paymentService.processPayment(
                        orderId,
                        buyerId,
                        amount,
                        processor
                )
        );

        verify(paymentTransactionRepository, never())
                .save(any(PaymentTransaction.class));
    }
}