package com.krishisheba.service;

import com.krishisheba.dto.SignupRequest;
import com.krishisheba.dto.UserDto;
import com.krishisheba.model.User;
import com.krishisheba.model.UserRole;
import com.krishisheba.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for User entity operations.
 * Handles user management, authentication, and business logic.
 */
@Service
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(@Lazy UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmailIgnoreCase(usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPasswordHash())
                .authorities("ROLE_" + user.getRole().name())
                .accountExpired(false)
                .accountLocked(!user.isAccountNonLocked())
                .credentialsExpired(false)
                .disabled(!user.getEnabled())
                .build();
    }

    /**
     * Create a new user account
     */
    public UserDto createUser(SignupRequest signupRequest) {
        // Check if username already exists
        if (userRepository.existsByUsernameIgnoreCase(signupRequest.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmailIgnoreCase(signupRequest.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create new user
        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setEmail(signupRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(signupRequest.getPassword()));
        user.setFullName(signupRequest.getFullName());
        user.setPhoneNumber(signupRequest.getPhoneNumber());
        user.setRole(signupRequest.getRole());
        user.setAddress(signupRequest.getAddress());
        user.setCity(signupRequest.getCity());
        user.setDistrict(signupRequest.getDistrict());
        user.setPostalCode(signupRequest.getPostalCode());
        user.setEnabled(true);

        User savedUser = userRepository.saveAndFlush(user);
        return convertToDto(savedUser);
    }

    /**
     * Find user by ID
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> findById(Long id) {
        return userRepository.findById(id).map(this::convertToDto);
    }

    /**
     * Find user by username
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> findByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username).map(this::convertToDto);
    }

    /**
     * Find user by email
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email).map(this::convertToDto);
    }

    /**
     * Find user by username or email
     */
    @Transactional(readOnly = true)
    public Optional<User> findUserByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmailIgnoreCase(usernameOrEmail);
    }

    /**
     * Get all users with pagination
     */
    @Transactional(readOnly = true)
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::convertToDto);
    }

    /**
     * Get users by role
     */
    @Transactional(readOnly = true)
    public List<UserDto> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get users by role with pagination
     */
    @Transactional(readOnly = true)
    public Page<UserDto> getUsersByRole(UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable).map(this::convertToDto);
    }

    /**
     * Search users
     */
    @Transactional(readOnly = true)
    public Page<UserDto> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.searchUsers(searchTerm, pageable).map(this::convertToDto);
    }

    /**
     * Search users by role
     */
    @Transactional(readOnly = true)
    public Page<UserDto> searchUsersByRole(UserRole role, String searchTerm, Pageable pageable) {
        return userRepository.searchUsersByRole(role, searchTerm, pageable).map(this::convertToDto);
    }

    /**
     * Update user profile
     */
    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Update fields
        if (userDto.getFullName() != null) {
            user.setFullName(userDto.getFullName());
        }
        if (userDto.getPhoneNumber() != null) {
            user.setPhoneNumber(userDto.getPhoneNumber());
        }
        if (userDto.getAddress() != null) {
            user.setAddress(userDto.getAddress());
        }
        if (userDto.getCity() != null) {
            user.setCity(userDto.getCity());
        }
        if (userDto.getDistrict() != null) {
            user.setDistrict(userDto.getDistrict());
        }
        if (userDto.getPostalCode() != null) {
            user.setPostalCode(userDto.getPostalCode());
        }

        User savedUser = userRepository.save(user);
        return convertToDto(savedUser);
    }

    /**
     * Change user password
     */
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Enable or disable user account
     */
    public void updateUserEnabledStatus(Long userId, Boolean enabled) {
        userRepository.updateUserEnabledStatus(userId, enabled);
    }

    /**
     * Lock user account
     */
    public void lockUserAccount(Long userId, LocalDateTime lockUntil) {
        userRepository.lockUserAccount(userId, lockUntil);
    }

    /**
     * Unlock user account
     */
    public void unlockUserAccount(Long userId) {
        userRepository.unlockUserAccount(userId);
    }

    /**
     * Record successful login
     */
    public void recordSuccessfulLogin(Long userId) {
        userRepository.updateLastLoginTime(userId, LocalDateTime.now());
        userRepository.resetLoginAttempts(userId);
    }

    /**
     * Record failed login attempt
     */
    public void recordFailedLoginAttempt(String usernameOrEmail) {
        Optional<User> userOpt = userRepository.findByUsernameOrEmailIgnoreCase(usernameOrEmail);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            userRepository.incrementLoginAttempts(user.getId());
            
            // Lock account after 5 failed attempts for 30 minutes
            if (user.getLoginAttempts() >= 4) { // Will be 5 after increment
                LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(30);
                userRepository.lockUserAccount(user.getId(), lockUntil);
            }
        }
    }

    /**
     * Get user statistics
     */
    @Transactional(readOnly = true)
    public UserStatistics getUserStatistics() {
        long totalUsers = userRepository.count();
        long enabledUsers = userRepository.countByEnabledTrue();
        long disabledUsers = userRepository.countByEnabledFalse();
        long farmers = userRepository.countByRole(UserRole.FARMER);
        long retailers = userRepository.countByRole(UserRole.RETAILER);
        long admins = userRepository.countByRole(UserRole.ADMIN);
        
        LocalDateTime lastWeek = LocalDateTime.now().minusWeeks(1);
        long newUsersThisWeek = userRepository.countByCreatedAtAfter(lastWeek);
        long activeUsersThisWeek = userRepository.countByLastLoginAtAfter(lastWeek);

        return new UserStatistics(totalUsers, enabledUsers, disabledUsers, 
                                farmers, retailers, admins, newUsersThisWeek, activeUsersThisWeek);
    }

    /**
     * Get users by location
     */
    @Transactional(readOnly = true)
    public List<UserDto> getUsersByLocation(String city, String district) {
        List<User> users;
        if (city != null && district != null) {
            users = userRepository.findByCityIgnoreCaseAndDistrictIgnoreCase(city, district);
        } else if (city != null) {
            users = userRepository.findByCityIgnoreCase(city);
        } else if (district != null) {
            users = userRepository.findByDistrictIgnoreCase(district);
        } else {
            users = userRepository.findAll();
        }
        
        return users.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    /**
     * Delete user account
     */
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Check if user has active rentals or equipment
        // This should be implemented based on business rules
        
        userRepository.delete(user);
    }

    /**
     * Convert User entity to UserDto
     */
    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole());
        dto.setEnabled(user.getEnabled());
        dto.setAddress(user.getAddress());
        dto.setCity(user.getCity());
        dto.setDistrict(user.getDistrict());
        dto.setPostalCode(user.getPostalCode());
        dto.setLastLoginAt(user.getLastLoginAt());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }

    /**
     * Inner class for user statistics
     */
    public static class UserStatistics {
        private final long totalUsers;
        private final long enabledUsers;
        private final long disabledUsers;
        private final long farmers;
        private final long retailers;
        private final long admins;
        private final long newUsersThisWeek;
        private final long activeUsersThisWeek;

        public UserStatistics(long totalUsers, long enabledUsers, long disabledUsers,
                            long farmers, long retailers, long admins,
                            long newUsersThisWeek, long activeUsersThisWeek) {
            this.totalUsers = totalUsers;
            this.enabledUsers = enabledUsers;
            this.disabledUsers = disabledUsers;
            this.farmers = farmers;
            this.retailers = retailers;
            this.admins = admins;
            this.newUsersThisWeek = newUsersThisWeek;
            this.activeUsersThisWeek = activeUsersThisWeek;
        }

        // Getters
        public long getTotalUsers() { return totalUsers; }
        public long getEnabledUsers() { return enabledUsers; }
        public long getDisabledUsers() { return disabledUsers; }
        public long getFarmers() { return farmers; }
        public long getRetailers() { return retailers; }
        public long getAdmins() { return admins; }
        public long getNewUsersThisWeek() { return newUsersThisWeek; }
        public long getActiveUsersThisWeek() { return activeUsersThisWeek; }
    }
}


