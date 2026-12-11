package com.marketplace.listing.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingTest {

    private Listing createListing() {
        return new Listing(
                UUID.randomUUID(),
                "Wooden Table",
                "Solid oak dining table",
                Category.FURNITURE,
                "Boston",
                "MA",
                "02115",
                new BigDecimal("45.00"),
                new BigDecimal("32.00"),
                new BigDecimal("10.00"),
                new BigDecimal("8.00"),
                new BigDecimal("4.00")
        );
    }

    @Test
    void newListingStartsAsAvailable() {
        Listing listing = createListing();

        assertEquals(
                ListingStatus.AVAILABLE,
                listing.getStatus()
        );
    }

    @Test
    void availableListingCanBeSold() {
        Listing listing = createListing();

        listing.sell();

        assertEquals(
                ListingStatus.SOLD,
                listing.getStatus()
        );
    }

    @Test
    void availableListingCanBeRemoved() {
        Listing listing = createListing();

        listing.remove();

        assertEquals(
                ListingStatus.REMOVED,
                listing.getStatus()
        );
    }

    @Test
    void soldListingCannotBeSoldAgain() {
        Listing listing = createListing();
        listing.sell();

        assertThrows(
                IllegalStateException.class,
                listing::sell
        );
    }

    @Test
    void soldListingCannotBeRemoved() {
        Listing listing = createListing();
        listing.sell();

        assertThrows(
                IllegalStateException.class,
                listing::remove
        );
    }

    @Test
    void removedListingCannotBeSold() {
        Listing listing = createListing();
        listing.remove();

        assertThrows(
                IllegalStateException.class,
                listing::sell
        );
    }

    @Test
    void removedListingCannotBeRemovedAgain() {
        Listing listing = createListing();
        listing.remove();

        assertThrows(
                IllegalStateException.class,
                listing::remove
        );
    }
}