package com.marketplace.listing.domain;

public class AvailableState implements ListingState {

    @Override
    public ListingStatus getStatus() {
        return ListingStatus.AVAILABLE;
    }

    @Override
    public void sell(Listing listing) {
        listing.changeState(new SoldState());
    }

    @Override
    public void remove(Listing listing) {
        listing.changeState(new RemovedState());
    }
}