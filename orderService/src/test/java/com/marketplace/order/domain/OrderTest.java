package com.marketplace.order.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OrderTest {

    @Test
    void createsOrderWithExpectedValues() {
        UUID listingId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        Order order =
                new Order(
                        listingId,
                        buyerId,
                        sellerId,
                        "Vintage Lamp",
                        new BigDecimal("40.00"),
                        "USPS",
                        "Priority",
                        new BigDecimal("12.50"),
                        3,
                        new BigDecimal("52.50"),
                        "Buyer Name"
                );

        assertEquals(listingId, order.getListingId());
        assertEquals(buyerId, order.getBuyerId());
        assertEquals(sellerId, order.getSellerId());
        assertEquals("Vintage Lamp", order.getItemName());
        assertEquals(
                new BigDecimal("40.00"),
                order.getItemPrice()
        );
        assertEquals("USPS", order.getShippingCarrier());
        assertEquals("Priority", order.getShippingService());
        assertEquals(
                new BigDecimal("12.50"),
                order.getShippingCost()
        );
        assertEquals(
                3,
                order.getExpectedDeliveryDays()
        );
        assertEquals(
                new BigDecimal("52.50"),
                order.getTotalAmount()
        );
        assertEquals(
                "Buyer Name",
                order.getReceivingCustomerName()
        );
    }

    @Test
    void initializesCreatedAtWhenConstructed() {
        OffsetDateTime before =
                OffsetDateTime.now();

        Order order =
                new Order(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "Books",
                        new BigDecimal("15.00"),
                        "UPS",
                        "Ground",
                        new BigDecimal("8.00"),
                        5,
                        new BigDecimal("23.00"),
                        "Buyer Name"
                );

        OffsetDateTime after =
                OffsetDateTime.now();

        assertNotNull(order.getCreatedAt());
        assertEquals(
                true,
                !order.getCreatedAt().isBefore(before)
                        && !order.getCreatedAt().isAfter(after)
        );
    }
}