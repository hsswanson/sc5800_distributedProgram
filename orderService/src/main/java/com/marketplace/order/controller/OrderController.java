package com.marketplace.order.controller;

import com.marketplace.order.command.CreateOrderCommand;
import com.marketplace.order.command.CreateOrderCommandHandler;
import com.marketplace.order.domain.Order;
import com.marketplace.order.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderCommandHandler commandHandler;

    public OrderController(
            CreateOrderCommandHandler commandHandler
    ) {
        this.commandHandler = commandHandler;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid
            @RequestBody
            CreateOrderCommand command
    ) {
        Order order =
                commandHandler.execute(command);

        return ResponseEntity
                .status(201)
                .body(OrderResponse.from(order));
    }
}