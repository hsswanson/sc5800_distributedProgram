package com.marketplace.payment.service;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.domain.PaymentResult;
import com.marketplace.payment.domain.PaymentTransaction;
import com.marketplace.payment.factory.PaymentStrategyFactory;
import com.marketplace.payment.repository.PaymentTransactionRepository;
import com.marketplace.payment.strategy.PaymentStrategy;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentStrategyFactory paymentStrategyFactory;
    private final PaymentTransactionRepository
            paymentTransactionRepository;

    public PaymentService(
            PaymentStrategyFactory paymentStrategyFactory,
            PaymentTransactionRepository paymentTransactionRepository
    ) {
        this.paymentStrategyFactory =
                paymentStrategyFactory;
        this.paymentTransactionRepository =
                paymentTransactionRepository;
    }

    @Transactional
    public PaymentTransaction processPayment(
            UUID orderId,
            UUID buyerId,
            BigDecimal amount,
            PaymentProcessor paymentProcessor
    ) {
        PaymentStrategy strategy =
                paymentStrategyFactory.createStrategy(
                        paymentProcessor
                );

        PaymentResult result =
                strategy.processPayment(
                        orderId,
                        buyerId,
                        amount
                );

        PaymentTransaction transaction =
                new PaymentTransaction(
                        orderId,
                        buyerId,
                        result.amount(),
                        result.paymentProcessor(),
                        result.processorReference()
                );

        return paymentTransactionRepository.save(
                transaction
        );
    }
}