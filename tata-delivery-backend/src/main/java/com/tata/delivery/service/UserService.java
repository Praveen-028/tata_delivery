package com.tata.delivery.service;

import com.tata.delivery.entity.User;
import com.tata.delivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service class for User operations
 */
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    private final AtomicInteger userIdCounter = new AtomicInteger(1000);

    /**
     * Generate unique user ID
     */
    private String generateUserId() {
        String userId;
        do {
            userId = "TATA" + userIdCounter.incrementAndGet();
        } while (userRepository.existsByUserId(userId));
        return userId;
    }

    /**
     * Register a new user
     */
    public User registerUser(User user) {
        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Check if mobile already exists
        if (userRepository.existsByMobile(user.getMobile())) {
            throw new RuntimeException("Mobile number already registered");
        }

        // Generate user ID
        user.setUserId(generateUserId());

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Set default values
        user.setRole(User.Role.CUSTOMER);
        user.setStatus(User.UserStatus.ACTIVE);
        user.setCreatedDate(LocalDateTime.now());

        // Save user
        User savedUser = userRepository.save(user);

        // Send registration email with user ID
        try {
            emailService.sendRegistrationEmail(savedUser);
        } catch (Exception e) {
            // Log error but don't fail registration
            System.err.println("Failed to send registration email: " + e.getMessage());
        }

        return savedUser;
    }

    /**
     * Find user by user ID
     */
    public Optional<User> findByUserId(String userId) {
        return userRepository.findByUserId(userId);
    }

    /**
     * Find user by email
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Find user by mobile
     */
    public Optional<User> findByMobile(String mobile) {
        return userRepository.findByMobile(mobile);
    }

    /**
     * Update user profile
     */
    public User updateUser(String userId, User updatedUser) {
        User existingUser = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update fields
        existingUser.setName(updatedUser.getName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setMobile(updatedUser.getMobile());
        existingUser.setAddressLine1(updatedUser.getAddressLine1());
        existingUser.setAddressLine2(updatedUser.getAddressLine2());
        existingUser.setCity(updatedUser.getCity());
        existingUser.setState(updatedUser.getState());
        existingUser.setPostalCode(updatedUser.getPostalCode());
        existingUser.setCountryCode(updatedUser.getCountryCode());
        existingUser.setUpdatedDate(LocalDateTime.now());

        return userRepository.save(existingUser);
    }

    /**
     * Change user password
     */
    public void changePassword(String userId, String oldPassword, String newPassword) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Encode and set new password
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedDate(LocalDateTime.now());

        userRepository.save(user);
    }

    /**
     * Reset password
     */
    public void resetPassword(String userId, String newPassword) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedDate(LocalDateTime.now());

        userRepository.save(user);
    }

    /**
     * Get all users (admin only)
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get users by role
     */
    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    /**
     * Get users by status
     */
    public List<User> getUsersByStatus(User.UserStatus status) {
        return userRepository.findByStatus(status);
    }

    /**
     * Activate/deactivate user (admin only)
     */
    public User updateUserStatus(String userId, User.UserStatus status) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(status);
        user.setUpdatedDate(LocalDateTime.now());

        return userRepository.save(user);
    }

    /**
     * Delete user (admin only)
     */
    public void deleteUser(String userId) {
        if (!userRepository.existsByUserId(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }

    /**
     * Get user statistics
     */
    public UserStatistics getUserStatistics() {
        long totalUsers = userRepository.count();
        long customers = userRepository.countByRole(User.Role.CUSTOMER);
        long admins = userRepository.countByRole(User.Role.ADMIN);
        long activeUsers = userRepository.countByStatus(User.UserStatus.ACTIVE);

        return new UserStatistics(totalUsers, customers, admins, activeUsers);
    }

    /**
     * Load user by username for Spring Security
     */
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }

    /**
     * User statistics record
     */
    public record UserStatistics(long totalUsers, long customers, long admins, long activeUsers) {}
}
