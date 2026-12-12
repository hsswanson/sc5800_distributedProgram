package com.marketplace.user.controller;

import com.marketplace.user.domain.ContactMethod;
import com.marketplace.user.domain.PaymentProcessor;
import com.marketplace.user.domain.User;
import com.marketplace.user.dto.UserPreferencesResponse;
import com.marketplace.user.dto.UserResponse;
import com.marketplace.user.exception.UserNotFoundException;
import com.marketplace.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UserController controller =
                new UserController(userService);

        mockMvc = standaloneSetup(controller).build();
    }

    @Test
    void findAllUsersReturns200AndUsers()
            throws Exception {

        UUID userId = UUID.randomUUID();
        User user = org.mockito.Mockito.mock(User.class);

        when(user.getId()).thenReturn(userId);
        when(user.getName()).thenReturn("Alice User");

        when(userService.findAllUsers())
                .thenReturn(List.of(user));

        mockMvc.perform(
                        get("/api/users")
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$[0].id")
                                .value(userId.toString())
                )
                .andExpect(
                        jsonPath("$[0].name")
                                .value("Alice User")
                );

        verify(userService).findAllUsers();
    }

    @Test
    void getPreferencesReturns200AndPreferences()
            throws Exception {

        UUID userId = UUID.randomUUID();

        UserPreferencesResponse preferences =
                new UserPreferencesResponse(
                        userId,
                        ContactMethod.EMAIL,
                        "alice@example.com",
                        PaymentProcessor.SIMULATED_STRIPE
                );

        when(userService.getPreferences(userId))
                .thenReturn(preferences);

        mockMvc.perform(
                        get("/api/users/{userId}/preferences", userId)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.userId")
                                .value(userId.toString())
                )
                .andExpect(
                        jsonPath("$.preferredContactMethod")
                                .value("EMAIL")
                )
                .andExpect(
                        jsonPath("$.contactValue")
                                .value("alice@example.com")
                )
                .andExpect(
                        jsonPath("$.preferredPaymentProcessor")
                                .value("SIMULATED_STRIPE")
                );

        verify(userService).getPreferences(userId);
    }

    @Test
    void getPreferencesReturns404ForMissingUser()
            throws Exception {

        UUID userId = UUID.randomUUID();

        when(userService.getPreferences(userId))
                .thenThrow(
                        new UserNotFoundException(userId)
                );

        mockMvc.perform(
                        get("/api/users/{userId}/preferences", userId)
                )
                .andExpect(status().isNotFound());

        verify(userService).getPreferences(userId);
    }
}