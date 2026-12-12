package com.marketplace.shipping.controller;

import com.marketplace.shipping.domain.ShippingRate;
import com.marketplace.shipping.service.ShippingRateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ShippingRateControllerTest {

    @Mock
    private ShippingRateService shippingRateService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        ShippingRateController controller =
                new ShippingRateController(
                        shippingRateService
                );

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .build();
    }

    @Test
    void returnsShippingRatesForValidRequest()
            throws Exception {

        UUID rateId = UUID.randomUUID();
        ShippingRate rate = mock(ShippingRate.class);

        when(rate.getId()).thenReturn(rateId);
        when(rate.getExternalRateId()).thenReturn("rate_123");
        when(rate.getCarrier()).thenReturn("USPS");
        when(rate.getServiceName()).thenReturn("Priority");
        when(rate.getPrice()).thenReturn(
                new BigDecimal("11.99")
        );
        when(rate.getEstimatedDeliveryDays()).thenReturn(3);

        when(shippingRateService.requestRates(any()))
                .thenReturn(List.of(rate));

        mockMvc.perform(
                        post("/api/shipping/rates")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validRequest())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value(rateId.toString()))
                .andExpect(jsonPath("$[0].externalRateId")
                        .value("rate_123"))
                .andExpect(jsonPath("$[0].carrier")
                        .value("USPS"))
                .andExpect(jsonPath("$[0].serviceName")
                        .value("Priority"))
                .andExpect(jsonPath("$[0].price")
                        .value(11.99))
                .andExpect(jsonPath("$[0].estimatedDeliveryDays")
                        .value(3));

        verify(shippingRateService)
                .requestRates(any());
    }

    @Test
    void rejectsRequestWithMissingWeight()
            throws Exception {

        String request = """
                {
                  "listingId": "8d6c3a7d-4e30-4c32-9f1e-0b8f3c2e7a11",
                  "origin": {
                    "name": "Seller",
                    "city": "Austin",
                    "state": "TX",
                    "zipCode": "78701"
                  },
                  "destination": {
                    "name": "Buyer",
                    "city": "Dallas",
                    "state": "TX",
                    "zipCode": "75201"
                  },
                  "lengthIn": 12,
                  "widthIn": 8,
                  "heightIn": 4
                }
                """;

        mockMvc.perform(
                        post("/api/shipping/rates")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(shippingRateService);
    }

    @Test
    void rejectsRequestWithBlankDestinationCity()
            throws Exception {

        String request = """
                {
                  "listingId": "8d6c3a7d-4e30-4c32-9f1e-0b8f3c2e7a11",
                  "origin": {
                    "name": "Seller",
                    "city": "Austin",
                    "state": "TX",
                    "zipCode": "78701"
                  },
                  "destination": {
                    "name": "Buyer",
                    "city": "",
                    "state": "TX",
                    "zipCode": "75201"
                  },
                  "weightOz": 24.5,
                  "lengthIn": 12,
                  "widthIn": 8,
                  "heightIn": 4
                }
                """;

        mockMvc.perform(
                        post("/api/shipping/rates")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(shippingRateService);
    }

    @Test
    void rejectsRequestWithNegativePackageDimension()
            throws Exception {

        String request = """
                {
                  "listingId": "8d6c3a7d-4e30-4c32-9f1e-0b8f3c2e7a11",
                  "origin": {
                    "name": "Seller",
                    "city": "Austin",
                    "state": "TX",
                    "zipCode": "78701"
                  },
                  "destination": {
                    "name": "Buyer",
                    "city": "Dallas",
                    "state": "TX",
                    "zipCode": "75201"
                  },
                  "weightOz": 24.5,
                  "lengthIn": -12,
                  "widthIn": 8,
                  "heightIn": 4
                }
                """;

        mockMvc.perform(
                        post("/api/shipping/rates")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(shippingRateService);
    }

    private String validRequest() {
        return """
                {
                  "listingId": "8d6c3a7d-4e30-4c32-9f1e-0b8f3c2e7a11",
                  "origin": {
                    "name": "Seller",
                    "city": "Austin",
                    "state": "TX",
                    "zipCode": "78701"
                  },
                  "destination": {
                    "name": "Buyer",
                    "city": "Dallas",
                    "state": "TX",
                    "zipCode": "75201"
                  },
                  "weightOz": 24.5,
                  "lengthIn": 12,
                  "widthIn": 8,
                  "heightIn": 4
                }
                """;
    }
}