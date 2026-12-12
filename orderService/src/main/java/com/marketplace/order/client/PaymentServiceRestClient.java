package com.marketplace.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Component
public class PaymentServiceRestClient
        implements PaymentServiceClient {

    private final RestClient restClient;

    public PaymentServiceRestClient(
            RestClient.Builder restClientBuilder,
            @Value("${services.payment.base-url}")
            String paymentServiceBaseUrl
    ) {
        this.restClient =
                restClientBuilder
                        .baseUrl(paymentServiceBaseUrl)
                        .build();
    }

    @Override
    public PaymentResult processPayment(
            UUID orderId,
            UUID buyerId,
            BigDecimal amount,
            String paymentProcessor
    ) {
        PaymentRequest request =
                new PaymentRequest(
                        orderId,
                        buyerId,
                        amount,
                        paymentProcessor
                );

        PaymentResponse response =
                restClient
                        .post()
                        .uri("/api/payments")
                        .body(request)
                        .retrieve()
                        .body(PaymentResponse.class);

        PaymentResponse paymentResponse =
                Objects.requireNonNull(
                        response,
                        "Payment Service returned no response"
                );

        return new PaymentResult(
                paymentResponse.processorReference(),
                paymentResponse.paymentProcessor(),
                paymentResponse.amount()
        );
    }

    private record PaymentRequest(
            UUID orderId,
            UUID buyerId,
            BigDecimal amount,
            String paymentProcessor
    ) {
    }

    private record PaymentResponse(
            String processorReference,
            String paymentProcessor,
            BigDecimal amount
    ) {
    }
}