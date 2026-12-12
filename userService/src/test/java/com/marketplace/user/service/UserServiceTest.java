package com.marketplace.user.service;

import com.marketplace.user.domain.ContactMethod;
import com.marketplace.user.domain.PaymentProcessor;
import com.marketplace.user.domain.User;
import com.marketplace.user.dto.UserPreferencesResponse;
import com.marketplace.user.exception.UserNotFoundException;
import com.marketplace.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void findAllUsersReturnsUsersFromRepository() {
        List<User> expectedUsers = List.of(
                createUser(
                        "Alice User",
                        "alice@example.com"
                ),
                createUser(
                        "Bob User",
                        "bob@example.com"
                )
        );

        when(userRepository.findAllByOrderByNameAsc())
                .thenReturn(expectedUsers);

        List<User> result =
                userService.findAllUsers();

        assertSame(expectedUsers, result);

        verify(userRepository)
                .findAllByOrderByNameAsc();
    }

    @Test
    void findUserReturnsExistingUser() {
        UUID userId = UUID.randomUUID();
        User expectedUser = createUser(
                "Hunter Swanson",
                "hunter@example.com"
        );

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(expectedUser));

        User result =
                userService.findUser(userId);

        assertSame(expectedUser, result);

        verify(userRepository).findById(userId);
    }

    @Test
    void findUserThrowsWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.findUser(userId)
        );

        verify(userRepository).findById(userId);
    }

    @Test
    void getPreferencesUsesEmailWhenEmailIsPreferred() {
        UUID userId = UUID.randomUUID();

        User user = Mockito.mock(User.class);

        when(user.getId()).thenReturn(userId);
        when(user.getEmail())
                .thenReturn("hunter@example.com");
        when(user.getPreferredContactMethod())
                .thenReturn(ContactMethod.EMAIL);
        when(user.getPreferredPaymentProcessor())
                .thenReturn(PaymentProcessor.SIMULATED_STRIPE);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        UserPreferencesResponse result =
                userService.getPreferences(userId);

        assertEquals(userId, result.userId());
        assertEquals(
                ContactMethod.EMAIL,
                result.preferredContactMethod()
        );
        assertEquals(
                "hunter@example.com",
                result.contactValue()
        );
        assertEquals(
                PaymentProcessor.SIMULATED_STRIPE,
                result.preferredPaymentProcessor()
        );
    }

    @Test
    void getPreferencesUsesPhoneWhenPhoneIsPreferred() {
        UUID userId = UUID.randomUUID();

        User user = Mockito.mock(User.class);

        when(user.getId()).thenReturn(userId);
        when(user.getPhone())
                .thenReturn("555-123-4567");
        when(user.getPreferredContactMethod())
                .thenReturn(ContactMethod.PHONE);
        when(user.getPreferredPaymentProcessor())
                .thenReturn(PaymentProcessor.SIMULATED_PAYPAL);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        UserPreferencesResponse result =
                userService.getPreferences(userId);

        assertEquals(userId, result.userId());
        assertEquals(
                ContactMethod.PHONE,
                result.preferredContactMethod()
        );
        assertEquals(
                "555-123-4567",
                result.contactValue()
        );
        assertEquals(
                PaymentProcessor.SIMULATED_PAYPAL,
                result.preferredPaymentProcessor()
        );
    }

    private User createUser(
            String name,
            String email
    ) {
        return new User(
                name,
                email,
                "555-123-4567",
                ContactMethod.EMAIL,
                PaymentProcessor.SIMULATED_STRIPE,
                false
        );
    }
}