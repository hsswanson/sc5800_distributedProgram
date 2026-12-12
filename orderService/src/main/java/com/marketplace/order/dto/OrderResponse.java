package com.marketplace.order.dto;

import com.marketplace.order.domain.Order;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID listingId,
        UUID buyerId,
        UUID sellerId,
        String itemName,
        BigDecimal itemPrice,
        String shippingCarrier,
        String shippingService,
        BigDecimal shippingCost,
        Integer expectedDeliveryDays,
        BigDecimal totalAmount,
        String receivingCustomerName,
        OffsetDateTime createdAt
) {
    public static OrderResponse from(
            Order order
    ) {
        return new OrderResponse(
                order.getId(),
                order.getListingId(),
                order.getBuyerId(),
                order.getSellerId(),
                order.getItemName(),
                order.getItemPrice(),
                order.getShippingCarrier(),
                order.getShippingService(),
                order.getShippingCost(),
                order.getExpectedDeliveryDays(),
                order.getTotalAmount(),
                order.getReceivingCustomerName(),
                order.getCreatedAt()
        );
    }
}