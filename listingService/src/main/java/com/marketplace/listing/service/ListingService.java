package com.marketplace.listing.service;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.repository.ListingRepository;
import org.springframework.stereotype.Service;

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


}