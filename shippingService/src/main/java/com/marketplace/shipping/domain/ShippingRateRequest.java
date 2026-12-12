package com.marketplace.shipping.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "rate_requests",
        schema = "shipping"
)
public class ShippingRateRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(
            name = "listing_id",
            nullable = false
    )
    private UUID listingId;

    @NotBlank
    @Column(
            name = "destination_name",
            nullable = false
    )
    private String destinationName;

    @NotBlank
    @Column(
            name = "destination_city",
            nullable = false
    )
    private String destinationCity;

    @NotBlank
    @Column(
            name = "destination_state",
            nullable = false
    )
    private String destinationState;

    @NotBlank
    @Column(
            name = "destination_zip_code",
            nullable = false
    )
    private String destinationZipCode;

    @NotNull
    @Column(
            name = "created_at",
            nullable = false
    )
    private OffsetDateTime createdAt;

    protected ShippingRateRequest() {
        // Required by JPA.
    }

    public ShippingRateRequest(
            UUID listingId,
            String destinationName,
            String destinationCity,
            String destinationState,
            String destinationZipCode
    ) {
        this.listingId = listingId;
        this.destinationName = destinationName;
        this.destinationCity = destinationCity;
        this.destinationState = destinationState;
        this.destinationZipCode = destinationZipCode;
        this.createdAt = OffsetDateTime.now();
    }

    @PrePersist
    private void prepareForInsert() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getListingId() {
        return listingId;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public String getDestinationState() {
        return destinationState;
    }

    public String getDestinationZipCode() {
        return destinationZipCode;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}