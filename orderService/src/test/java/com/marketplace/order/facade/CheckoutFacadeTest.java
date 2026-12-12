package com.marketplace.order.facade;

import com.marketplace.order.client.ListingServiceClient;
import com.marketplace.order.client.PaymentServiceClient;
import com.marketplace.order.command.CreateOrderCommand;
import com.marketplace.order.domain.Order;
import com.marketplace.order.messaging.OrderEventPublisher;
import com.marketplace.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutFacadeTest {

    @Mock
    private ListingServiceClient listingServiceClient;

    @Mock
    private PaymentServiceClient paymentServiceClient;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    @Mock
    private Order savedOrder;

    private CheckoutFacade checkoutFacade;

    @BeforeEach
    void setUp() {
        checkoutFacade = new CheckoutFacade(
                listingServiceClient,
                paymentServiceClient,
                orderRepository,
                orderEventPublisher
        );
    }

    @Test
    void completesCheckoutInExpectedOrder() {
        UUID listingId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        ListingServiceClient.ListingSnapshot listing =
                new ListingServiceClient.ListingSnapshot(
                        listingId,
                        sellerId,
                        "Vintage Lamp",
                        new BigDecimal("40.00")
                );

        CreateOrderCommand command =
                new CreateOrderCommand(
                        listingId,
                        buyerId,
                        "USPS",
                        "Priority",
                        new BigDecimal("12.50"),
                        3,
                        "Buyer Name",
                        "SIMULATED_STRIPE"
                );

        when(listingServiceClient.getAvailableListing(listingId))
                .thenReturn(listing);

        when(orderRepository.save(any(Order.class)))
                .thenReturn(savedOrder);

        when(savedOrder.getId()).thenReturn(orderId);
        when(savedOrder.getListingId()).thenReturn(listingId);
        when(savedOrder.getBuyerId()).thenReturn(buyerId);
        when(savedOrder.getSellerId()).thenReturn(sellerId);
        when(savedOrder.getItemName()).thenReturn("Vintage Lamp");
        when(savedOrder.getTotalAmount())
                .thenReturn(new BigDecimal("52.50"));
        when(savedOrder.getShippingCarrier())
                .thenReturn("USPS");
        when(savedOrder.getShippingService())
                .thenReturn("Priority");
        when(savedOrder.getExpectedDeliveryDays())
                .thenReturn(3);
        when(savedOrder.getReceivingCustomerName())
                .thenReturn("Buyer Name");
        when(savedOrder.getCreatedAt())
                .thenReturn(OffsetDateTime.now());

        when(paymentServiceClient.processPayment(
                orderId,
                buyerId,
                new BigDecimal("52.50"),
                "SIMULATED_STRIPE"
        )).thenReturn(
                new PaymentServiceClient.PaymentResult(
                        "stripe_sim_123",
                        "SIMULATED_STRIPE",
                        new BigDecimal("52.50")
                )
        );

        Order result =
                checkoutFacade.checkout(command);

        assertEquals(savedOrder, result);

        InOrder order = inOrder(
                listingServiceClient,
                orderRepository,
                paymentServiceClient,
                orderEventPublisher
        );

        order.verify(listingServiceClient)
                .getAvailableListing(listingId);

        order.verify(orderRepository)
                .save(any(Order.class));

        order.verify(paymentServiceClient)
                .processPayment(
                        orderId,
                        buyerId,
                        new BigDecimal("52.50"),
                        "SIMULATED_STRIPE"
                );

        order.verify(listingServiceClient)
                .markListingSold(listingId, buyerId);

        order.verify(orderEventPublisher)
                .publishOrderCreated(any());

        verifyNoMoreInteractions(
                listingServiceClient,
                paymentServiceClient,
                orderRepository,
                orderEventPublisher
        );
    }

    @Test
    void doesNotMarkListingSoldWhenPaymentFails() {
        UUID listingId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        ListingServiceClient.ListingSnapshot listing =
                new ListingServiceClient.ListingSnapshot(
                        listingId,
                        sellerId,
                        "Desk",
                        new BigDecimal("100.00")
                );

        CreateOrderCommand command =
                new CreateOrderCommand(
                        listingId,
                        buyerId,
                        "UPS",
                        "Ground",
                        new BigDecimal("20.00"),
                        5,
                        "Buyer Name",
                        "SIMULATED_PAYPAL"
                );

        when(listingServiceClient.getAvailableListing(listingId))
                .thenReturn(listing);

        when(orderRepository.save(any(Order.class)))
                .thenReturn(savedOrder);

        when(paymentServiceClient.processPayment(
                any(),
                eq(buyerId),
                eq(new BigDecimal("120.00")),
                eq("SIMULATED_PAYPAL")
        )).thenThrow(
                new IllegalStateException(
                        "Simulated payment failed"
                )
        );

        assertThrows(
                IllegalStateException.class,
                () -> checkoutFacade.checkout(command)
        );

        verify(listingServiceClient)
                .getAvailableListing(listingId);

        verify(orderRepository)
                .save(any(Order.class));

        verify(listingServiceClient, never())
                .markListingSold(any(), any());

        verify(orderEventPublisher, never())
                .publishOrderCreated(any());
    }
}