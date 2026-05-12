package com.tata.delivery.repository;

import com.tata.delivery.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Find user by user ID
     */
    Optional<User> findByUserId(String userId);

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by mobile number
     */
    Optional<User> findByMobile(String mobile);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Check if mobile exists
     */
    boolean existsByMobile(String mobile);

    /**
     * Check if user ID exists
     */
    boolean existsByUserId(String userId);

    /**
     * Find user by email or mobile
     */
    @Query("SELECT u FROM User u WHERE u.email = :emailOrMobile OR u.mobile = :emailOrMobile")
    Optional<User> findByEmailOrMobile(@Param("emailOrMobile") String emailOrMobile);

    /**
     * Count users by role
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") User.Role role);

    /**
     * Find users by status
     */
    @Query("SELECT u FROM User u WHERE u.status = :status")
    java.util.List<User> findByStatus(@Param("status") User.UserStatus status);

    /**
     * Find users by role
     */
    @Query("SELECT u FROM User u WHERE u.role = :role")
    java.util.List<User> findByRole(@Param("role") User.Role role);

    /**
     * Count users by status
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status")
    long countByStatus(@Param("status") User.UserStatus status);
}
