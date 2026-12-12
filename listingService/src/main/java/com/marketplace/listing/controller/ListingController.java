package com.marketplace.listing.controller;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.dto.CreateListingRequest;
import com.marketplace.listing.dto.UpdateListingRequest;
import com.marketplace.listing.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    public List<Listing> searchListings(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String keyword
    ) {
        return listingService.searchListings(
                parseCategory(category),
                name,
                keyword
        );
    }

    @GetMapping("/{listingId}")
    public ResponseEntity<Listing> getListing(
            @PathVariable UUID listingId
    ) {
        return listingService.findListing(listingId)
                .map(ResponseEntity::ok)
                .orElseGet(
                        () -> ResponseEntity.notFound().build()
                );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Listing createListing(
            @Valid @RequestBody CreateListingRequest request
    ) {
        return listingService.createListing(request);
    }

    @DeleteMapping("/{listingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeListing(
            @PathVariable UUID listingId,
            @RequestHeader("X-User-Id") UUID currentUserId
    ) {
        listingService.removeListing(
                listingId,
                currentUserId
        );
    }
    @PutMapping("/{listingId}")
    public Listing updateListing(
            @PathVariable UUID listingId,
            @RequestHeader("X-User-Id") UUID currentUserId,
            @Valid @RequestBody UpdateListingRequest request
    ) {
        return listingService.updateListing(
                listingId,
                currentUserId,
                request
        );
    }

    @PostMapping("/{listingId}/sell")
    public ResponseEntity<Void> sellListing(
            @PathVariable UUID listingId
    ) {
        listingService.sellListing(listingId);

        return ResponseEntity.noContent().build();
    }

    private Category parseCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }

        try {
            return Category.valueOf(
                    category.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid listing category."
            );
        }
    }
}