package com.marketplace.order.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "orders",
        schema = "orders"
)
public class Order {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID listingId;

    @Column(nullable = false)
    private UUID buyerId;

    @Column(nullable = false)
    private UUID sellerId;

    @Column(nullable = false)
    private String itemName;

    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal itemPrice;

    @Column(nullable = false)
    private String shippingCarrier;

    @Column(nullable = false)
    private String shippingService;

    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal shippingCost;

    @Column(nullable = false)
    private Integer expectedDeliveryDays;

    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String receivingCustomerName;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    protected Order() {
        // Required by JPA
    }

    public Order(
            UUID listingId,
            UUID buyerId,
            UUID sellerId,
            String itemName,
            BigDecimal itemPrice,
            String shippingCarrier,
            String shippingService,
            BigDecimal shippingCost,
            Integer expectedDeliveryDays,
            BigDecimal totalAmount,
            String receivingCustomerName
    ) {
        this.listingId = listingId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.itemName = itemName;
        this.itemPrice = itemPrice;
        this.shippingCarrier = shippingCarrier;
        this.shippingService = shippingService;
        this.shippingCost = shippingCost;
        this.expectedDeliveryDays = expectedDeliveryDays;
        this.totalAmount = totalAmount;
        this.receivingCustomerName = receivingCustomerName;
        this.createdAt = OffsetDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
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

    public UUID getBuyerId() {
        return buyerId;
    }

    public UUID getSellerId() {
        return sellerId;
    }

    public String getItemName() {
        return itemName;
    }

    public BigDecimal getItemPrice() {
        return itemPrice;
    }

    public String getShippingCarrier() {
        return shippingCarrier;
    }

    public String getShippingService() {
        return shippingService;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public Integer getExpectedDeliveryDays() {
        return expectedDeliveryDays;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getReceivingCustomerName() {
        return receivingCustomerName;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}