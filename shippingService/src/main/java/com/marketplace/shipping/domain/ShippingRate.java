package com.marketplace.shipping.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "rates",
        schema = "shipping"
)
public class ShippingRate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(
            name = "rate_request_id",
            nullable = false
    )
    private UUID rateRequestId;

    @NotBlank
    @Column(
            name = "external_rate_id",
            nullable = false
    )
    private String externalRateId;

    @NotBlank
    @Column(nullable = false)
    private String carrier;

    @NotBlank
    @Column(
            name = "service_name",
            nullable = false
    )
    private String serviceName;

    @NotNull
    @DecimalMin("0.00")
    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal price;

    @NotNull
    @Min(0)
    @Column(
            name = "estimated_delivery_days",
            nullable = false
    )
    private Integer estimatedDeliveryDays;

    @NotNull
    @Column(
            name = "created_at",
            nullable = false
    )
    private OffsetDateTime createdAt;

    protected ShippingRate() {
        // Required by JPA.
    }

    public ShippingRate(
            UUID rateRequestId,
            String externalRateId,
            String carrier,
            String serviceName,
            BigDecimal price,
            Integer estimatedDeliveryDays
    ) {
        this.rateRequestId = rateRequestId;
        this.externalRateId = externalRateId;
        this.carrier = carrier;
        this.serviceName = serviceName;
        this.price = price;
        this.estimatedDeliveryDays = estimatedDeliveryDays;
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

    public UUID getRateRequestId() {
        return rateRequestId;
    }

    public String getExternalRateId() {
        return externalRateId;
    }

    public String getCarrier() {
        return carrier;
    }

    public String getServiceName() {
        return serviceName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getEstimatedDeliveryDays() {
        return estimatedDeliveryDays;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}