package com.marketplace.shipping.dto;

import com.marketplace.shipping.domain.ShippingRate;

import java.math.BigDecimal;
import java.util.UUID;

public record ShippingRateResponse(
        UUID id,
        String externalRateId,
        String carrier,
        String serviceName,
        BigDecimal price,
        Integer estimatedDeliveryDays
) {
    public static ShippingRateResponse from(
            ShippingRate rate
    ) {
        return new ShippingRateResponse(
                rate.getId(),
                rate.getExternalRateId(),
                rate.getCarrier(),
                rate.getServiceName(),
                rate.getPrice(),
                rate.getEstimatedDeliveryDays()
        );
    }
}