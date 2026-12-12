package com.marketplace.listing.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.CONFLICT)
public class ListingStateException
        extends RuntimeException {

    public ListingStateException(
            UUID listingId,
            String message
    ) {
        super(
                "Listing " + listingId + ": " + message
        );
    }
}