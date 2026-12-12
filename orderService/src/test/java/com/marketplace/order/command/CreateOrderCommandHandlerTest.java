package com.marketplace.order.command;

import com.marketplace.order.domain.Order;
import com.marketplace.order.facade.CheckoutFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderCommandHandlerTest {

    @Mock
    private CheckoutFacade checkoutFacade;

    @Mock
    private Order order;

    private CreateOrderCommandHandler commandHandler;

    @BeforeEach
    void setUp() {
        commandHandler =
                new CreateOrderCommandHandler(
                        checkoutFacade
                );
    }

    @Test
    void executesCommandThroughCheckoutFacade() {
        CreateOrderCommand command =
                new CreateOrderCommand(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "USPS",
                        "Priority",
                        new BigDecimal("12.50"),
                        3,
                        "Buyer Name",
                        "SIMULATED_STRIPE"
                );

        when(checkoutFacade.checkout(command))
                .thenReturn(order);

        Order result =
                commandHandler.execute(command);

        assertEquals(order, result);

        verify(checkoutFacade)
                .checkout(command);
    }
}