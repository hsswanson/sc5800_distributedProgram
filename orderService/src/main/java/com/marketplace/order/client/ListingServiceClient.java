package com.marketplace.order.client;

import java.math.BigDecimal;
import java.util.UUID;

public interface ListingServiceClient {

    ListingSnapshot getAvailableListing(
            UUID listingId
    );

    void markListingSold(
            UUID listingId,
            UUID buyerId
    );

    record ListingSnapshot(
            UUID id,
            UUID sellerId,
            String name,
            BigDecimal price
    ) {
    }
}