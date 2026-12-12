package com.marketplace.shipping.service;

import com.marketplace.shipping.domain.ShippingRate;
import com.marketplace.shipping.domain.ShippingRateRequest;
import com.marketplace.shipping.repository.ShippingRateRepository;
import com.marketplace.shipping.repository.ShippingRateRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShippingRateServiceTest {

    @Mock
    private ShippingRateProvider shippingRateProvider;

    @Mock
    private ShippingRateRequestRepository requestRepository;

    @Mock
    private ShippingRateRepository rateRepository;

    @Mock
    private ShippingRateRequest savedRequest;

    @InjectMocks
    private ShippingRateService shippingRateService;

    private UUID requestId;

    @BeforeEach
    void setUp() {


        when(requestRepository.save(any(ShippingRateRequest.class)))
                .thenReturn(savedRequest);
    }

    @Test
    void requestsAndSavesShippingRates() {
        when(savedRequest.getId())
                .thenReturn(UUID.randomUUID());
        ShippingRateProvider.ShippingRateQuote quote =
                new ShippingRateProvider.ShippingRateQuote(
                        "rate_123",
                        "USPS",
                        "Priority",
                        new BigDecimal("11.99"),
                        3
                );

        when(shippingRateProvider.getRates(any()))
                .thenReturn(List.of(quote));

        when(rateRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<ShippingRate> result =
                shippingRateService.requestRates(createQuery());

        assertEquals(1, result.size());

        verify(requestRepository)
                .save(any(ShippingRateRequest.class));

        verify(shippingRateProvider)
                .getRates(any());

        verify(rateRepository)
                .saveAll(anyList());
    }

    @Test
    void savesEveryReturnedRate() {
        when(savedRequest.getId())
                .thenReturn(UUID.randomUUID());
        ShippingRateProvider.ShippingRateQuote firstQuote =
                new ShippingRateProvider.ShippingRateQuote(
                        "rate_1",
                        "USPS",
                        "Ground",
                        new BigDecimal("7.50"),
                        5
                );

        ShippingRateProvider.ShippingRateQuote secondQuote =
                new ShippingRateProvider.ShippingRateQuote(
                        "rate_2",
                        "UPS",
                        "Ground",
                        new BigDecimal("8.25"),
                        4
                );

        when(shippingRateProvider.getRates(any()))
                .thenReturn(List.of(firstQuote, secondQuote));

        when(rateRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<ShippingRate> result =
                shippingRateService.requestRates(createQuery());

        assertEquals(2, result.size());

        ArgumentCaptor<List<ShippingRate>> captor =
                ArgumentCaptor.forClass(List.class);

        verify(rateRepository).saveAll(captor.capture());

        assertEquals(2, captor.getValue().size());
    }

    @Test
    void doesNotSaveRatesWhenProviderFails() {
        when(shippingRateProvider.getRates(any()))
                .thenThrow(new IllegalStateException(
                        "Shipping provider unavailable"
                ));

        assertThrows(
                IllegalStateException.class,
                () -> shippingRateService.requestRates(
                        createQuery()
                )
        );

        verify(requestRepository)
                .save(any(ShippingRateRequest.class));

        verify(rateRepository, never())
                .saveAll(anyList());
    }

    private ShippingRateProvider.ShippingRateQuery createQuery() {
        return new ShippingRateProvider.ShippingRateQuery(
                UUID.randomUUID(),
                new ShippingRateProvider.Address(
                        "Seller",
                        "Austin",
                        "TX",
                        "78701"
                ),
                new ShippingRateProvider.Address(
                        "Buyer",
                        "Dallas",
                        "TX",
                        "75201"
                ),
                new BigDecimal("24.50"),
                new BigDecimal("12.00"),
                new BigDecimal("8.00"),
                new BigDecimal("4.00")
        );
    }
}