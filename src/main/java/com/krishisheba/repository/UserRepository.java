package com.krishisheba.repository;

import com.krishisheba.model.User;
import com.krishisheba.model.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 * 
 * Provides data access methods for user management including
 * authentication, user lookup, and administrative operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by username (case-insensitive)
     */
    Optional<User> findByUsernameIgnoreCase(String username);

    /**
     * Find user by email (case-insensitive)
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Find user by username or email (case-insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:usernameOrEmail) OR LOWER(u.email) = LOWER(:usernameOrEmail)")
    Optional<User> findByUsernameOrEmailIgnoreCase(@Param("usernameOrEmail") String usernameOrEmail);

    /**
     * Check if username exists (case-insensitive)
     */
    boolean existsByUsernameIgnoreCase(String username);

    /**
     * Check if email exists (case-insensitive)
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Find all users by role
     */
    List<User> findByRole(UserRole role);

    /**
     * Find all users by role with pagination
     */
    Page<User> findByRole(UserRole role, Pageable pageable);

    /**
     * Find all enabled users
     */
    List<User> findByEnabledTrue();

    /**
     * Find all disabled users
     */
    List<User> findByEnabledFalse();

    /**
     * Find users by role and enabled status
     */
    List<User> findByRoleAndEnabled(UserRole role, Boolean enabled);

    /**
     * Find users by role and enabled status with pagination
     */
    Page<User> findByRoleAndEnabled(UserRole role, Boolean enabled, Pageable pageable);

    /**
     * Find users created after a specific date
     */
    List<User> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Find users who logged in after a specific date
     */
    List<User> findByLastLoginAtAfter(LocalDateTime date);

    /**
     * Find users who never logged in
     */
    List<User> findByLastLoginAtIsNull();

    /**
     * Find locked users (those with lockedUntil set and not expired)
     */
    @Query("SELECT u FROM User u WHERE u.lockedUntil IS NOT NULL AND u.lockedUntil > :now")
    List<User> findLockedUsers(@Param("now") LocalDateTime now);

    /**
     * Find users with failed login attempts
     */
    @Query("SELECT u FROM User u WHERE u.loginAttempts > 0")
    List<User> findUsersWithFailedAttempts();

    /**
     * Search users by username, email, or full name (case-insensitive)
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Search users by role and search term
     */
    @Query("SELECT u FROM User u WHERE u.role = :role AND (" +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<User> searchUsersByRole(@Param("role") UserRole role, @Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find users by city
     */
    List<User> findByCityIgnoreCase(String city);

    /**
     * Find users by district
     */
    List<User> findByDistrictIgnoreCase(String district);

    /**
     * Find users by city and district
     */
    List<User> findByCityIgnoreCaseAndDistrictIgnoreCase(String city, String district);

    /**
     * Count users by role
     */
    long countByRole(UserRole role);

    /**
     * Count enabled users
     */
    long countByEnabledTrue();

    /**
     * Count disabled users
     */
    long countByEnabledFalse();

    /**
     * Count users created after a specific date
     */
    long countByCreatedAtAfter(LocalDateTime date);

    /**
     * Count users who logged in after a specific date
     */
    long countByLastLoginAtAfter(LocalDateTime date);

    /**
     * Update user's last login time
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    void updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);

    /**
     * Reset login attempts for a user
     */
    @Modifying
    @Query("UPDATE User u SET u.loginAttempts = 0, u.lockedUntil = NULL WHERE u.id = :userId")
    void resetLoginAttempts(@Param("userId") Long userId);

    /**
     * Increment login attempts for a user
     */
    @Modifying
    @Query("UPDATE User u SET u.loginAttempts = u.loginAttempts + 1 WHERE u.id = :userId")
    void incrementLoginAttempts(@Param("userId") Long userId);

    /**
     * Lock user account until specified time
     */
    @Modifying
    @Query("UPDATE User u SET u.lockedUntil = :lockUntil WHERE u.id = :userId")
    void lockUserAccount(@Param("userId") Long userId, @Param("lockUntil") LocalDateTime lockUntil);

    /**
     * Unlock user account
     */
    @Modifying
    @Query("UPDATE User u SET u.lockedUntil = NULL, u.loginAttempts = 0 WHERE u.id = :userId")
    void unlockUserAccount(@Param("userId") Long userId);

    /**
     * Enable or disable user account
     */
    @Modifying
    @Query("UPDATE User u SET u.enabled = :enabled WHERE u.id = :userId")
    void updateUserEnabledStatus(@Param("userId") Long userId, @Param("enabled") Boolean enabled);

    /**
     * Update user password
     */
    @Modifying
    @Query("UPDATE User u SET u.passwordHash = :passwordHash WHERE u.id = :userId")
    void updateUserPassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    /**
     * Find users with expired lock time (should be unlocked)
     */
    @Query("SELECT u FROM User u WHERE u.lockedUntil IS NOT NULL AND u.lockedUntil <= :now")
    List<User> findUsersWithExpiredLocks(@Param("now") LocalDateTime now);

    /**
     * Get user statistics by role
     */
    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> getUserStatsByRole();

    /**
     * Get user registration statistics by month
     */
    @Query("SELECT YEAR(u.createdAt), MONTH(u.createdAt), COUNT(u) FROM User u " +
           "WHERE u.createdAt >= :startDate GROUP BY YEAR(u.createdAt), MONTH(u.createdAt) " +
           "ORDER BY YEAR(u.createdAt), MONTH(u.createdAt)")
    List<Object[]> getUserRegistrationStatsByMonth(@Param("startDate") LocalDateTime startDate);

    /**
     * Find top active users by login frequency
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt IS NOT NULL " +
           "ORDER BY u.lastLoginAt DESC")
    Page<User> findTopActiveUsers(Pageable pageable);

    /**
     * Find inactive users (haven't logged in for specified days)
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt IS NULL OR u.lastLoginAt < :cutoffDate")
    List<User> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find users by partial phone number match
     */
    @Query("SELECT u FROM User u WHERE u.phoneNumber LIKE CONCAT('%', :phoneNumber, '%')")
    List<User> findByPhoneNumberContaining(@Param("phoneNumber") String phoneNumber);
}

