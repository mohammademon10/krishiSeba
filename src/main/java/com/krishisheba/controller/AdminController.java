package com.krishisheba.controller;

import com.krishisheba.dto.ApiResponse;
import com.krishisheba.dto.EquipmentDto;
import com.krishisheba.dto.UserDto;
import com.krishisheba.model.UserRole;
import com.krishisheba.service.AuthService;
import com.krishisheba.service.EquipmentService;
import com.krishisheba.service.RentalService;
import com.krishisheba.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for admin operations.
 * Handles user management, equipment approval, and system administration.
 */
@RestController
@RequestMapping("/api/admin")

@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final EquipmentService equipmentService;
    private final RentalService rentalService;
    private final AuthService authService;

    @Autowired
    public AdminController(UserService userService, 
                          EquipmentService equipmentService,
                          RentalService rentalService,
                          AuthService authService) {
        this.userService = userService;
        this.equipmentService = equipmentService;
        this.rentalService = rentalService;
        this.authService = authService;
    }

    /**
     * Get dashboard statistics
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboardStats() {
        try {
            UserService.UserStatistics userStats = userService.getUserStatistics();
            EquipmentService.EquipmentStatistics equipmentStats = equipmentService.getEquipmentStatistics();
            RentalService.RentalStatistics rentalStats = rentalService.getRentalStatistics();

            DashboardStats dashboardStats = new DashboardStats(userStats, equipmentStats, rentalStats);
            return ResponseEntity.ok(ApiResponse.success("Dashboard statistics retrieved", dashboardStats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve dashboard statistics: " + e.getMessage()));
        }
    }

    /**
     * Get summary statistics for dashboard
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<java.util.Map<String, Long>>> getSummaryStats() {
        try {
            UserService.UserStatistics userStats = userService.getUserStatistics();
            EquipmentService.EquipmentStatistics equipmentStats = equipmentService.getEquipmentStatistics();
            RentalService.RentalStatistics rentalStats = rentalService.getRentalStatistics();

            java.util.Map<String, Long> summary = new java.util.HashMap<>();
            summary.put("totalUsers", userStats.getTotalUsers());
            summary.put("totalEquipment", equipmentStats.getTotalEquipment());
            summary.put("totalRentals", rentalStats.getTotalRentals());
            summary.put("activeRentals", rentalStats.getActiveRentals());

            return ResponseEntity.ok(ApiResponse.success("Summary statistics retrieved", summary));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve summary statistics: " + e.getMessage()));
        }
    }

    /**
     * Get all users with pagination and filtering
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserDto>>> getAllUsers(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<UserDto> users;
            if (role != null && searchTerm != null && !searchTerm.trim().isEmpty()) {
                users = userService.searchUsersByRole(role, searchTerm, pageable);
            } else if (role != null) {
                users = userService.getUsersByRole(role, pageable);
            } else if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                users = userService.searchUsers(searchTerm, pageable);
            } else {
                users = userService.getAllUsers(pageable);
            }
            
            return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve users: " + e.getMessage()));
        }
    }

    /**
     * Get user by ID
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        try {
            var user = userService.findById(id);
            if (user.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success("User found", user.get()));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.notFound("User"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve user: " + e.getMessage()));
        }
    }

    /**
     * Enable/disable user account
     */
    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<String>> updateUserStatus(
            @PathVariable Long id, @RequestParam Boolean enabled) {
        try {
            userService.updateUserEnabledStatus(id, enabled);
            String message = enabled ? "User account enabled" : "User account disabled";
            return ResponseEntity.ok(ApiResponse.success(message));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to update user status: " + e.getMessage()));
        }
    }

    /**
     * Lock user account
     */
    @PatchMapping("/users/{id}/lock")
    public ResponseEntity<ApiResponse<String>> lockUserAccount(
            @PathVariable Long id, @RequestParam(required = false) Integer lockDurationMinutes) {
        try {
            LocalDateTime lockUntil = null;
            if (lockDurationMinutes != null && lockDurationMinutes > 0) {
                lockUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
            } else {
                lockUntil = LocalDateTime.now().plusDays(1); // Default 24 hours
            }
            
            userService.lockUserAccount(id, lockUntil);
            return ResponseEntity.ok(ApiResponse.success("User account locked"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to lock user account: " + e.getMessage()));
        }
    }

    /**
     * Unlock user account
     */
    @PatchMapping("/users/{id}/unlock")
    public ResponseEntity<ApiResponse<String>> unlockUserAccount(@PathVariable Long id) {
        try {
            userService.unlockUserAccount(id);
            return ResponseEntity.ok(ApiResponse.success("User account unlocked"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to unlock user account: " + e.getMessage()));
        }
    }

    /**
     * Delete user account
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success("User account deleted"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to delete user: " + e.getMessage()));
        }
    }

    /**
     * Get pending equipment for approval
     */
    @GetMapping("/equipment/pending")
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getPendingEquipment(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<EquipmentDto> equipment = equipmentService.getPendingEquipment(pageable);
            return ResponseEntity.ok(ApiResponse.success("Pending equipment retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve pending equipment: " + e.getMessage()));
        }
    }

    /**
     * Approve equipment
     */
    @PatchMapping("/equipment/{id}/approve")
    public ResponseEntity<ApiResponse<String>> approveEquipment(
            @PathVariable Long id, @RequestParam(required = false) String notes) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            equipmentService.approveEquipment(id, currentUser.get().getId(), notes);
            return ResponseEntity.ok(ApiResponse.success("Equipment approved successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to approve equipment: " + e.getMessage()));
        }
    }

    /**
     * Reject equipment
     */
    @PatchMapping("/equipment/{id}/reject")
    public ResponseEntity<ApiResponse<String>> rejectEquipment(
            @PathVariable Long id, @RequestParam String notes) {
        try {
            var currentUser = authService.getCurrentUser();
            if (currentUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.unauthorized());
            }

            equipmentService.rejectEquipment(id, currentUser.get().getId(), notes);
            return ResponseEntity.ok(ApiResponse.success("Equipment rejected"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to reject equipment: " + e.getMessage()));
        }
    }

    /**
     * Get all equipment (including pending and rejected)
     */
    @GetMapping("/equipment")
    public ResponseEntity<ApiResponse<Page<EquipmentDto>>> getAllEquipment(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // This would require a new method in EquipmentService to get all equipment regardless of approval status
            Page<EquipmentDto> equipment = equipmentService.getAllAvailableEquipment(pageable);
            return ResponseEntity.ok(ApiResponse.success("All equipment retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment: " + e.getMessage()));
        }
    }

    /**
     * Get users by location
     */
    @GetMapping("/users/location")
    public ResponseEntity<ApiResponse<List<UserDto>>> getUsersByLocation(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district) {
        try {
            List<UserDto> users = userService.getUsersByLocation(city, district);
            return ResponseEntity.ok(ApiResponse.success("Users by location retrieved", users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve users by location: " + e.getMessage()));
        }
    }

    /**
     * Get equipment by location
     */
    @GetMapping("/equipment/location")
    public ResponseEntity<ApiResponse<List<EquipmentDto>>> getEquipmentByLocation(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district) {
        try {
            List<EquipmentDto> equipment = equipmentService.getEquipmentByLocation(city, district);
            return ResponseEntity.ok(ApiResponse.success("Equipment by location retrieved", equipment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment by location: " + e.getMessage()));
        }
    }

    /**
     * Get system health status
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<SystemHealth>> getSystemHealth() {
        try {
            // Simple health check - in a real system, you'd check database connectivity,
            // external services, disk space, memory usage, etc.
            SystemHealth health = new SystemHealth(
                    "UP",
                    LocalDateTime.now(),
                    "All systems operational",
                    "1.0.0"
            );
            return ResponseEntity.ok(ApiResponse.success("System health retrieved", health));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve system health: " + e.getMessage()));
        }
    }

    /**
     * Inner class for dashboard statistics
     */
    public static class DashboardStats {
        private final UserService.UserStatistics userStats;
        private final EquipmentService.EquipmentStatistics equipmentStats;
        private final RentalService.RentalStatistics rentalStats;

        public DashboardStats(UserService.UserStatistics userStats,
                            EquipmentService.EquipmentStatistics equipmentStats,
                            RentalService.RentalStatistics rentalStats) {
            this.userStats = userStats;
            this.equipmentStats = equipmentStats;
            this.rentalStats = rentalStats;
        }

        public UserService.UserStatistics getUserStats() {
            return userStats;
        }

        public EquipmentService.EquipmentStatistics getEquipmentStats() {
            return equipmentStats;
        }

        public RentalService.RentalStatistics getRentalStats() {
            return rentalStats;
        }
    }

    /**
     * Inner class for system health
     */
    public static class SystemHealth {
        private final String status;
        private final LocalDateTime timestamp;
        private final String message;
        private final String version;

        public SystemHealth(String status, LocalDateTime timestamp, String message, String version) {
            this.status = status;
            this.timestamp = timestamp;
            this.message = message;
            this.version = version;
        }

        public String getStatus() {
            return status;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public String getMessage() {
            return message;
        }

        public String getVersion() {
            return version;
        }
    }
}

