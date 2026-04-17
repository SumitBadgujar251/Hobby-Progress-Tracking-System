package com.hobbytracker.service;

import com.hobbytracker.model.User;
import com.hobbytracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for User operations.
 * Since we use a single default user (id = 1), this primarily
 * handles fetching and updating that user's profile.
 */
@Service
@Transactional
public class UserService {

    private static final Long DEFAULT_USER_ID = 1L;

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Returns the single default user (id = 1).
     * Throws if not found — DataInitializer should have created it on startup.
     */
    @Transactional(readOnly = true)
    public User getDefaultUser() {
        return userRepository.findById(DEFAULT_USER_ID)
                .orElseThrow(() -> new RuntimeException(
                        "Default user not found. Make sure DataInitializer ran correctly."));
    }

    /**
     * Update profile fields (name, email, bio) for the default user.
     */
    public User updateProfile(String name, String email, String bio) {
        User user = getDefaultUser();
        user.setName(name);
        user.setEmail(email);
        user.setBio(bio);
        return userRepository.save(user);
    }
}
