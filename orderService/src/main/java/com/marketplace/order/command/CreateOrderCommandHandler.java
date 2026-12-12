package com.marketplace.order.command;

import com.marketplace.order.domain.Order;
import com.marketplace.order.facade.CheckoutFacade;
import org.springframework.stereotype.Component;

@Component
public class CreateOrderCommandHandler {

    private final CheckoutFacade checkoutFacade;

    public CreateOrderCommandHandler(
            CheckoutFacade checkoutFacade
    ) {
        this.checkoutFacade = checkoutFacade;
    }

    public Order execute(
            CreateOrderCommand command
    ) {
        return checkoutFacade.checkout(command);
    }
}