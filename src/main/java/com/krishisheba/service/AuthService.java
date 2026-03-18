package com.krishisheba.service;

import com.krishisheba.dto.AuthResponse;
import com.krishisheba.dto.LoginRequest;
import com.krishisheba.dto.SignupRequest;
import com.krishisheba.dto.UserDto;
import com.krishisheba.model.User;
import com.krishisheba.security.jwt.JwtTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service class for authentication operations.
 * Handles user login, registration, and JWT token management.
 */
@Service
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtTokenService jwtTokenService;

    @Autowired
    public AuthService(AuthenticationManager authenticationManager,
                      UserService userService,
                      JwtTokenService jwtTokenService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtTokenService = jwtTokenService;
    }

    /**
     * Authenticate user and generate JWT token
     */
    public AuthResponse login(LoginRequest loginRequest) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user details
            String username = authentication.getName();
            Optional<User> userOpt = userService.findUserByUsernameOrEmail(username);
            if (userOpt.isEmpty()) {
                throw new BadCredentialsException("User not found");
            }
            User user = userOpt.get();

            // Check if account is enabled
            if (!user.getEnabled()) {
                throw new BadCredentialsException("Account is disabled");
            }

            // Check if account is locked
            if (!user.isAccountNonLocked()) {
                throw new BadCredentialsException("Account is temporarily locked");
            }

            // Generate JWT token
            String jwt = jwtTokenService.generateToken((UserDetails) authentication.getPrincipal());

            // Record successful login
            userService.recordSuccessfulLogin(user.getId());

            // Create response
            return new AuthResponse(
                    jwt,
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getFullName(),
                    user.getRole(),
                    user.getEnabled()
            );

        } catch (AuthenticationException e) {
            // Record failed login attempt
            userService.recordFailedLoginAttempt(loginRequest.getUsernameOrEmail());
            throw new BadCredentialsException("Invalid username/email or password");
        }
    }

    /**
     * Register new user account
     */
    public AuthResponse register(SignupRequest signupRequest) {
        try {
            // Create user account
            UserDto userDto = userService.createUser(signupRequest);

            // Authenticate the newly created user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            signupRequest.getUsername(),
                            signupRequest.getPassword()
                    )
            );

            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate JWT token
            String jwt = jwtTokenService.generateToken((UserDetails) authentication.getPrincipal());

            // Record successful login
            userService.recordSuccessfulLogin(userDto.getId());

            // Create response
            return new AuthResponse(
                    jwt,
                    userDto.getId(),
                    userDto.getUsername(),
                    userDto.getEmail(),
                    userDto.getFullName(),
                    userDto.getRole(),
                    userDto.getEnabled()
            );

        } catch (Exception e) {
            throw new RuntimeException("Registration failed: " + e.getMessage());
        }
    }

    /**
     * Refresh JWT token
     */
    public AuthResponse refreshToken(String token) {
        try {
            // Validate current token
            if (!jwtTokenService.validateToken(token)) {
                throw new BadCredentialsException("Invalid token");
            }

            // Extract username from token
            String username = jwtTokenService.getUsernameFromToken(token);

            // Get user details
            Optional<User> userOpt = userService.findUserByUsernameOrEmail(username);
            if (userOpt.isEmpty()) {
                throw new BadCredentialsException("User not found");
            }

            User user = userOpt.get();

            // Check if account is still enabled
            if (!user.getEnabled()) {
                throw new BadCredentialsException("Account is disabled");
            }

            // Generate new token
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    user.getUsername(), null, user.getAuthorities()
            );

            String newJwt = jwtTokenService.generateToken((UserDetails) authentication.getPrincipal());

            // Create response
            return new AuthResponse(
                    newJwt,
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getFullName(),
                    user.getRole(),
                    user.getEnabled()
            );

        } catch (Exception e) {
            throw new BadCredentialsException("Token refresh failed: " + e.getMessage());
        }
    }

    /**
     * Logout user (invalidate token on client side)
     */
    public void logout() {
        // Clear security context
        SecurityContextHolder.clearContext();
        
        // Note: JWT tokens are stateless, so we can't invalidate them on the server side
        // without maintaining a blacklist. For now, we rely on client-side token removal.
        // In a production system, you might want to implement token blacklisting.
    }

    /**
     * Validate JWT token
     */
    public boolean validateToken(String token) {
        return jwtTokenService.validateToken(token);
    }

    /**
     * Get user information from JWT token
     */
    public Optional<UserDto> getUserFromToken(String token) {
        try {
            if (!jwtTokenService.validateToken(token)) {
                return Optional.empty();
            }

            String username = jwtTokenService.getUsernameFromToken(token);
            return userService.findByUsername(username);

        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Check if username is available
     */
    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        return userService.findByUsername(username).isEmpty();
    }

    /**
     * Check if email is available
     */
    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return userService.findByEmail(email).isEmpty();
    }

    /**
     * Change password for authenticated user
     */
    public void changePassword(String currentPassword, String newPassword) {
        // Get current authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadCredentialsException("User not authenticated");
        }

        String username = authentication.getName();
        Optional<User> userOpt = userService.findUserByUsernameOrEmail(username);
        if (userOpt.isEmpty()) {
            throw new BadCredentialsException("User not found");
        }

        User user = userOpt.get();
        userService.changePassword(user.getId(), currentPassword, newPassword);
    }

    /**
     * Reset password (for forgot password functionality)
     * Note: This is a simplified implementation. In production, you would
     * typically send a reset token via email and validate it.
     */
    public void resetPassword(String usernameOrEmail, String newPassword) {
        Optional<User> userOpt = userService.findUserByUsernameOrEmail(usernameOrEmail);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }

        User user = userOpt.get();
        
        // In a real implementation, you would validate a reset token here
        // For now, we'll just update the password directly
        userService.changePassword(user.getId(), "", newPassword); // Empty current password for reset
    }

    /**
     * Get current authenticated user
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getName())) {
            return Optional.empty();
        }

        String username = authentication.getName();
        return userService.findByUsername(username);
    }

    /**
     * Check if current user has specific role
     */
    @Transactional(readOnly = true)
    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    /**
     * Check if current user is admin
     */
    @Transactional(readOnly = true)
    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    /**
     * Check if current user is farmer
     */
    @Transactional(readOnly = true)
    public boolean isFarmer() {
        return hasRole("FARMER");
    }

    /**
     * Check if current user is retailer
     */
    @Transactional(readOnly = true)
    public boolean isRetailer() {
        return hasRole("RETAILER");
    }
}

