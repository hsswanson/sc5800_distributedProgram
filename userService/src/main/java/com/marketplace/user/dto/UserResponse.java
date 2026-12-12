package com.marketplace.user.dto;

import com.marketplace.user.domain.User;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String name
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName()
        );
    }
}