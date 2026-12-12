package com.marketplace.payment.controller;

import com.marketplace.payment.domain.PaymentProcessor;
import com.marketplace.payment.domain.PaymentTransaction;
import com.marketplace.payment.service.PaymentService;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @Mock
    private PaymentTransaction transaction;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        PaymentController controller =
                new PaymentController(paymentService);

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .build();
    }

    @Test
    void processesStripePayment()
            throws Exception {

        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("52.50");

        when(paymentService.processPayment(
                eq(orderId),
                eq(buyerId),
                eq(amount),
                eq(PaymentProcessor.SIMULATED_STRIPE)
        )).thenReturn(transaction);

        when(transaction.getProcessorReference())
                .thenReturn("stripe_sim_123");
        when(transaction.getPaymentProcessor())
                .thenReturn(PaymentProcessor.SIMULATED_STRIPE);
        when(transaction.getAmount())
                .thenReturn(amount);

        mockMvc.perform(
                        post("/api/payments")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(requestJson(
                                        orderId,
                                        buyerId,
                                        "52.50",
                                        "SIMULATED_STRIPE"
                                ))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processorReference")
                        .value("stripe_sim_123"))
                .andExpect(jsonPath("$.paymentProcessor")
                        .value("SIMULATED_STRIPE"))
                .andExpect(jsonPath("$.amount")
                        .value(52.50));

        verify(paymentService).processPayment(
                orderId,
                buyerId,
                amount,
                PaymentProcessor.SIMULATED_STRIPE
        );
    }

    @Test
    void processesPayPalPayment()
            throws Exception {

        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("35.50");

        when(paymentService.processPayment(
                eq(orderId),
                eq(buyerId),
                eq(amount),
                eq(PaymentProcessor.SIMULATED_PAYPAL)
        )).thenReturn(transaction);

        when(transaction.getProcessorReference())
                .thenReturn("paypal_sim_456");
        when(transaction.getPaymentProcessor())
                .thenReturn(PaymentProcessor.SIMULATED_PAYPAL);
        when(transaction.getAmount())
                .thenReturn(amount);

        mockMvc.perform(
                        post("/api/payments")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(requestJson(
                                        orderId,
                                        buyerId,
                                        "35.50",
                                        "SIMULATED_PAYPAL"
                                ))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processorReference")
                        .value("paypal_sim_456"))
                .andExpect(jsonPath("$.paymentProcessor")
                        .value("SIMULATED_PAYPAL"))
                .andExpect(jsonPath("$.amount")
                        .value(35.50));
    }

    @Test
    void rejectsUnsupportedPaymentProcessor()
            throws Exception {

        UUID orderId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();

        mockMvc.perform(
                        post("/api/payments")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(requestJson(
                                        orderId,
                                        buyerId,
                                        "52.50",
                                        "UNSUPPORTED_PROCESSOR"
                                ))
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(paymentService);
    }

    @Test
    void rejectsInvalidPaymentRequest()
            throws Exception {

        String request = """
                {
                  "orderId": null,
                  "buyerId": null,
                  "amount": -10.00,
                  "paymentProcessor": ""
                }
                """;

        mockMvc.perform(
                        post("/api/payments")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(request)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(paymentService);
    }

    private String requestJson(
            UUID orderId,
            UUID buyerId,
            String amount,
            String paymentProcessor
    ) {
        return """
                {
                  "orderId": "%s",
                  "buyerId": "%s",
                  "amount": %s,
                  "paymentProcessor": "%s"
                }
                """.formatted(
                orderId,
                buyerId,
                amount,
                paymentProcessor
        );
    }
}