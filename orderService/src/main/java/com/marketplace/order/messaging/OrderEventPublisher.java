package com.marketplace.order.messaging;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface OrderEventPublisher {

    void publishOrderCreated(
            OrderCreatedEvent event
    );

    record OrderCreatedEvent(
            UUID orderId,
            UUID listingId,
            UUID buyerId,
            UUID sellerId,
            String itemName,
            BigDecimal totalAmount,
            String shippingCarrier,
            String shippingService,
            Integer expectedDeliveryDays,
            String receivingCustomerName,
            OffsetDateTime createdAt
    ) {
    }
}