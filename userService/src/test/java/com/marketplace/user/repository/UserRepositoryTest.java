package com.marketplace.user.repository;

import com.marketplace.user.domain.ContactMethod;
import com.marketplace.user.domain.PaymentProcessor;
import com.marketplace.user.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsUserById() {
        User savedUser = userRepository.saveAndFlush(
                createUser(
                        "Hunter Swanson",
                        "hunter@example.com"
                )
        );

        Optional<User> result =
                userRepository.findById(savedUser.getId());

        assertTrue(result.isPresent());
        assertEquals(
                "Hunter Swanson",
                result.get().getName()
        );
    }

    @Test
    void returnsUsersAlphabeticallyByName() {
        userRepository.saveAndFlush(
                createUser(
                        "Zachary User",
                        "zachary@example.com"
                )
        );

        userRepository.saveAndFlush(
                createUser(
                        "Alice User",
                        "alice@example.com"
                )
        );

        List<User> users =
                userRepository.findAllByOrderByNameAsc();

        assertEquals("Alice User", users.get(0).getName());
        assertEquals("Zachary User", users.get(1).getName());
    }

    @Test
    void findsUserByEmailWithoutCaseSensitivity() {
        userRepository.saveAndFlush(
                createUser(
                        "Hunter Swanson",
                        "hunter@example.com"
                )
        );

        Optional<User> result =
                userRepository.findByEmailIgnoreCase(
                        "HUNTER@EXAMPLE.COM"
                );

        assertTrue(result.isPresent());
        assertEquals(
                "Hunter Swanson",
                result.get().getName()
        );
    }

    @Test
    void missingEmailReturnsEmptyOptional() {
        Optional<User> result =
                userRepository.findByEmailIgnoreCase(
                        "missing@example.com"
                );

        assertTrue(result.isEmpty());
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