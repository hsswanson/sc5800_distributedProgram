package com.marketplace.shipping.repository;

import com.marketplace.shipping.domain.ShippingRateRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShippingRateRequestRepository
        extends JpaRepository<ShippingRateRequest, UUID> {
}