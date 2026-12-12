package com.marketplace.listing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "listings",
        schema = "listings"
)
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(
            name = "seller_id",
            nullable = false
    )
    private UUID sellerId;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @NotBlank
    @Column(nullable = false)
    private String city;

    @NotBlank
    @Column(nullable = false)
    private String state;

    @NotBlank
    @Column(
            name = "zip_code",
            nullable = false
    )
    private String zipCode;

    @NotNull
    @DecimalMin("0.00")
    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal price;

    @NotNull
    @DecimalMin("0.01")
    @Column(
            name = "weight_oz",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal weightOz;

    @NotNull
    @DecimalMin("0.01")
    @Column(
            name = "length_in",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal lengthIn;

    @NotNull
    @DecimalMin("0.01")
    @Column(
            name = "width_in",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal widthIn;

    @NotNull
    @DecimalMin("0.01")
    @Column(
            name = "height_in",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal heightIn;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ListingStatus status;

    @NotNull
    @Column(
            name = "created_at",
            nullable = false
    )
    private OffsetDateTime createdAt;

    @NotNull
    @Column(
            name = "updated_at",
            nullable = false
    )
    private OffsetDateTime updatedAt;

    @Transient
    private ListingState stateObject;

    protected Listing() {
        // Required by JPA.
    }

    public Listing(
            UUID sellerId,
            String name,
            String description,
            Category category,
            String city,
            String state,
            String zipCode,
            BigDecimal price,
            BigDecimal weightOz,
            BigDecimal lengthIn,
            BigDecimal widthIn,
            BigDecimal heightIn
    ) {
        this.sellerId = sellerId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.price = price;
        this.weightOz = weightOz;
        this.lengthIn = lengthIn;
        this.widthIn = widthIn;
        this.heightIn = heightIn;

        this.status = ListingStatus.AVAILABLE;
        this.stateObject = new AvailableState();
    }

    @PrePersist
    private void prepareForInsert() {
        OffsetDateTime now = OffsetDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }

        if (status == null) {
            status = ListingStatus.AVAILABLE;
        }

        if (stateObject == null) {
            stateObject = stateFor(status);
        }
    }

    @PreUpdate
    private void prepareForUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    @PostLoad
    private void restoreStateObject() {
        stateObject = stateFor(status);
    }

    public void sell() {
        stateObject.sell(this);
    }

    public void remove() {
        stateObject.remove(this);
    }

    void changeState(ListingState newState) {
        this.stateObject = newState;
        this.status = newState.getStatus();
    }

    private ListingState stateFor(ListingStatus status) {
        return switch (status) {
            case AVAILABLE -> new AvailableState();
            case SOLD -> new SoldState();
            case REMOVED -> new RemovedState();
        };
    }

    public UUID getId() {
        return id;
    }

    public UUID getSellerId() {
        return sellerId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getWeightOz() {
        return weightOz;
    }

    public BigDecimal getLengthIn() {
        return lengthIn;
    }

    public BigDecimal getWidthIn() {
        return widthIn;
    }

    public BigDecimal getHeightIn() {
        return heightIn;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void updateDetails(
            String name,
            String description,
            Category category,
            String city,
            String state,
            String zipCode,
            BigDecimal price,
            BigDecimal weightOz,
            BigDecimal lengthIn,
            BigDecimal widthIn,
            BigDecimal heightIn
    ) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.price = price;
        this.weightOz = weightOz;
        this.lengthIn = lengthIn;
        this.widthIn = widthIn;
        this.heightIn = heightIn;
    }
}