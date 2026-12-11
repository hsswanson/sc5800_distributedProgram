package com.marketplace.listing.domain;

public class RemovedState implements ListingState {

    @Override
    public ListingStatus getStatus() {
        return ListingStatus.REMOVED;
    }

    @Override
    public void sell(Listing listing) {
        throw new IllegalStateException(
                "A removed listing cannot be purchased."
        );
    }

    @Override
    public void remove(Listing listing) {
        throw new IllegalStateException(
                "A removed listing is already removed."
        );
    }
}