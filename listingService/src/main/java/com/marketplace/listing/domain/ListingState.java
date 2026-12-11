package com.marketplace.listing.domain;

public interface ListingState {

    ListingStatus getStatus();

    void sell(Listing listing);

    void remove(Listing listing);
}