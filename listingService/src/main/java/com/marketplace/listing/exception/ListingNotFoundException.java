package com.marketplace.listing.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ListingNotFoundException
        extends RuntimeException {

    public ListingNotFoundException(UUID listingId) {
        super("Listing not found: " + listingId);
    }
}