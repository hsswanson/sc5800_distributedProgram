package com.marketplace.order.facade;

import com.marketplace.order.client.ListingServiceClient;
import com.marketplace.order.client.PaymentServiceClient;
import com.marketplace.order.command.CreateOrderCommand;
import com.marketplace.order.domain.Order;
import com.marketplace.order.messaging.OrderEventPublisher;
import com.marketplace.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CheckoutFacade {

    private final ListingServiceClient listingServiceClient;
    private final PaymentServiceClient paymentServiceClient;
    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public CheckoutFacade(
            ListingServiceClient listingServiceClient,
            PaymentServiceClient paymentServiceClient,
            OrderRepository orderRepository,
            OrderEventPublisher orderEventPublisher
    ) {
        this.listingServiceClient = listingServiceClient;
        this.paymentServiceClient = paymentServiceClient;
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public Order checkout(
            CreateOrderCommand command
    ) {
        ListingServiceClient.ListingSnapshot listing =
                listingServiceClient.getAvailableListing(
                        command.listingId()
                );

        BigDecimal totalAmount =
                listing.price().add(
                        command.shippingCost()
                );

        Order order =
                new Order(
                        listing.id(),
                        command.buyerId(),
                        listing.sellerId(),
                        listing.name(),
                        listing.price(),
                        command.shippingCarrier(),
                        command.shippingService(),
                        command.shippingCost(),
                        command.expectedDeliveryDays(),
                        totalAmount,
                        command.receivingCustomerName()
                );

        Order savedOrder =
                orderRepository.save(order);

        paymentServiceClient.processPayment(
                savedOrder.getId(),
                command.buyerId(),
                totalAmount,
                command.paymentProcessor()
        );

        listingServiceClient.markListingSold(
                listing.id(),
                command.buyerId()
        );

        orderEventPublisher.publishOrderCreated(
                createOrderEvent(savedOrder)
        );

        return savedOrder;
    }

    private OrderEventPublisher.OrderCreatedEvent createOrderEvent(
            Order order
    ) {
        return new OrderEventPublisher.OrderCreatedEvent(
                order.getId(),
                order.getListingId(),
                order.getBuyerId(),
                order.getSellerId(),
                order.getItemName(),
                order.getTotalAmount(),
                order.getShippingCarrier(),
                order.getShippingService(),
                order.getExpectedDeliveryDays(),
                order.getReceivingCustomerName(),
                order.getCreatedAt()
        );
    }
}