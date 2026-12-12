package com.marketplace.user.service;

import com.marketplace.user.domain.ContactMethod;
import com.marketplace.user.domain.User;
import com.marketplace.user.dto.UserPreferencesResponse;
import com.marketplace.user.exception.UserNotFoundException;
import com.marketplace.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAllUsers() {
        return userRepository.findAllByOrderByNameAsc();
    }

    public User findUser(UUID userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(
                        () -> new UserNotFoundException(userId)
                );
    }

    public UserPreferencesResponse getPreferences(
            UUID userId
    ) {
        User user = findUser(userId);

        String contactValue =
                getContactValue(user);

        return new UserPreferencesResponse(
                user.getId(),
                user.getPreferredContactMethod(),
                contactValue,
                user.getPreferredPaymentProcessor()
        );
    }

    private String getContactValue(User user) {
        if (user.getPreferredContactMethod()
                == ContactMethod.EMAIL) {
            return user.getEmail();
        }

        return user.getPhone();
    }
}