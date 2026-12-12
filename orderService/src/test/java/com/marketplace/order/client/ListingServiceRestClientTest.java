package com.marketplace.order.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ListingServiceRestClientTest {

    private MockRestServiceServer mockServer;
    private ListingServiceRestClient listingServiceClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder restClientBuilder =
                RestClient.builder();

        mockServer =
                MockRestServiceServer
                        .bindTo(restClientBuilder)
                        .build();

        listingServiceClient =
                new ListingServiceRestClient(
                        restClientBuilder,
                        "http://listing-service"
                );
    }

    @Test
    void retrievesAvailableListing() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        mockServer
                .expect(requestTo(
                        "http://listing-service/api/listings/"
                                + listingId
                ))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                        {
                          "id": "%s",
                          "sellerId": "%s",
                          "name": "Vintage Lamp",
                          "price": 40.00
                        }
                        """.formatted(
                                listingId,
                                sellerId
                        ),
                        MediaType.APPLICATION_JSON
                ));

        ListingServiceClient.ListingSnapshot listing =
                listingServiceClient.getAvailableListing(
                        listingId
                );

        assertEquals(listingId, listing.id());
        assertEquals(sellerId, listing.sellerId());
        assertEquals("Vintage Lamp", listing.name());
        assertEquals(
                0,
                listing.price().compareTo(
                        new java.math.BigDecimal("40.00")
                )
        );

        mockServer.verify();
    }

    @Test
    void marksListingSold() {
        UUID listingId = UUID.randomUUID();

        mockServer
                .expect(requestTo(
                        "http://listing-service/api/listings/"
                                + listingId
                                + "/sell"
                ))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withNoContent());

        listingServiceClient.markListingSold(
                listingId
        );

        mockServer.verify();
    }
}