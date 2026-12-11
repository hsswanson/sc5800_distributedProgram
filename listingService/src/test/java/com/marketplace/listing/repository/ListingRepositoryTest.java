package com.marketplace.listing.repository;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ListingRepositoryTest {

    @Autowired
    private ListingRepository listingRepository;

    @BeforeEach
    void clearDatabase() {
        listingRepository.deleteAll();
    }

    @Test
    void returnsAvailableListingsByExactCategory() {
        Listing furniture = createListing(
                "Wooden Table",
                "Solid oak dining table",
                Category.FURNITURE
        );

        Listing electronics = createListing(
                "Television",
                "Flat-screen television",
                Category.ELECTRONICS
        );

        listingRepository.saveAll(
                List.of(furniture, electronics)
        );

        List<Listing> results =
                listingRepository.searchAvailableListings(
                        Category.FURNITURE,
                        null,
                        null
                );

        assertEquals(1, results.size());
        assertEquals("Wooden Table", results.get(0).getName());
    }

    @Test
    void searchesNamesPartiallyAndWithoutCaseSensitivity() {
        listingRepository.save(
                createListing(
                        "Wooden Dining Table",
                        "Solid oak table",
                        Category.FURNITURE
                )
        );

        List<Listing> results =
                listingRepository.searchAvailableListings(
                        null,
                        "TABLE",
                        null
                );

        assertEquals(1, results.size());
    }

    @Test
    void searchesDescriptionsByKeywordWithoutCaseSensitivity() {
        listingRepository.save(
                createListing(
                        "Dining Table",
                        "Solid oak table with minor scratches",
                        Category.FURNITURE
                )
        );

        List<Listing> results =
                listingRepository.searchAvailableListings(
                        null,
                        null,
                        "OAK"
                );

        assertEquals(1, results.size());
    }

    @Test
    void excludesSoldListings() {
        Listing listing = createListing(
                "Wooden Table",
                "Solid oak table",
                Category.FURNITURE
        );

        listing.sell();
        listingRepository.save(listing);

        List<Listing> results =
                listingRepository.searchAvailableListings(
                        Category.FURNITURE,
                        null,
                        null
                );

        assertTrue(results.isEmpty());
    }

    @Test
    void combinesSearchCriteriaUsingAndLogic() {
        listingRepository.save(
                createListing(
                        "Wooden Dining Table",
                        "Solid oak table",
                        Category.FURNITURE
                )
        );

        List<Listing> matchingResults =
                listingRepository.searchAvailableListings(
                        Category.FURNITURE,
                        "table",
                        "oak"
                );

        List<Listing> nonMatchingResults =
                listingRepository.searchAvailableListings(
                        Category.FURNITURE,
                        "chair",
                        "oak"
                );

        assertEquals(1, matchingResults.size());
        assertTrue(nonMatchingResults.isEmpty());
    }

    private Listing createListing(
            String name,
            String description,
            Category category
    ) {
        return new Listing(
                UUID.randomUUID(),
                name,
                description,
                category,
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
}