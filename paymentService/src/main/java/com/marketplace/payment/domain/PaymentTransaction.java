package com.marketplace.payment.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "payment_transactions",
        schema = "payments"
)
public class PaymentTransaction {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID orderId;

    @Column(nullable = false)
    private UUID buyerId;

    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentProcessor paymentProcessor;

    @Column(
            nullable = false,
            unique = true
    )
    private String processorReference;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    protected PaymentTransaction() {
        // Required by JPA
    }

    public PaymentTransaction(
            UUID orderId,
            UUID buyerId,
            BigDecimal amount,
            PaymentProcessor paymentProcessor,
            String processorReference
    ) {
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.amount = amount;
        this.paymentProcessor = paymentProcessor;
        this.processorReference = processorReference;
        this.createdAt = OffsetDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentProcessor getPaymentProcessor() {
        return paymentProcessor;
    }

    public String getProcessorReference() {
        return processorReference;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}