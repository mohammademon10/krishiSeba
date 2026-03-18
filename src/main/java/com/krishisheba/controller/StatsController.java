package com.krishisheba.controller;

import com.krishisheba.dto.ApiResponse;
import com.krishisheba.service.EquipmentService;
import com.krishisheba.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for public statistics.
 * Provides statistics for homepage and public display.
 */
@RestController
@RequestMapping("/api/stats")

public class StatsController {

    private final UserService userService;
    private final EquipmentService equipmentService;

    @Autowired
    public StatsController(UserService userService, EquipmentService equipmentService) {
        this.userService = userService;
        this.equipmentService = equipmentService;
    }

    /**
     * Get public statistics for homepage
     */
    @GetMapping("/public")
    public ResponseEntity<ApiResponse<PublicStats>> getPublicStats() {
        try {
            UserService.UserStatistics userStats = userService.getUserStatistics();
            EquipmentService.EquipmentStatistics equipmentStats = equipmentService.getEquipmentStatistics();
            
            PublicStats publicStats = new PublicStats(
                    userStats.getFarmers(),
                    userStats.getRetailers(),
                    equipmentStats.getApprovedEquipment(),
                    64L // Districts covered (static for now)
            );
            
            return ResponseEntity.ok(ApiResponse.success("Public statistics retrieved", publicStats));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve statistics: " + e.getMessage()));
        }
    }

    /**
     * Get farmer count
     */
    @GetMapping("/farmers")
    public ResponseEntity<ApiResponse<Long>> getFarmerCount() {
        try {
            UserService.UserStatistics userStats = userService.getUserStatistics();
            return ResponseEntity.ok(ApiResponse.success("Farmer count retrieved", userStats.getFarmers()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve farmer count: " + e.getMessage()));
        }
    }

    /**
     * Get retailer count
     */
    @GetMapping("/retailers")
    public ResponseEntity<ApiResponse<Long>> getRetailerCount() {
        try {
            UserService.UserStatistics userStats = userService.getUserStatistics();
            return ResponseEntity.ok(ApiResponse.success("Retailer count retrieved", userStats.getRetailers()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve retailer count: " + e.getMessage()));
        }
    }

    /**
     * Get equipment count
     */
    @GetMapping("/equipment")
    public ResponseEntity<ApiResponse<Long>> getEquipmentCount() {
        try {
            EquipmentService.EquipmentStatistics equipmentStats = equipmentService.getEquipmentStatistics();
            return ResponseEntity.ok(ApiResponse.success("Equipment count retrieved", equipmentStats.getApprovedEquipment()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve equipment count: " + e.getMessage()));
        }
    }

    /**
     * Inner class for public statistics
     */
    public static class PublicStats {
        private final long farmers;
        private final long retailers;
        private final long equipment;
        private final long districts;

        public PublicStats(long farmers, long retailers, long equipment, long districts) {
            this.farmers = farmers;
            this.retailers = retailers;
            this.equipment = equipment;
            this.districts = districts;
        }

        public long getFarmers() {
            return farmers;
        }

        public long getRetailers() {
            return retailers;
        }

        public long getEquipment() {
            return equipment;
        }

        public long getDistricts() {
            return districts;
        }
    }
}

