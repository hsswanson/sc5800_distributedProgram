package com.marketplace.order.repository;

import com.marketplace.order.OrderApplication;
import com.marketplace.order.domain.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@ContextConfiguration(classes = OrderApplication.class)
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void savesAndFindsOrder() {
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

        Order saved =
                orderRepository.save(order);

        assertNotNull(saved.getId());

        Order found =
                orderRepository
                        .findById(saved.getId())
                        .orElseThrow();

        assertEquals(listingId, found.getListingId());
        assertEquals(buyerId, found.getBuyerId());
        assertEquals(sellerId, found.getSellerId());
        assertEquals("Vintage Lamp", found.getItemName());
        assertEquals(
                new BigDecimal("40.00"),
                found.getItemPrice()
        );
        assertEquals("USPS", found.getShippingCarrier());
        assertEquals("Priority", found.getShippingService());
        assertEquals(
                new BigDecimal("12.50"),
                found.getShippingCost()
        );
        assertEquals(
                3,
                found.getExpectedDeliveryDays()
        );
        assertEquals(
                new BigDecimal("52.50"),
                found.getTotalAmount()
        );
        assertEquals(
                "Buyer Name",
                found.getReceivingCustomerName()
        );
    }
}