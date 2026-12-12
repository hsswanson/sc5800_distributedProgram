package com.marketplace.listing.service;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.domain.ListingStatus;
import com.marketplace.listing.dto.UpdateListingRequest;
import com.marketplace.listing.repository.ListingRepository;
import org.springframework.stereotype.Service;
import com.marketplace.listing.dto.CreateListingRequest;
import org.springframework.transaction.annotation.Transactional;
import com.marketplace.listing.exception.ListingNotFoundException;
import com.marketplace.listing.exception.ListingOwnershipException;
import com.marketplace.listing.exception.ListingStateException;

import java.util.UUID;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Service
public class ListingService {

    private final ListingRepository listingRepository;

    public ListingService(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    public List<Listing> searchListings(
            Category category,
            String name,
            String keyword
    ) {
        return listingRepository.searchAvailableListings(
                category,
                normalize(name),
                normalize(keyword)
        );
    }
    public Optional<Listing> findListing(UUID listingId) {
        return listingRepository.findById(listingId);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    @Transactional
    public Listing createListing(CreateListingRequest request) {
        Listing listing = new Listing(
                request.sellerId(),
                request.name(),
                request.description(),
                request.category(),
                request.city(),
                request.state(),
                request.zipCode(),
                request.price(),
                request.weightOz(),
                request.lengthIn(),
                request.widthIn(),
                request.heightIn()
        );

        return listingRepository.save(listing);
    }

    @Transactional
    public Listing removeListing(
            UUID listingId,
            UUID currentUserId
    ) {
        Listing listing = listingRepository
                .findById(listingId)
                .orElseThrow(
                        () -> new ListingNotFoundException(listingId)
                );

        if (!listing.getSellerId().equals(currentUserId)) {
            throw new ListingOwnershipException(listingId);
        }

        try {
            listing.remove();
        } catch (IllegalStateException exception) {
            throw new ListingStateException(
                    listingId,
                    exception.getMessage()
            );
        }

        return listingRepository.save(listing);
    }

    @Transactional
    public Listing updateListing(
            UUID listingId,
            UUID currentUserId,
            UpdateListingRequest request
    ) {
        Listing listing = listingRepository
                .findById(listingId)
                .orElseThrow(
                        () -> new ListingNotFoundException(listingId)
                );

        if (!listing.getSellerId().equals(currentUserId)) {
            throw new ListingOwnershipException(listingId);
        }

        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new ListingStateException(
                    listingId,
                    "Only available listings can be edited."
            );
        }

        listing.updateDetails(
                request.name(),
                request.description(),
                request.category(),
                request.city(),
                request.state(),
                request.zipCode(),
                request.price(),
                request.weightOz(),
                request.lengthIn(),
                request.widthIn(),
                request.heightIn()
        );

        return listingRepository.save(listing);
    }

    @Transactional
    public Listing sellListing(UUID listingId) {
        Listing listing =
                listingRepository.findById(listingId)
                        .orElseThrow(() ->
                                new ListingNotFoundException(listingId)
                        );

        try {
            listing.sell();
        } catch (IllegalStateException exception) {
            throw new ListingStateException(
                    listingId,
                    "Listing cannot be sold in its current state"
            );
        }

        return listingRepository.save(listing);
    }

}