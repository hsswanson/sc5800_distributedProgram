package com.marketplace.listing.controller;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.service.ListingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import com.marketplace.listing.dto.CreateListingRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import java.util.UUID;

import java.util.List;
import java.util.Locale;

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