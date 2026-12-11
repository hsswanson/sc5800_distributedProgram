package com.marketplace.listing.domain;

public class SoldState implements ListingState {

    @Override
    public ListingStatus getStatus() {
        return ListingStatus.SOLD;
    }

    @Override
    public void sell(Listing listing) {
        throw new IllegalStateException(
                "A sold listing cannot be sold again."
        );
    }

    @Override
    public void remove(Listing listing) {
        throw new IllegalStateException(
                "A sold listing cannot be removed."
        );
    }
}