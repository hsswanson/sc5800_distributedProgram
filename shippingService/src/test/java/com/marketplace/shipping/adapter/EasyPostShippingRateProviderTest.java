package com.marketplace.shipping.adapter;

import com.easypost.model.Rate;
import com.easypost.model.Shipment;
import com.easypost.service.ShipmentService;
import com.marketplace.shipping.service.ShippingRateProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

class EasyPostShippingRateProviderTest {

    private ShipmentService shipmentService;
    private EasyPostShippingRateProvider provider;

    @BeforeEach
    void setUp() {
        shipmentService = mock(ShipmentService.class);
        provider = new EasyPostShippingRateProvider(
                shipmentService
        );
    }

    @Test
    void convertsEasyPostRateToShippingRateQuote()
            throws Exception {

        Shipment shipment = mock(Shipment.class);
        Rate rate = mock(Rate.class);

        when(rate.getId()).thenReturn("rate_123");
        when(rate.getCarrier()).thenReturn("USPS");
        when(rate.getService()).thenReturn("Priority");
        when(rate.getRate()).thenReturn(Float.valueOf("11.99"));
        when(rate.getEstDeliveryDays()).thenReturn(3);

        when(shipment.getRates()).thenReturn(List.of(rate));
        when(shipmentService.create(anyMap()))
                .thenReturn(shipment);

        List<ShippingRateProvider.ShippingRateQuote> quotes =
                provider.getRates(createQuery());

        assertEquals(1, quotes.size());

        ShippingRateProvider.ShippingRateQuote quote =
                quotes.getFirst();

        assertEquals("rate_123", quote.externalRateId());
        assertEquals("USPS", quote.carrier());
        assertEquals("Priority", quote.serviceName());
        assertEquals(
                new BigDecimal("11.99"),
                quote.price()
        );
        assertEquals(3, quote.estimatedDeliveryDays());

        verify(shipmentService).create(anyMap());
    }

    @Test
    void returnsMultipleShippingRates()
            throws Exception {

        Shipment shipment = mock(Shipment.class);

        Rate firstRate = mock(Rate.class);
        when(firstRate.getId()).thenReturn("rate_1");
        when(firstRate.getCarrier()).thenReturn("USPS");
        when(firstRate.getService()).thenReturn("Ground");
        when(firstRate.getRate()).thenReturn(Float.valueOf("7.50"));
        when(firstRate.getEstDeliveryDays()).thenReturn(5);

        Rate secondRate = mock(Rate.class);
        when(secondRate.getId()).thenReturn("rate_2");
        when(secondRate.getCarrier()).thenReturn("UPS");
        when(secondRate.getService()).thenReturn("Ground");
        when(secondRate.getRate()).thenReturn(Float.valueOf("8.25"));
        when(secondRate.getEstDeliveryDays()).thenReturn(4);

        when(shipment.getRates())
                .thenReturn(List.of(firstRate, secondRate));

        when(shipmentService.create(anyMap()))
                .thenReturn(shipment);

        List<ShippingRateProvider.ShippingRateQuote> quotes =
                provider.getRates(createQuery());

        assertEquals(2, quotes.size());
        assertEquals("USPS", quotes.get(0).carrier());
        assertEquals("UPS", quotes.get(1).carrier());
    }

    @Test
    void wrapsEasyPostFailure()
            throws Exception {

        when(shipmentService.create(anyMap()))
                .thenThrow(new RuntimeException("API failure"));

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> provider.getRates(createQuery())
                );

        assertEquals(
                "Unable to retrieve shipping rates",
                exception.getMessage()
        );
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