package com.marketplace.order.client;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ShippingServiceClient {

    List<ShippingRate> requestRates(
            ShippingRateRequest request
    );

    record ShippingRateRequest(
            UUID listingId,
            Address origin,
            Address destination,
            BigDecimal weightOz,
            BigDecimal lengthIn,
            BigDecimal widthIn,
            BigDecimal heightIn
    ) {
    }

    record Address(
            String name,
            String city,
            String state,
            String zipCode
    ) {
    }

    record ShippingRate(
            String externalRateId,
            String carrier,
            String serviceName,
            BigDecimal price,
            Integer estimatedDeliveryDays
    ) {
    }
}