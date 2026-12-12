package com.marketplace.payment.controller;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.domain.PaymentTransaction;
import com.marketplace.payment.dto.PaymentResponse;
import com.marketplace.payment.dto.ProcessPaymentRequest;
import com.marketplace.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(
            PaymentService paymentService
    ) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid
            @RequestBody
            ProcessPaymentRequest request
    ) {
        PaymentProcessor processor =
                parsePaymentProcessor(
                        request.paymentProcessor()
                );

        PaymentTransaction transaction =
                paymentService.processPayment(
                        request.orderId(),
                        request.buyerId(),
                        request.amount(),
                        processor
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(PaymentResponse.from(transaction));
    }

    private PaymentProcessor parsePaymentProcessor(
            String processor
    ) {
        try {
            return PaymentProcessor.valueOf(
                    processor.trim().toUpperCase()
            );
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported payment processor",
                    exception
            );
        }
    }
}