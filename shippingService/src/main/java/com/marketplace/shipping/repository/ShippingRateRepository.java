package com.marketplace.shipping.repository;

import com.marketplace.shipping.domain.ShippingRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShippingRateRepository
        extends JpaRepository<ShippingRate, UUID> {
}