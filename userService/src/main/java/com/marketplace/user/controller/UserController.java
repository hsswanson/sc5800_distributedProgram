package com.marketplace.user.controller;

import com.marketplace.user.dto.UserPreferencesResponse;
import com.marketplace.user.dto.UserResponse;
import com.marketplace.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> findAllUsers() {
        return userService.findAllUsers()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @GetMapping("/{userId}/preferences")
    public UserPreferencesResponse getPreferences(
            @PathVariable UUID userId
    ) {
        return userService.getPreferences(userId);
    }
}