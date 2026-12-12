package com.marketplace.listing.service;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.domain.ListingStatus;
import com.marketplace.listing.repository.ListingRepository;
import com.marketplace.listing.exception.ListingNotFoundException;
import com.marketplace.listing.exception.ListingOwnershipException;
import com.marketplace.listing.exception.ListingStateException;
import com.marketplace.listing.dto.UpdateListingRequest;
import com.marketplace.listing.exception.ListingNotFoundException;
import com.marketplace.listing.exception.ListingOwnershipException;
import com.marketplace.listing.exception.ListingStateException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.marketplace.listing.dto.CreateListingRequest;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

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

    @Test
    void findListingReturnsListingWhenFound() {
        UUID listingId = UUID.randomUUID();
        Listing expectedListing = mock(Listing.class);

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(expectedListing));

        Optional<Listing> result =
                listingService.findListing(listingId);

        assertTrue(result.isPresent());
        assertSame(expectedListing, result.get());

        verify(listingRepository).findById(listingId);
    }

    @Test
    void findListingReturnsEmptyWhenNotFound() {
        UUID listingId = UUID.randomUUID();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.empty());

        Optional<Listing> result =
                listingService.findListing(listingId);

        assertTrue(result.isEmpty());

        verify(listingRepository).findById(listingId);
    }

    @Test
    void createListingBuildsAndSavesAvailableListing() {
        UUID sellerId = UUID.randomUUID();

        CreateListingRequest request =
                new CreateListingRequest(
                        sellerId,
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

        when(listingRepository.save(any(Listing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Listing result = listingService.createListing(request);

        ArgumentCaptor<Listing> captor =
                ArgumentCaptor.forClass(Listing.class);

        verify(listingRepository).save(captor.capture());

        Listing savedListing = captor.getValue();

        assertSame(savedListing, result);
        assertEquals(sellerId, savedListing.getSellerId());
        assertEquals("Wooden Table", savedListing.getName());
        assertEquals(Category.FURNITURE, savedListing.getCategory());
        assertEquals(
                ListingStatus.AVAILABLE,
                savedListing.getStatus()
        );
        assertEquals(
                new BigDecimal("45.00"),
                savedListing.getPrice()
        );
    }

    @Test
    void ownerCanRemoveAvailableListing() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        Listing listing = createListing(sellerId);

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        when(listingRepository.save(listing))
                .thenReturn(listing);

        Listing result =
                listingService.removeListing(
                        listingId,
                        sellerId
                );

        assertSame(listing, result);
        assertEquals(
                ListingStatus.REMOVED,
                listing.getStatus()
        );

        verify(listingRepository).save(listing);
    }

    @Test
    void nonOwnerCannotRemoveListing() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();
        UUID differentUserId = UUID.randomUUID();

        Listing listing = createListing(sellerId);

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        assertThrows(
                ListingOwnershipException.class,
                () -> listingService.removeListing(
                        listingId,
                        differentUserId
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void removingMissingListingFails() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.empty());

        assertThrows(
                ListingNotFoundException.class,
                () -> listingService.removeListing(
                        listingId,
                        sellerId
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void soldListingCannotBeRemoved() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        Listing listing = createListing(sellerId);
        listing.sell();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        assertThrows(
                ListingStateException.class,
                () -> listingService.removeListing(
                        listingId,
                        sellerId
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void removedListingCannotBeRemovedAgain() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        Listing listing = createListing(sellerId);
        listing.remove();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        assertThrows(
                ListingStateException.class,
                () -> listingService.removeListing(
                        listingId,
                        sellerId
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void ownerCanUpdateAvailableListing() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        Listing listing = createListing(sellerId);
        UpdateListingRequest request = updateRequest();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        when(listingRepository.save(listing))
                .thenReturn(listing);

        Listing result = listingService.updateListing(
                listingId,
                sellerId,
                request
        );

        assertSame(listing, result);
        assertEquals("Updated Table", listing.getName());
        assertEquals(
                Category.ANTIQUES,
                listing.getCategory()
        );
        assertEquals(
                new BigDecimal("60.00"),
                listing.getPrice()
        );

        verify(listingRepository).save(listing);
    }

    @Test
    void nonOwnerCannotUpdateListing() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();
        UUID differentUserId = UUID.randomUUID();

        Listing listing = createListing(sellerId);

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        assertThrows(
                ListingOwnershipException.class,
                () -> listingService.updateListing(
                        listingId,
                        differentUserId,
                        updateRequest()
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void soldListingCannotBeUpdated() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        Listing listing = createListing(sellerId);
        listing.sell();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        assertThrows(
                ListingStateException.class,
                () -> listingService.updateListing(
                        listingId,
                        sellerId,
                        updateRequest()
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void removedListingCannotBeUpdated() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        Listing listing = createListing(sellerId);
        listing.remove();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        assertThrows(
                ListingStateException.class,
                () -> listingService.updateListing(
                        listingId,
                        sellerId,
                        updateRequest()
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void missingListingCannotBeUpdated() {
        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.empty());

        assertThrows(
                ListingNotFoundException.class,
                () -> listingService.updateListing(
                        listingId,
                        sellerId,
                        updateRequest()
                )
        );

        verify(listingRepository, never())
                .save(any(Listing.class));
    }

    @Test
    void sellsAvailableListing() {
        UUID listingId = UUID.randomUUID();
        Listing listing = mock(Listing.class);

        when(listingRepository.findById(listingId))
                .thenReturn(Optional.of(listing));

        when(listingRepository.save(listing))
                .thenReturn(listing);

        Listing result =
                listingService.sellListing(listingId);

        assertEquals(listing, result);

        verify(listing).sell();
        verify(listingRepository).save(listing);
    }


    private Listing createListing(UUID sellerId) {
        return new Listing(
                sellerId,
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

    private UpdateListingRequest updateRequest() {
        return new UpdateListingRequest(
                "Updated Table",
                "Updated description",
                Category.ANTIQUES,
                "Cambridge",
                "MA",
                "02139",
                new BigDecimal("60.00"),
                new BigDecimal("40.00"),
                new BigDecimal("12.00"),
                new BigDecimal("9.00"),
                new BigDecimal("5.00")
        );
    }

}