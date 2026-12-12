package com.marketplace.user.dto;

import com.marketplace.user.domain.ContactMethod;
import com.marketplace.user.domain.PaymentProcessor;

import java.util.UUID;

public record UserPreferencesResponse(
        UUID userId,
        ContactMethod preferredContactMethod,
        String contactValue,
        PaymentProcessor preferredPaymentProcessor
) {
}