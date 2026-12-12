package com.marketplace.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Component
public class ListingServiceRestClient
        implements ListingServiceClient {

    private final RestClient restClient;

    public ListingServiceRestClient(
            RestClient.Builder restClientBuilder,
            @Value("${services.listing.base-url}")
            String listingServiceBaseUrl
    ) {
        this.restClient =
                restClientBuilder
                        .baseUrl(listingServiceBaseUrl)
                        .build();
    }

    @Override
    public ListingSnapshot getAvailableListing(
            UUID listingId
    ) {
        ListingResponse response =
                restClient
                        .get()
                        .uri(
                                "/api/listings/{listingId}",
                                listingId
                        )
                        .retrieve()
                        .body(ListingResponse.class);

        ListingResponse listing =
                Objects.requireNonNull(
                        response,
                        "Listing Service returned no listing"
                );

        return new ListingSnapshot(
                listing.id(),
                listing.sellerId(),
                listing.name(),
                listing.price()
        );
    }

    @Override
    public void markListingSold(UUID listingId) {
        restClient
                .post()
                .uri(
                        "/api/listings/{listingId}/sell",
                        listingId
                )
                .retrieve()
                .toBodilessEntity();
    }

    private record ListingResponse(
            UUID id,
            UUID sellerId,
            String name,
            BigDecimal price
    ) {
    }
}