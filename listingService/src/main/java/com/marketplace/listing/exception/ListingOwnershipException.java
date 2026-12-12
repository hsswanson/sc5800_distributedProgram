package com.marketplace.listing.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class ListingOwnershipException
        extends RuntimeException {

    public ListingOwnershipException(UUID listingId) {
        super(
                "User does not own listing: "
                        + listingId
        );
    }
}