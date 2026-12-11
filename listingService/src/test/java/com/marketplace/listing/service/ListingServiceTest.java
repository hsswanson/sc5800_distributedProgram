package com.marketplace.listing.service;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.repository.ListingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @InjectMocks
    private ListingService listingService;

    @Test
    void searchTrimsTextCriteria() {
        List<Listing> expected = List.of();

        when(listingRepository.searchAvailableListings(
                Category.FURNITURE,
                "table",
                "oak"
        )).thenReturn(expected);

        List<Listing> results =
                listingService.searchListings(
                        Category.FURNITURE,
                        "  table  ",
                        "  oak  "
                );

        assertEquals(expected, results);

        verify(listingRepository).searchAvailableListings(
                eq(Category.FURNITURE),
                eq("table"),
                eq("oak")
        );
    }

    @Test
    void blankTextCriteriaBecomeNull() {
        when(listingRepository.searchAvailableListings(
                Category.FURNITURE,
                null,
                null
        )).thenReturn(List.of());

        listingService.searchListings(
                Category.FURNITURE,
                "   ",
                ""
        );

        verify(listingRepository).searchAvailableListings(
                eq(Category.FURNITURE),
                isNull(),
                isNull()
        );
    }

    @Test
    void searchReturnsRepositoryResults() {
        List<Listing> expected = List.of();

        when(listingRepository.searchAvailableListings(
                null,
                null,
                null
        )).thenReturn(expected);

        List<Listing> results =
                listingService.searchListings(
                        null,
                        null,
                        null
                );

        assertEquals(expected, results);
    }
}