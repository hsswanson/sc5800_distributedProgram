package com.marketplace.shipping.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ShippingRateProvider {

    List<ShippingRateQuote> getRates(ShippingRateQuery query);

    record ShippingRateQuery(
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

    record ShippingRateQuote(
            String externalRateId,
            String carrier,
            String serviceName,
            BigDecimal price,
            Integer estimatedDeliveryDays
    ) {
    }
}