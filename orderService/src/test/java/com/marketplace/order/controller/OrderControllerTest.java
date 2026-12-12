package com.marketplace.order.controller;

import com.marketplace.order.command.CreateOrderCommand;
import com.marketplace.order.command.CreateOrderCommandHandler;
import com.marketplace.order.domain.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private CreateOrderCommandHandler commandHandler;

    @Mock
    private Order order;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        OrderController controller =
                new OrderController(commandHandler);

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .build();
    }

    @Test
    void createsOrderForValidRequest()
            throws Exception {

        UUID orderId = UUID.randomUUID();
        UUID listingId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        when(order.getId()).thenReturn(orderId);
        when(order.getListingId()).thenReturn(listingId);
        when(order.getBuyerId()).thenReturn(buyerId);
        when(order.getSellerId()).thenReturn(sellerId);
        when(order.getItemName()).thenReturn("Vintage Lamp");
        when(order.getItemPrice())
                .thenReturn(new BigDecimal("40.00"));
        when(order.getShippingCarrier()).thenReturn("USPS");
        when(order.getShippingService()).thenReturn("Priority");
        when(order.getShippingCost())
                .thenReturn(new BigDecimal("12.50"));
        when(order.getExpectedDeliveryDays()).thenReturn(3);
        when(order.getTotalAmount())
                .thenReturn(new BigDecimal("52.50"));
        when(order.getReceivingCustomerName())
                .thenReturn("Buyer Name");
        when(order.getCreatedAt())
                .thenReturn(OffsetDateTime.parse(
                        "2026-01-01T12:00:00Z"
                ));

        when(commandHandler.execute(any(
                CreateOrderCommand.class
        ))).thenReturn(order);

        mockMvc.perform(
                        post("/api/orders")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(validRequest())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id")
                        .value(orderId.toString()))
                .andExpect(jsonPath("$.itemName")
                        .value("Vintage Lamp"))
                .andExpect(jsonPath("$.itemPrice")
                        .value(40.00))
                .andExpect(jsonPath("$.shippingService")
                        .value("Priority"))
                .andExpect(jsonPath("$.totalAmount")
                        .value(52.50));

        verify(commandHandler)
                .execute(any(CreateOrderCommand.class));
    }

    @Test
    void rejectsInvalidRequest()
            throws Exception {

        String request = """
                {
                  "listingId": null,
                  "buyerId": null,
                  "shippingCarrier": "",
                  "shippingService": "",
                  "shippingCost": -1.00,
                  "expectedDeliveryDays": 0,
                  "receivingCustomerName": "",
                  "paymentProcessor": ""
                }
                """;

        mockMvc.perform(
                        post("/api/orders")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(request)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(commandHandler);
    }

    private String validRequest() {
        return """
                {
                  "listingId":
                    "8d6c3a7d-4e30-4c32-9f1e-0b8f3c2e7a11",
                  "buyerId":
                    "6b3b7b7a-2c2a-4b54-9c5d-7f3d7c1a2e11",
                  "shippingCarrier": "USPS",
                  "shippingService": "Priority",
                  "shippingCost": 12.50,
                  "expectedDeliveryDays": 3,
                  "receivingCustomerName": "Buyer Name",
                  "paymentProcessor": "SIMULATED_STRIPE"
                }
                """;
    }
}