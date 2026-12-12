package com.marketplace.shipping.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShippingRateProviderTest {

    @Test
    void shippingRateQueryStoresPackageInformation() {
        UUID listingId = UUID.randomUUID();

        ShippingRateProvider.ShippingRateQuery query =
                new ShippingRateProvider.ShippingRateQuery(
                        listingId,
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

        assertEquals(listingId, query.listingId());
        assertEquals("Austin", query.origin().city());
        assertEquals("Dallas", query.destination().city());
        assertEquals(new BigDecimal("24.50"), query.weightOz());
    }

    @Test
    void shippingRateQuoteStoresProviderResponse() {
        ShippingRateProvider.ShippingRateQuote quote =
                new ShippingRateProvider.ShippingRateQuote(
                        "rate_123",
                        "USPS",
                        "Priority",
                        new BigDecimal("9.99"),
                        3
                );

        assertEquals("rate_123", quote.externalRateId());
        assertEquals("USPS", quote.carrier());
        assertEquals("Priority", quote.serviceName());
        assertEquals(new BigDecimal("9.99"), quote.price());
        assertEquals(3, quote.estimatedDeliveryDays());
    }

    @Test
    void providerCanReturnMultipleQuotes() {
        ShippingRateProvider provider = query -> List.of(
                new ShippingRateProvider.ShippingRateQuote(
                        "rate_1",
                        "USPS",
                        "Ground",
                        new BigDecimal("7.50"),
                        5
                ),
                new ShippingRateProvider.ShippingRateQuote(
                        "rate_2",
                        "UPS",
                        "Ground",
                        new BigDecimal("8.25"),
                        4
                )
        );

        List<ShippingRateProvider.ShippingRateQuote> rates =
                provider.getRates(null);

        assertEquals(2, rates.size());
        assertEquals("USPS", rates.get(0).carrier());
        assertEquals("UPS", rates.get(1).carrier());
    }
}