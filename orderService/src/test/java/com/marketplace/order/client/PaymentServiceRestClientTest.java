package com.marketplace.order.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class PaymentServiceRestClientTest {

    private MockRestServiceServer mockServer;
    private PaymentServiceRestClient paymentServiceClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder restClientBuilder =
                RestClient.builder();

        mockServer =
                MockRestServiceServer
                        .bindTo(restClientBuilder)
                        .build();

        paymentServiceClient =
                new PaymentServiceRestClient(
                        restClientBuilder,
                        "http://payment-service"
                );
    }

    @Test
    void processesStripePayment() {
        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();

        mockServer
                .expect(requestTo(
                        "http://payment-service/api/payments"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(
                        """
                        {
                          "orderId": "%s",
                          "buyerId": "%s",
                          "amount": 52.50,
                          "paymentProcessor":
                            "SIMULATED_STRIPE"
                        }
                        """.formatted(
                                orderId,
                                buyerId
                        )
                ))
                .andRespond(withSuccess(
                        """
                        {
                          "processorReference":
                            "stripe_sim_123",
                          "paymentProcessor":
                            "SIMULATED_STRIPE",
                          "amount": 52.50
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        PaymentServiceClient.PaymentResult result =
                paymentServiceClient.processPayment(
                        orderId,
                        buyerId,
                        new BigDecimal("52.50"),
                        "SIMULATED_STRIPE"
                );

        assertEquals(
                "stripe_sim_123",
                result.processorReference()
        );
        assertEquals(
                "SIMULATED_STRIPE",
                result.paymentProcessor()
        );
        assertEquals(
                0,
                result.amount().compareTo(
                        new BigDecimal("52.50")
                )
        );

        mockServer.verify();
    }

    @Test
    void processesPayPalPayment() {
        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();

        mockServer
                .expect(requestTo(
                        "http://payment-service/api/payments"
                ))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(
                        """
                        {
                          "orderId": "%s",
                          "buyerId": "%s",
                          "amount": 35.50,
                          "paymentProcessor":
                            "SIMULATED_PAYPAL"
                        }
                        """.formatted(
                                orderId,
                                buyerId
                        )
                ))
                .andRespond(withSuccess(
                        """
                        {
                          "processorReference":
                            "paypal_sim_456",
                          "paymentProcessor":
                            "SIMULATED_PAYPAL",
                          "amount": 35.50
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        PaymentServiceClient.PaymentResult result =
                paymentServiceClient.processPayment(
                        orderId,
                        buyerId,
                        new BigDecimal("35.50"),
                        "SIMULATED_PAYPAL"
                );

        assertEquals(
                "paypal_sim_456",
                result.processorReference()
        );
        assertEquals(
                "SIMULATED_PAYPAL",
                result.paymentProcessor()
        );
        assertEquals(
                0,
                result.amount().compareTo(
                        new BigDecimal("35.50")
                )
        );

        mockServer.verify();
    }
}